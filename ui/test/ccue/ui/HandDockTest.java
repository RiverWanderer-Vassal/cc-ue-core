// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** The hand window docks only with Shift held (Mark, 31 Dec 2026). Needs a display (xvfb-run). */
public final class HandDockTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static void ui(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }

  public static void main(String[] a) throws Exception {
    // words: the game's, else English
    check(HandDock.tip(null).startsWith("Put your hand"), "English tip");
    check(HandDock.dockText((k, x) -> k.equals(HandDock.KEY_DOCK) ? "Andocken: " + x[0] : k, "Oben").equals("Andocken: Oben"), "game's words");
    check(HandDock.dockText(null, "Column").equals("Let go with Shift held to dock: Column"), "English dock words");
    check(HandDock.place().equals(new Rectangle(6, 6, 22, 22)), "button at the strip's top left");
    Rectangle game = new Rectangle(100, 100, 1000, 700);
    check("BAND".equals(HandDock.edge(new Rectangle(400, 105, 300, 150), game)), "top edge");
    check("COLUMN".equals(HandDock.edge(new Rectangle(95, 300, 300, 150), game)), "left edge");
    check("ROW".equals(HandDock.edge(new Rectangle(400, 652, 300, 150), game)), "bottom edge");
    check(HandDock.edge(new Rectangle(400, 300, 300, 150), game) == null, "middle: none");

    List<String> hints = Collections.synchronizedList(new ArrayList<>()), docks = Collections.synchronizedList(new ArrayList<>());
    JFrame[] main = new JFrame[1]; Window[] win = new Window[1]; HandDock.Docker[] d = new HandDock.Docker[1];
    ui(() -> {
      main[0] = new JFrame("main"); main[0].setBounds(100, 100, 1000, 700); main[0].setVisible(true);
      win[0] = HandDock.window(main[0], "Carthaginian hand"); win[0].setBounds(400, 300, 300, 150);
      JPanel cards = new JPanel(); ((RootPaneContainer) win[0]).setContentPane(cards);
      win[0].setVisible(true);
      d[0] = new HandDock.Docker(win[0], new HandDock.Host() {
        public Rectangle gameOnScreen() { return game; }
        public void hint(String mode, Rectangle zone) { hints.add(mode + (zone == null ? "" : " " + zone.width + "x" + zone.height)); }
        public void dock(String mode) { docks.add(mode); }
      }).dragByContent();
    });
    Thread.sleep(900);
    // a plain drag to the top edge: nothing lit, nothing docked
    HandDock.setShift(false);
    ui(() -> win[0].setLocation(400, 104));
    Thread.sleep(800);
    check(hints.isEmpty() && docks.isEmpty(), "plain drag near an edge never docks: " + hints + docks);
    // with Shift held: lit, then docked at rest
    ui(() -> { HandDock.setShift(true); win[0].setLocation(401, 104); });
    Thread.sleep(150);
    check(hints.size() == 1 && hints.get(0).startsWith("BAND 1000x130"), "Shift: the band's zone lit: " + hints);
    check(docks.isEmpty(), "not docked while still moving");
    Thread.sleep(700);
    check(docks.equals(Arrays.asList("BAND")), "Shift held at rest: docked: " + docks);
    // Shift let go before resting: cleared, not docked
    hints.clear(); docks.clear();
    ui(() -> { HandDock.setShift(true); win[0].setLocation(96, 300); });
    Thread.sleep(100);
    ui(() -> { HandDock.setShift(false); win[0].setLocation(97, 301); });
    Thread.sleep(800);
    check(docks.isEmpty() && hints.size() == 2 && hints.get(1).equals("null"), "Shift let go: no dock, light cleared: " + hints + docks);
    // Shift-drag by the window's contents, let go with Shift: docks at once
    hints.clear(); docks.clear();
    ui(() -> {
      HandDock.setShift(false);
      Component c = ((RootPaneContainer) win[0]).getContentPane();
      Point o = win[0].getLocation();
      long t = System.currentTimeMillis();
      int sh = InputEvent.SHIFT_DOWN_MASK | InputEvent.BUTTON1_DOWN_MASK;
      Toolkit.getDefaultToolkit().getSystemEventQueue();
      c.dispatchEvent(new MouseEvent(c, MouseEvent.MOUSE_PRESSED, t, sh, 50, 50, o.x + 50, o.y + 50, 1, false, MouseEvent.BUTTON1));
      Point to = new Point(400 + 50, 652 + 50);   // the bottom edge
      c.dispatchEvent(new MouseEvent(c, MouseEvent.MOUSE_DRAGGED, t + 10, sh, 50, 50, to.x, to.y - (o.y - 300 > 0 ? 0 : 0), 0, false, MouseEvent.NOBUTTON));
    });
    Thread.sleep(100);
    ui(() -> {
      Component c = ((RootPaneContainer) win[0]).getContentPane();
      check(win[0].getY() + 150 > 700 + 100 - HandDock.NEAR && win[0].getY() + 150 < 800 + HandDock.NEAR, "Shift-drag by its contents moved it to the bottom: " + win[0].getBounds());
      c.dispatchEvent(new MouseEvent(c, MouseEvent.MOUSE_RELEASED, System.currentTimeMillis(), InputEvent.SHIFT_DOWN_MASK, 50, 50, 0, 0, 1, false, MouseEvent.BUTTON1));
    });
    Thread.sleep(100);
    check(docks.equals(Arrays.asList("ROW")), "let go with Shift: docked to the bottom row: " + docks);
    // a move the system made in place counts for nothing
    docks.clear();
    ui(() -> { HandDock.setShift(true); win[0].setLocation(win[0].getLocation()); });
    Thread.sleep(700);
    check(docks.isEmpty(), "no move, no dock");
    // the window: normal decorations, minimisable on a Mac
    Window mac = OwnWindow.make(main[0], "x", true);
    check(mac instanceof JDialog && Boolean.TRUE.equals(((JDialog) mac).getRootPane().getClientProperty("Window.minimizable")) && !((JDialog) mac).isUndecorated(), "Mac: a decorated dialog with the yellow button");
    Window other = OwnWindow.make(main[0], "x", false);
    check(other instanceof JFrame && !((JFrame) other).isUndecorated(), "elsewhere: a decorated frame (minimise button)");
    mac.dispose(); other.dispose();
    ui(() -> { win[0].dispose(); main[0].dispose(); });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
