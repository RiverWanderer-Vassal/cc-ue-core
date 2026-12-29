package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Core PieceLook: the shared piece painters draw where asked. */
public final class PieceLookTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BufferedImage im = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics();
    BufferedImage pic = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
    Graphics2D pg = pic.createGraphics(); pg.setColor(Color.GREEN); pg.fillRect(0, 0, 10, 10); pg.dispose();
    PieceLook.labelCounter(g, pic, Color.BLUE, 20, 20, 57, 55, 2, 10, null);
    check(im.getRGB(21, 25) == Color.BLUE.getRGB(), "frame in the army colour");
    check(im.getRGB(48, 50) == Color.GREEN.getRGB(), "picture in its window");
    PieceLook.labelTag(g, "LN", 48, 20, 10);
    check(im.getRGB(48, 21) != Color.BLUE.getRGB(), "tag drawn in the band");
    PieceLook.labelStrength(g, 4, 150, 150, 12);
    check(im.getRGB(150 - 10, 150) == Color.WHITE.getRGB() || im.getRGB(150, 150 - 10) == Color.WHITE.getRGB(), "strength disc white");
    PieceLook.classicBlock(g, Color.RED, 100, 40, 40, 40, 8);
    check(im.getRGB(105, 75) == Color.RED.getRGB(), "classic block face");
    check(PieceLook.shade(Color.WHITE, 0.5).getRed() == 127 && PieceLook.shade(Color.BLACK, 1.5).getRed() == 127, "shade");
    check(PieceLook.Style.values().length == 4 && PieceLook.Hover.valueOf("SUMMARY") != null, "the choices");
    g.dispose();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
