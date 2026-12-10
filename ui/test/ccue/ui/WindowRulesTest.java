package ccue.ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** Module windows stay with the module (docs/standards.md): the pointer is drawn in the window it points into, a hover
 *  card stays inside its window, and no window stays always on top. Needs a display (xvfb-run). */
public final class WindowRulesTest {
  static int fails;
  static JFrame linkFrame; static JPanel linkPanel;
  static Boxes.Box boxForTest() { return new Boxes.Box("Base game", null, "https://example.invalid", "Commands Colors Napoleonics", 37904); }
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    List<String> pointing = new ArrayList<>();
    SwingUtilities.invokeAndWait(() -> {
      WindowRules.install();
      JFrame f = new JFrame("map"); f.setBounds(100, 100, 600, 400); f.setVisible(true);
      Pointer.onPointing = (who, where) -> pointing.add(who + "@" + where);
      Pointer.View v = Pointer.View.show("Ann", "W:JFrame", 0.5, 0.5, true, true);
      check(v != null, "pointer shown");
      check(v != null && SwingUtilities.getWindowAncestor(v) == f, "pointer drawn in the window it points into");
      for (Window w : Window.getWindows()) check(!Pointer.View.NAME.equals(w.getName()), "no window of its own");
      check(pointing.contains("Ann@JFrame"), "told who is pointing: " + pointing);
      check("JFrame".equals(Pointer.pointing().get("Ann")), "pointing() lists Ann");
      Pointer.bringForward("Ann");
      Pointer.View.show("Ann", "W:JFrame", 0, 0, false, false);
      check(pointing.contains("Ann@null"), "told when it goes: " + pointing);
      check(!v.contains(10, 10), "the pointer never takes a click");
      // each player's colour, with a halo that contrasts: dark on a light colour, light on a dark one
      check(Pointer.halo(new Color(250, 220, 60)).getRed() < 60, "yellow gets a dark halo");
      check(Pointer.halo(new Color(30, 40, 140)).getRed() > 200, "navy gets a light halo");
      check(Pointer.colour("Ann") == null, "no hook: the standard red");
      Pointer.colourOf = n -> "Ann".equals(n) ? new Color(30, 90, 200) : null;
      check(new Color(30, 90, 200).equals(Pointer.colour("Ann")), "Ann's own colour");
      java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(Pointer.View.W, Pointer.View.H, java.awt.image.BufferedImage.TYPE_INT_ARGB);
      java.awt.Graphics2D g = im.createGraphics(); v.paintPointer(g); g.dispose();
      boolean blue = false; for (int y = 0; y < im.getHeight() && !blue; y++) for (int x = 0; x < im.getWidth(); x++) { int p = im.getRGB(x, y); if (((p >> 24) & 255) > 200 && (p & 255) > 150 && ((p >> 16) & 255) < 80) { blue = true; break; } }
      check(blue, "the finger and name drawn in Ann's colour");
      Pointer.colourOf = n -> { throw new RuntimeException("game hook failed"); };
      check(Pointer.colour("Ann") == null, "a failing hook: the standard red");
      Pointer.colourOf = null;
      // the pointer only over the main window and the map, never over a hand (Mark, 22 Nov 2026)
      class MainPanel extends JPanel { }
      MainPanel mp = new MainPanel(); mp.setLayout(new BorderLayout());
      JPanel hand = new JPanel(); hand.setPreferredSize(new Dimension(600, 80)); hand.putClientProperty(Pointer.OFF, Boolean.TRUE);
      JLabel card = new JLabel("card"); hand.add(card);
      mp.add(hand, BorderLayout.SOUTH); mp.add(new JLabel("strip"), BorderLayout.CENTER);
      JFrame mainW = new JFrame("main"); mainW.setContentPane(mp); mainW.setBounds(720, 100, 600, 300); mainW.setVisible(true); mainW.validate();
      JFrame aid = new JFrame("aid"); JLabel aidL = new JLabel("aid"); aid.add(aidL); aid.setBounds(100, 560, 300, 200); aid.setVisible(true);
      Pointer.mainPanel = MainPanel.class;
      Component strip = mp.getComponent(1);
      Point stripAt = new Point(strip.getLocationOnScreen()); stripAt.translate(5, 5);
      Point cardAt = new Point(card.getLocationOnScreen()); cardAt.translate(2, 2);
      Point aidAt = new Point(aidL.getLocationOnScreen()); aidAt.translate(2, 2);
      check(Pointer.allowed(strip, stripAt), "pointer allowed over the main window");
      check(!Pointer.allowed(card, cardAt), "pointer off over a card in a hand panel");
      check(!Pointer.allowed(hand, cardAt), "pointer off over the hand panel itself (from its parent's event)");
      check(!Pointer.allowed(mp, cardAt), "pointer off over the hand, the event from the main panel");
      check(!Pointer.allowed(aidL, aidAt), "pointer off over another module window");
      JPanel mapC = new JPanel(); f.add(mapC); f.validate();
      Pointer.board = new Pointer.Board() { public JComponent component() { return mapC; } public double[] toFraction(Point p) { return new double[] { 0.5, 0.5 }; } public Point fromFraction(double x, double y) { return new Point(1, 1); } };
      Point mapAt = new Point(mapC.getLocationOnScreen()); mapAt.translate(10, 10);
      check(Pointer.allowed(mapC, mapAt), "pointer allowed over the map's window");
      // moving over the hand hides it on the other screens; back over the strip it shows again by itself
      List<String> sent = new ArrayList<>();
      Pointer.Link was = Pointer.link;
      Pointer.link = new Pointer.Link() { public void send(String w, double x, double y, boolean fl, boolean on) { sent.add(on ? "on" : "off"); } public void mark(String w, double x, double y) { } public String me() { return "Ann"; } };
      Pointer.on = true; Pointer.away = false; Pointer.lastSend = 0; Pointer.where = "W:GamePanel";
      java.util.function.BiConsumer<Component, Point> move = (c, at) -> { Point l = new Point(at); SwingUtilities.convertPointFromScreen(l, c);
        Pointer.event(new java.awt.event.MouseEvent(c, java.awt.event.MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0, l.x, l.y, at.x, at.y, 0, false, 0)); };
      move.accept(strip, stripAt); move.accept(card, cardAt); move.accept(card, cardAt); move.accept(strip, stripAt);
      check(sent.equals(Arrays.asList("on", "off", "on")), "pointer: off over the hand once, back on by itself (" + sent + ")");
      check(Pointer.isOn(), "pointer: still switched on after the hand");
      Pointer.on = false; Pointer.away = false; Pointer.link = was;
      Pointer.board = null; Pointer.mainPanel = null; mainW.dispose(); aid.dispose(); f.remove(mapC);
      // a hover card inside its window when it fits; the screen when the window is too small
      Rectangle r = Magnifier.inWindow(f.getContentPane(), new Dimension(200, 150));
      Rectangle cb = new Rectangle(f.getContentPane().getLocationOnScreen(), f.getContentPane().getSize());
      check(cb.contains(r), "card room inside the window: " + r + " in " + cb);
      Rectangle big = Magnifier.inWindow(f.getContentPane(), new Dimension(2000, 1500));
      check(big.width > cb.width, "too big for the window: the screen");
      // a box's three links all show, on two lines when the cell is narrow (CCA, six boxes a row on a 13-inch screen)
      JPanel lk = Boxes.links(boxForTest(), Color.BLACK, null);
      JPanel cell = new JPanel(new BorderLayout()); cell.add(new JLabel("cover"), BorderLayout.CENTER); cell.add(lk, BorderLayout.SOUTH);
      JFrame bf = new JFrame("boxes"); bf.setContentPane(cell); bf.setSize(lk.getPreferredSize().width * 2 / 3, 200); bf.setVisible(true); bf.validate();
      linkFrame = bf; linkPanel = lk;
      // message boxes fit the screen: half its width at most, wider only when that would be taller than half its height
      Rectangle scr = Magnifier.usable(f);
      String longLine = "To make videos the module needs ffmpeg. On a Mac: install Homebrew from brew.sh, then type brew install ffmpeg in Terminal. On Windows: winget install ffmpeg. Then restart VASSAL and choose Make video again. ".repeat(2);
      JDialog d1 = new JOptionPane(longLine, JOptionPane.INFORMATION_MESSAGE).createDialog(f, "Video");
      check(d1.getWidth() <= scr.width / 2 + 120, "a long message wraps at half the screen: " + d1.getWidth() + " of " + scr.width);
      check(WindowRules.fitted >= 1, "fitted by the rule");
      JDialog d2 = new JOptionPane("Saved.", JOptionPane.INFORMATION_MESSAGE).createDialog(f, "Short");
      check(d2.getWidth() < scr.width / 3, "a short message keeps its own width: " + d2.getWidth());
      int[] tall = FitText.size(new JTextArea("word ".repeat(9000)), 1440, 875);
      check(tall[0] > 720, "very long text widens past half the screen: " + tall[0]);
      int[] mid = FitText.size(new JTextArea("word ".repeat(300)), 1440, 875);
      check(mid[0] <= 720 && mid[1] <= 875 / 2, "a paragraph stays at half the width: " + mid[0] + "x" + mid[1]);
      d1.dispose(); d2.dispose();
      // nothing stays always on top
      JWindow top = new JWindow(f); top.setSize(50, 50); top.setAlwaysOnTop(true); top.setVisible(true);
    });
    Thread.sleep(800);
    SwingUtilities.invokeAndWait(() -> {
      linkFrame.validate();
      int shown = 0; for (Component k : linkPanel.getComponents()) { Rectangle b = SwingUtilities.convertRectangle(linkPanel, k.getBounds(), linkFrame.getContentPane()); if (k.getHeight() > 0 && linkFrame.getContentPane().getBounds().contains(b) && new Rectangle(linkPanel.getSize()).contains(k.getBounds())) shown++; }
      check(linkPanel.getComponentCount() == 3 && shown == 3, "all three box links show in a narrow cell (" + shown + " of " + linkPanel.getComponentCount() + ")");
      check(WindowRules.violations().isEmpty(), "no window always on top: " + WindowRules.violations());
      check(WindowRules.cleared >= 1, "cleared one");
      for (Window w : Window.getWindows()) w.dispose();
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
