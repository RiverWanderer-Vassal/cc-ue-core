package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** Core DiceTrayWindow: which rolls it shows (the newest, or the last step's chain), its size, its paint. Headless. */
public final class DiceTrayWindowTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    List<Integer> rolls = new ArrayList<>(); int[] chain = { -1 }; List<Integer> painted = new ArrayList<>();
    JPanel owner = new JPanel();
    DiceTrayWindow.Host<Integer> h = new DiceTrayWindow.Host<Integer>() {
      @Override public Component owner() { return owner; }
      @Override public Component board() { return null; }
      @Override public List<Integer> rolls() { return rolls; }
      @Override public int chainFrom() { return chain[0]; }
      @Override public int slots(Integer r) { return r; }
      @Override public double boxH(Integer r, double w, int dw) { return 60; }
      @Override public void paintRoll(Graphics2D g, Integer r, double x, double y, double w, double hh, int dw) { painted.add(r); }
      @Override public String title() { return "Dice tray"; }
      @Override public String none() { return "No dice rolled yet"; }
      @Override public java.util.prefs.Preferences prefs() { return java.util.prefs.Preferences.userRoot().node("ccue/test/diceTray"); }
    };
    DiceTrayWindow<Integer> t = new DiceTrayWindow<>(h);
    JComponent c = t.content();
    check(t.shown().isEmpty() && c.getPreferredSize().height == 90, "no rolls: the empty tray");
    rolls.add(3); rolls.add(2); rolls.add(8);
    c = t.content();
    check(t.shown().equals(Collections.singletonList(8)), "the newest roll: " + t.shown());
    check(c.getPreferredSize().width == (int) Math.ceil(Math.max(380, 8 * 52 + 40)) + 22, "sized for its dice: " + c.getPreferredSize());
    chain[0] = 1; c = t.content();
    check(t.shown().equals(Arrays.asList(2, 8)), "the last step's chain: " + t.shown());
    c.setSize(c.getPreferredSize());
    BufferedImage im = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); c.paint(g); g.dispose();
    check(painted.equals(Arrays.asList(2, 8)), "each roll drawn in order: " + painted);
    javax.swing.SwingUtilities.invokeAndWait(t::open);
    if (java.awt.GraphicsEnvironment.isHeadless()) check(!t.isOpen(), "headless: no window");
    else { check(t.isOpen(), "a display: the window opens"); javax.swing.SwingUtilities.invokeAndWait(t::close); check(!t.isOpen(), "closed"); }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);   // never left running on a window (review, 1 Jan 2027)
  }
}
