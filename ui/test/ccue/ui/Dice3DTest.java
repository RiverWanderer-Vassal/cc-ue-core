package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/** Dice3D: opposite pairs, true size, the rolled face up (its art at the top face's centre), a throw settles. Headless. */
public final class Dice3DTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  enum F { A, B, C, D, E, G }
  static final Color[] COL = { Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.MAGENTA, Color.CYAN };
  public static void main(String[] a) {
    System.setProperty("java.awt.headless", "true");
    Dice3D<F> d = Dice3D.gmt(List.of(F.values()), f -> { BufferedImage im = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = im.createGraphics(); g.setColor(COL[f.ordinal()]); g.fillRect(0, 0, 32, 32); g.dispose(); return im; });
    check(d.opposite(F.A) == F.B && d.opposite(F.E) == F.G && d.opposite(F.D) == F.C, "opposite pairs");
    double upm = Dice3D.unitsPerMm(75 * Math.sqrt(3), Dice3D.GMT_HEX_MM);
    check(Math.abs(d.edge(upm) / (75 * Math.sqrt(3)) - 17.0 / 54) < 1e-9, "17 mm against a 54 mm hex");
    for (F f : F.values()) {
      BufferedImage im = d.still(f, 80);
      // the top face's centre: the die is tilted 22°, so the top face sits above the picture's centre
      int best = Integer.MAX_VALUE; F seen = null;
      int c = im.getRGB(im.getWidth() / 2, (int) (im.getHeight() / 2 - 80 * 0.5 * Math.sin(Math.toRadians(68)) * 0.6));
      for (F o : F.values()) { Color k = COL[o.ordinal()]; int dd = Math.abs(((c >> 16) & 255) - k.getRed()) + Math.abs(((c >> 8) & 255) - k.getGreen()) + Math.abs((c & 255) - k.getBlue()); if (dd < best) { best = dd; seen = o; } }
      check(seen == f, f + " up, saw " + seen);
    }
    Dice3D.Throw<F> t = d.toss(F.C, 0, 0, 100, 100, 7, 0.1);
    check(!t.landed(0) && t.landed(t.end()) && t.end() > 1.3 && t.end() < 2, "a throw settles in about 1.5 s");
    BufferedImage canvas = new BufferedImage(300, 300, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = canvas.createGraphics(); d.paint(g, t, 0.7, 40); d.paint(g, t, 5, 40); g.dispose();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
