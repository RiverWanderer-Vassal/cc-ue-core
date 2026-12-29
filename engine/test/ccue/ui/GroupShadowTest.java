package ccue.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;

/** Core GroupShadow: one soft shape under the feet, nothing above them, never darker than one layer where feet overlap. */
public final class GroupShadowTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static int alpha(BufferedImage im, int x, int y) { return im.getRGB(x, y) >>> 24; }
  public static void main(String[] a) {
    BufferedImage im = new BufferedImage(200, 120, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics();
    java.util.List<Ellipse2D> feet = Arrays.asList(GroupShadow.foot(80, 80, 40), GroupShadow.foot(100, 76, 40), GroupShadow.foot(120, 72, 40));
    GroupShadow.paint(g, feet); g.dispose();
    int heart = alpha(im, 100, 76), max = (int) Math.round(GroupShadow.STRENGTH * 255) + 1;
    check(heart > 40 && heart <= max, "dark at the feet, one layer only: " + heart);
    check(alpha(im, 100, 40) == 0, "nothing above the feet (no figure darkened)");
    check(alpha(im, 80, 80) <= max && alpha(im, 90, 78) <= max, "overlapping feet never darker than one shadow");
    check(alpha(im, 64, 80) > 0 && alpha(im, 64, 80) < heart, "soft edge");
    // zoomed: the same shadow at twice the size
    BufferedImage z = new BufferedImage(400, 240, BufferedImage.TYPE_INT_ARGB); Graphics2D gz = z.createGraphics(); gz.scale(2, 2); GroupShadow.paint(gz, feet); gz.dispose();
    check(Math.abs(alpha(z, 200, 152) - heart) < 12, "same at a zoom");
    // figure on figure: a very faint edge only on the figures already drawn, never on the ground
    BufferedImage fig = new BufferedImage(20, 40, BufferedImage.TYPE_INT_ARGB);
    Graphics2D fg = fig.createGraphics(); fg.setColor(Color.RED); fg.fillRect(4, 0, 12, 40); fg.dispose();
    BufferedImage c = new BufferedImage(200, 120, BufferedImage.TYPE_INT_ARGB); Graphics2D gc = c.createGraphics();
    GroupShadow.Edges e = new GroupShadow.Edges();
    e.before(gc, fig, 100, 40, 20, 40); check(alpha(c, 105, 50) == 0, "first figure casts nothing");
    e.after(fig, 100, 40, 20, 40);   // (only noted: the canvas stays clear so the edge can be measured)
    e.before(gc, fig, 106, 44, 20, 40); gc.dispose();
    int on = alpha(c, 112, 60), edgeMax = (int) Math.round(GroupShadow.EDGE * 255) + 1;
    check(on > 0 && on <= edgeMax, "faint edge on the figure behind: " + on);
    check(alpha(c, 99, 60) == 0 && alpha(c, 130, 60) == 0, "nothing on the ground beside it");
    check(e.size() == 1, "one figure noted");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
