package ccue.ui;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/** Flares: shown for their time, red rings, the sender's name. */
public final class FlaresTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    Flares<String> f = new Flares<>();
    f.add("A1", "Mark", 1000); f.add(null, "x", 1000);
    check(!f.isEmpty() && f.prune(1000 + Flares.MS) && !f.prune(1001 + Flares.MS), "lasts its time");
    f.add("A1", "Mark", 0);
    BufferedImage im = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); f.paint(g, h -> new Point2D.Double(100, 120), 40, 300); g.dispose();
    int red = 0, white = 0;
    for (int y = 0; y < 200; y++) for (int x = 0; x < 200; x++) { Color c = new Color(im.getRGB(x, y), true); if (c.getAlpha() > 60 && c.getRed() > 150 && c.getGreen() < 80) red++; if (y < 90 && c.getRed() > 240 && c.getGreen() > 240 && c.getBlue() > 240) white++; }
    check(red > 20, "red rings (" + red + ")");
    check(white > 5, "the sender's name above (" + white + ")");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
