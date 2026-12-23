package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/** SharpIcon (23 Dec 2026): the same pixels as a plain scaled icon at 100%; sharper than it at 125, 150 and 200%. */
public class SharpIconTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BufferedImage art = new BufferedImage(400, 560, BufferedImage.TYPE_INT_ARGB);   // fine print: thin lines one pixel apart
    Graphics2D g = art.createGraphics(); g.setColor(Color.WHITE); g.fillRect(0, 0, 400, 560); g.setColor(Color.BLACK);
    for (int y = 0; y < 560; y += 6) g.drawLine(0, y, 399, y);
    for (int x = 0; x < 400; x += 6) g.drawLine(x, 0, x, 559);
    g.dispose();
    int w = 68, h = 96;
    Icon old = new ImageIcon(art.getScaledInstance(w, h, Image.SCALE_SMOOTH)), neu = SharpIcon.of(art, w, h);
    check(neu.getIconWidth() == w && neu.getIconHeight() == h, "size on the page");
    BufferedImage o1 = paint(old, 1), n1 = paint(neu, 1);
    boolean same = true; for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (o1.getRGB(x, y) != n1.getRGB(x, y)) same = false;
    check(same, "100%: the same pixels as before");
    for (double s : new double[] { 1.25, 1.5, 2 }) {
      double eo = edge(paint(old, s)), en = edge(paint(neu, s));
      check(en > eo * 1.15, s * 100 + "%: sharper (" + eo + " -> " + en + ")");
    }
    check(SharpIcon.of(null, 10, 10) == null && SharpIcon.high(null, 10) == null, "no art, no icon");
    check(SharpIcon.high(art, 56).getIconWidth() == 40, "high keeps the shape");
    Icon d = SharpIcon.disabled(art, w, h); check(d.getIconWidth() == w, "disabled icon size");
    { BufferedImage tiny = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB); paint(SharpIcon.of(tiny, 30, 30), 2); }   // art smaller than shown: drawn as before
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static BufferedImage paint(Icon ic, double s) {
    int pw = (int) Math.round(ic.getIconWidth() * s), ph = (int) Math.round(ic.getIconHeight() * s);
    BufferedImage o = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_RGB); Graphics2D g = o.createGraphics();
    g.setColor(Color.WHITE); g.fillRect(0, 0, pw, ph); g.scale(s, s);
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    ic.paintIcon(null, g, 0, 0); g.dispose(); return o;
  }
  static double edge(BufferedImage im) {
    double e = 0; int n = 0;
    for (int y = 1; y < im.getHeight(); y++) for (int x = 1; x < im.getWidth(); x++) { e += Math.abs(l(im.getRGB(x, y)) - l(im.getRGB(x - 1, y))) + Math.abs(l(im.getRGB(x, y)) - l(im.getRGB(x, y - 1))); n++; }
    return e / n;
  }
  static int l(int p) { return ((p >> 16 & 255) * 3 + (p >> 8 & 255) * 6 + (p & 255)) / 10; }
}
