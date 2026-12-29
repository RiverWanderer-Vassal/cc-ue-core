package ccue.ui;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** Core EdgeBands: the band fills its strip in the side's colour with the name on it; the plate sits where asked. */
public final class EdgeBandsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BufferedImage im = new BufferedImage(400, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics();
    Color red = new Color(150, 30, 30);
    EdgeBands.band(g, new Rectangle2D.Double(0, 0, 400, 28), "Yorkist", red);
    check(im.getRGB(5, 5) == red.getRGB() && im.getRGB(395, 25) == red.getRGB(), "band in the side's colour");
    int light = 0; for (int x = 150; x < 250; x++) for (int y = 4; y < 24; y++) if ((im.getRGB(x, y) & 0xff) > 200) light++;
    check(light > 40, "the name drawn in the middle: " + light);
    int lightEdge = 0; for (int x = 0; x < 60; x++) for (int y = 4; y < 24; y++) if ((im.getRGB(x, y) & 0xff) > 200) lightEdge++;
    check(lightEdge == 0, "nothing at the ends");
    Rectangle2D p = EdgeBands.plate(g, 10, 60, 20, "Lancastrian", Color.BLUE, false);
    check(Math.abs(p.getX() - 10) < 0.5 && Math.abs(p.getCenterY() - 60) < 0.5 && p.getWidth() > 40, "plate from its left edge: " + p);
    Rectangle2D q = EdgeBands.plate(g, 390, 60, 20, "Lancastrian", Color.BLUE, true);
    check(Math.abs(q.getMaxX() - 390) < 0.5, "plate to its right edge");
    check(im.getRGB((int) p.getCenterX(), (int) p.getY() + 3) == Color.BLUE.getRGB() || im.getRGB((int) p.getX() + 6, (int) p.getCenterY()) == Color.BLUE.getRGB(), "plate in the side's colour");
    g.dispose();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
