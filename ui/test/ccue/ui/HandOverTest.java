package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** Pass and play's cover: the gate's rule (headless), then the cover on two windows, waiting for the board, the press,
 *  undo back to the side shown, and switching off. Run: xvfb-run -a java [-Dshots=dir] -cp <out> ccue.ui.HandOverTest
 *  (prints ALL OK). */
public class HandOverTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  public static void main(String[] a) throws Exception {
    gate();
    if (!GraphicsEnvironment.isHeadless()) SwingUtilities.invokeAndWait(HandOverTest::cover);
    else System.out.println("(headless: cover part skipped)");
    if (bad == 0) System.out.println("ALL OK"); else { System.out.println(bad + " FAILED"); System.exit(1); }
  }

  static void gate() {
    HandOver.Gate g = new HandOver.Gate();
    check(!g.wants(false, "A"), "off: never covers");
    check(g.mayShow(false, "A") && g.mayShow(false, "B"), "off: every hand may show");
    check(g.wants(true, "A"), "on: covers at the start, nobody has pressed");
    check(!g.mayShow(true, "A") && !g.mayShow(true, "B"), "on, before any press: no hand shows");
    check(!g.wants(true, null), "between steps: nothing changes");
    g.reveal("A");
    check(!g.wants(true, "A"), "A pressed: A plays on uncovered");
    check(g.mayShow(true, "A") && !g.mayShow(true, "B"), "A pressed: only A's hand");
    check(g.wants(true, "B"), "the decision passes to B: cover");
    check(!g.mayShow(true, "B"), "B's cards stay hidden until B presses (even while the board finishes)");
    g.reveal("B");
    check(g.mayShow(true, "B") && !g.mayShow(true, "A"), "B pressed: only B's hand");
    g.reset();
    check(g.shown() == null && g.wants(true, "B"), "a new game: covered again");
  }

  static void cover() {
    String[] deciding = { "FRENCH" }; boolean[] on = { true }, busy = { false }; List<String> revealed = new ArrayList<>();
    JFrame f1 = new JFrame("game"); f1.setSize(900, 600); f1.add(new JButton("board")); f1.setVisible(true);
    JFrame f2 = new JFrame("hand"); f2.setSize(500, 200); f2.add(new JLabel("cards")); f2.setVisible(true);
    List<Window> ws = Arrays.asList(f1, f2);
    HandOver ho = new HandOver(new HandOver.Host() {
      public boolean on() { return on[0]; }
      public String deciding() { return deciding[0]; }
      public String sideName(String s) { return s.equals("FRENCH") ? "French" : "Allies"; }
      public Color sideColour(String s) { return s.equals("FRENCH") ? new Color(0x2a4a9a) : new Color(0xb03020); }
      public boolean busy() { return busy[0]; }
      public List<Window> windows() { return ws; }
      public void revealed(String s) { revealed.add(s); }
    });
    ho.refresh();
    check(ho.covered(), "start: covered");
    check(count(f1) == 1 && count(f2) == 1, "both windows covered");
    check(!ho.mayShow("FRENCH") && !ho.mayShow("ALLIES"), "covered: no hand");
    shot(f1, "handover-french.png");
    press(f1);
    check(!ho.covered() && count(f1) == 0 && count(f2) == 0, "pressed: uncovered everywhere");
    check(revealed.equals(Collections.singletonList("FRENCH")), "the game is told who pressed");
    check(ho.mayShow("FRENCH") && !ho.mayShow("ALLIES"), "French hand only");
    deciding[0] = "ALLIES"; busy[0] = true; ho.refresh();
    check(!ho.covered(), "the board still showing the French step: the cover waits");
    check(!ho.mayShow("ALLIES") && !ho.mayShow("FRENCH"), "while waiting for the board, no hand is shown (the French player is no longer alone at the screen)");
    busy[0] = false; ho.refresh();
    check(ho.covered() && count(f1) == 1, "board done: covered for the Allies");
    shot(f1, "handover-allies.png");
    deciding[0] = "FRENCH"; ho.refresh();
    check(!ho.covered(), "undo back to the French decision: uncovered, the French had pressed");
    deciding[0] = "ALLIES"; ho.refresh(); press(f2);
    check(ho.mayShow("ALLIES") && !ho.mayShow("FRENCH"), "Allies pressed in the other window");
    deciding[0] = "FRENCH"; ho.refresh();
    check(ho.covered(), "French again: covered");
    on[0] = false; ho.refresh();
    check(!ho.covered() && ho.mayShow("FRENCH") && ho.mayShow("ALLIES"), "option off: uncovered, both hands as the game shows them");
    ho.dispose(); f1.dispose(); f2.dispose();
  }

  static int count(JFrame f) { int n = 0; for (Component c : f.getLayeredPane().getComponents()) if (c instanceof HandOver.Cover) n++; return n; }
  static void press(JFrame f) { for (Component c : f.getLayeredPane().getComponents()) if (c instanceof HandOver.Cover) { ((HandOver.Cover) c).show.doClick(); return; } check(false, "no cover to press"); }
  static void shot(JFrame f, String name) {
    String dir = System.getProperty("shots"); if (dir == null) return;
    JLayeredPane lp = f.getLayeredPane(); lp.validate();
    for (Component c : lp.getComponents()) c.validate();
    BufferedImage im = new BufferedImage(lp.getWidth(), lp.getHeight(), BufferedImage.TYPE_INT_RGB);
    Graphics2D g = im.createGraphics(); lp.paint(g); g.dispose();
    try { javax.imageio.ImageIO.write(im, "png", new File(dir, name)); } catch (Exception e) { check(false, "shot " + e); }
  }
}
