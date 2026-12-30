package ccue.ui;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/** PieceSizes: the shared Labels and One block sizes (Mark, 30 Dec 2026, "go with medium"). Headless. */
public class PieceSizesTest {
  static int fails;
  static void check(boolean ok, String what) { if (ok) System.out.println("ok   " + what); else { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(PieceSizes.Kind.FOOT.wMm == 21 && PieceSizes.Kind.MOUNTED.wMm == 24, "medium: foot 21 mm, cavalry 24 mm");
    check(PieceSizes.Kind.LEADER.wMm == 18 && PieceSizes.Kind.LEADER.hMm == 22, "Leader 18 x 22 mm, tall");
    check(PieceSizes.Kind.FOOT_LEADER.wMm == 14 && PieceSizes.Kind.FOOT_LEADER.hMm == 18, "Samurai Battles foot Leader 14 x 18 mm, smaller");
    check(PieceSizes.Kind.MARKER.wMm == 13, "marker 13 mm");
    double u = TrueSize.unitsPerMm(75, TrueSize.GMT_HEX_MM), R = 75, apothem = R * Math.cos(Math.PI / 6);
    // every piece of the crowded case inside the hex (its inscribed circle is the strict test; corners are looser)
    for (boolean block : new boolean[] { false, true }) {
      double k = block ? PieceSizes.BLOCK_FACE : 1, um = PieceSizes.Kind.MOUNTED.wMm;
      Point2D un = PieceSizes.unitAt(um, true, block, u), ld = PieceSizes.leaderAt(um, block, u), mk = PieceSizes.markerAt(um, block, u);
      double[][] boxes = {
        { un.getX(), un.getY(), um * k * u, um * k * u },
        { ld.getX(), ld.getY(), PieceSizes.Kind.LEADER.wMm * k * u, PieceSizes.Kind.LEADER.hMm * k * u },
        { mk.getX(), mk.getY(), PieceSizes.Kind.MARKER.wMm * k * u, PieceSizes.Kind.MARKER.wMm * k * u } };
      boolean in = true;
      for (double[] b : boxes) for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {
        double x = b[0] + sx * b[2] / 2, y = b[1] + sy * b[3] / 2;
        if (!insideHex(x, y, R * 1.02)) in = false;
      }
      check(in, (block ? "One block" : "Labels") + ": cavalry, Leader and marker inside one hex");
    }
    check(PieceSizes.unitAt(21, false, false, u).distance(0, 0) == 0, "a unit alone stands in the middle");
    BufferedImage sq = new BufferedImage(57, 57, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = sq.createGraphics(); g.setColor(new Color(120, 70, 40)); g.fillRect(0, 0, 57, 57); g.setColor(Color.YELLOW); g.fillRect(6, 6, 45, 45); g.dispose();
    BufferedImage t = PieceSizes.tallFace(sq, PieceSizes.Kind.LEADER, true, null);
    check(Math.abs((double) t.getHeight() / t.getWidth() - 22.0 / 18) < 0.02, "a tall face 18 x 22");
    int bottom = t.getRGB(t.getWidth() / 2, (int) (t.getHeight() * 0.85));
    check(new Color(bottom).equals(Color.YELLOW), "the portrait fills the tall face (no blank strip)");
    check(new Color(t.getRGB(1, t.getHeight() / 2)).equals(new Color(120, 70, 40)), "a framed sticker keeps its frame");
    BufferedImage im = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = im.createGraphics(); PieceSizes.numeral(g2, 3, 50, 50, 100, 100); g2.dispose();
    Point2D at = PieceSizes.numeralAt(50, 50, 100, 100);
    check(at.getX() > 75 && at.getY() > 75 && (im.getRGB((int) at.getX(), (int) at.getY()) >>> 24) > 0, "the numeral at the lower right");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static boolean insideHex(double x, double y, double r) {   // pointy-top hex of circumradius r
    double ax = Math.abs(x), ay = Math.abs(y), ap = r * Math.cos(Math.PI / 6);
    return ax <= ap && ay <= r - ax * Math.tan(Math.PI / 6);
  }
}
