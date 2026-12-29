package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Core RulesOff: the red edge and the strip, centred at the top, growing for a long reason. */
public final class RulesOffTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BufferedImage im = new BufferedImage(800, 500, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics();
    Rectangle r = RulesOff.paint(g, 800, 500, "Rules OFF", null);
    check(Math.abs(r.getCenterX() - 400) <= 1 && r.y == 6, "strip centred at the top: " + r);
    check(im.getRGB(3, 250) == RulesOff.RED.getRGB(), "red edge");
    Rectangle r2 = RulesOff.paint(g, 800, 500, "Rules OFF", "a long reason ".repeat(20));
    check(r2.height > r.height && r2.width <= 800 - 140 + 44, "a long reason wraps, the strip grows: " + r2);
    g.dispose();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
