// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.prefs.Preferences;
import javax.swing.*;

/** The hand's window, core (Mark, 1 Jan 2027). Needs a display (xvfb-run). */
public final class HandWinTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static void ui(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }

  public static void main(String[] a) throws Exception {
    check(HandWin.layout("AUTO", true).equals("BAND") && HandWin.layout("AUTO", false).equals("COLUMN") && HandWin.layout("ROWS", true).equals("ROWS"), "Auto: band on wide maps, column otherwise");
    Preferences p = Preferences.userRoot().node("ccue/test/handWin"); p.clear();
    List<String> docked = new ArrayList<>(); int[] placed = { 0 }; String[] army = { "French" }; Color[] col = { Color.BLUE };
    JFrame[] main = new JFrame[1]; JPanel[] game = new JPanel[1]; HandWin[] hw = new HandWin[1]; JComponent[] cards = new JComponent[1];
    ui(() -> {
      game[0] = new JPanel(); main[0] = new JFrame("main"); main[0].setContentPane(game[0]); main[0].setBounds(0, 0, 1200, 800); main[0].setVisible(true);
      hw[0] = new HandWin(p, "hand", new HandWin.Host() {
        public Window owner() { return main[0]; }
        public JComponent game() { return game[0]; }
        public JComponent content() { JPanel c = new JPanel(new BorderLayout()); cards[0] = new JPanel(); c.add(cards[0]); return c; }
        public Strings words() { return null; }
        public String army() { return army[0]; }
        public Color colour() { return col[0]; }
        public void docked(String l) { docked.add(l); }
        public void placed() { placed[0]++; }
        public String rowName() { return "ROWS"; }
        public Object[] need() { return new Object[] { cards[0], new Dimension(300, 100) }; }
        public Point firstPlace() { return new Point(200, 200); }
      });
      hw[0].open();
    });
    Thread.sleep(600);
    ui(() -> {
      Window w = hw[0].window();
      check(w != null && w.isShowing(), "opens");
      check("French hand".equals(w instanceof Dialog ? ((Dialog) w).getTitle() : ((Frame) w).getTitle()), "title names whose hand");
      check(w.getWidth() < 720 && w.getWidth() >= 320, "fits its cards as it pops up: " + w.getSize());
      check(p.getBoolean("hand.detached", false), "kept out");
      check(!p.getBoolean("hand.sized", false), "the fit's size is not the player's");
      check(placed[0] >= 1, "the game lays out again");
      army[0] = "Prussian"; col[0] = Color.RED; hw[0].refresh();
      check("Prussian hand".equals(w instanceof Dialog ? ((Dialog) w).getTitle() : ((Frame) w).getTitle()), "switches with the hand shown");
      w.setSize(900, 300);
    });
    Thread.sleep(300);
    check(p.getInt("hand.w", 0) == 900 && p.getBoolean("hand.sized", false), "the player's size is kept");
    // the button again while open: brought back, not a second window
    Window[] first = new Window[1];
    ui(() -> { first[0] = hw[0].window(); check(hw[0].click(new Point(10, 10), HandDock.place()), "button hit"); check(hw[0].window() == first[0], "same window brought back"); });
    // closed by the game: not by the player, comes back with sync
    ui(() -> hw[0].close());
    check(p.getBoolean("hand.detached", false), "closed by the game: still wanted out");
    ui(() -> hw[0].sync(true, false));
    Thread.sleep(500);
    ui(() -> check(hw[0].isOpen() && hw[0].window().getWidth() == 900, "sync reopens at the player's size"));
    // closed by the player: only closed, the hand stays out of the strip (Mark, 1 Jan 2027: "do not re-dock the hand when
    // closing it"); sync does not reopen it; the hand icon (open) brings it back; a prompt needing a card reopens it once
    ui(() -> hw[0].window().dispatchEvent(new WindowEvent(hw[0].window(), WindowEvent.WINDOW_CLOSING)));
    Thread.sleep(200);
    check(!hw[0].isOpen() && hw[0].away() && hw[0].closedByPlayer() && p.getBoolean("hand.detached", false), "closing only closes: the hand stays out");
    check(docked.isEmpty(), "not docked by closing");
    ui(() -> hw[0].sync(true, false)); Thread.sleep(300);
    check(!hw[0].isOpen(), "a refresh does not reopen a hand the player closed");
    ui(() -> hw[0].open()); Thread.sleep(300);
    check(hw[0].isOpen() && !hw[0].closedByPlayer(), "the hand icon brings it back");
    ui(() -> hw[0].cardNeeded(false));
    ui(() -> hw[0].window().dispatchEvent(new WindowEvent(hw[0].window(), WindowEvent.WINDOW_CLOSING))); Thread.sleep(200);
    ui(() -> hw[0].cardNeeded(false)); Thread.sleep(200);
    check(!hw[0].isOpen(), "no card needed: stays closed");
    ui(() -> hw[0].cardNeeded(true)); Thread.sleep(300);
    check(hw[0].isOpen(), "a prompt needs one of its cards: it opens again");
    ui(() -> hw[0].window().dispatchEvent(new WindowEvent(hw[0].window(), WindowEvent.WINDOW_CLOSING))); Thread.sleep(200);
    ui(() -> hw[0].cardNeeded(true)); Thread.sleep(300);
    check(!hw[0].isOpen(), "closed again during the same need: stays closed (the icon brings it)");
    ui(() -> hw[0].sync(false, false));
    check(!hw[0].away(), "the game over: the next game opens it again");
    // Escape (Mark, 1 Jan 2027, 11:17): toggles the active hand's window; in solo closes the other hand's, never docks
    HandWin[] hw2 = new HandWin[1];
    ui(() -> hw2[0] = new HandWin(p, "hand2", new HandWin.Host() {
      public Window owner() { return main[0]; }
      public JComponent game() { return game[0]; }
      public JComponent content() { return new JPanel(); }
      public Strings words() { return null; }
      public String army() { return "British"; }
      public Color colour() { return Color.RED; }
      public void docked(String l) { docked.add("2:" + l); }
      public void placed() { }
      public String rowName() { return "ROWS"; }
      public Object[] need() { return new Object[] { new JPanel(), new Dimension(300, 100) }; }
      public Point firstPlace() { return new Point(600, 200); }
    }));
    ui(() -> hw2[0].open()); Thread.sleep(300);
    boolean[] did = new boolean[1];
    ui(() -> did[0] = HandWin.escape(hw[0], hw2[0])); Thread.sleep(300);
    check(did[0] && hw[0].isOpen() && !hw2[0].isOpen() && hw2[0].closedByPlayer(), "Escape: the active hand opens from the strip, the other side's closes");
    ui(() -> HandWin.escape(hw[0], hw2[0])); Thread.sleep(300);
    check(!hw[0].isOpen() && hw[0].closedByPlayer() && hw[0].away() && docked.isEmpty(), "Escape again: the active hand closes, not docked");
    ui(() -> HandWin.escape(hw[0], hw2[0])); Thread.sleep(300);
    check(hw[0].isOpen() && !hw2[0].isOpen(), "and again: it comes back, the other stays closed");
    ui(() -> did[0] = HandWin.escape(null, hw2[0]));
    check(!did[0], "no hand to show and nothing open: Escape does nothing");
    ui(() -> { hw2[0].sync(false, false); hw[0].sync(false, false); hw[0].open(); }); Thread.sleep(300);
    // docking with Shift to the bottom: the game's row name
    Thread.sleep(1000);
    // Shift held: a real pointer sits over the test screen and its events say Shift is up, so keep saying it is down
    Thread holder = new Thread(() -> { try { while (!Thread.interrupted()) { HandDock.setShift(true); Thread.sleep(20); } } catch (InterruptedException e) { } });
    holder.setDaemon(true); holder.start();
    ui(() -> { HandDock.setShift(true); Window w = hw[0].window(); Point g = game[0].getLocationOnScreen(); w.setLocation(300, g.y + game[0].getHeight() - w.getHeight() + 2); });
    Thread.sleep(150);
    check("ROWS".equals(hw[0].hintMode()) && hw[0].hint() != null, "zone lit with the game's row name: " + hw[0].hintMode());
    Thread.sleep(700);
    holder.interrupt();
    check(docked.equals(Arrays.asList("ROWS")) && !hw[0].isOpen() && !p.getBoolean("hand.detached", true), "docked: " + docked);
    HandDock.setShift(false);
    // a game with only some docked layouts: the others light nothing and dock nothing (Medieval: column only)
    java.util.Set<String> onlyCol = new java.util.HashSet<>(Arrays.asList("COLUMN"));
    check(HandWin.modeFor("BAND", "ROW", onlyCol) == null && HandWin.modeFor("ROW", "ROW", onlyCol) == null && "COLUMN".equals(HandWin.modeFor("COLUMN", "ROW", onlyCol)), "only the game's layouts");
    check("ROWS".equals(HandWin.modeFor("ROW", "ROWS", null)) && "BAND".equals(HandWin.modeFor("BAND", "ROWS", null)) && HandWin.modeFor(null, "ROW", null) == null, "null: every layout");
    check("ROWS".equals(HandWin.modeFor("ROW", "ROWS", new java.util.HashSet<>(Arrays.asList("ROWS")))), "the row under the game's name");
    // the zone picture
    java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(400, 200, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); HandWin.paintZone(g, new Rectangle(0, 0, 400, 130), HandDock.dockText(null, "Above the battlefield"), false, null); g.dispose();
    check((im.getRGB(200, 5) >>> 24) > 0, "zone drawn");
    ui(() -> main[0].dispose());
    p.removeNode();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
