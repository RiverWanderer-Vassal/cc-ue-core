package ccue.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** Core DiceLanding: size, never on a fight's hex middle, two groups, on the board, the caption off the fight. */
public final class DiceLandingTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    double R = 30;
    DiceLanding.Size s = DiceLanding.size(18, 1.0, false);
    check(s.dieU == 30, "30 px floor: " + s.dieU);
    check(DiceLanding.size(18, 4, false).dieU == 18, "true size when zoomed in");
    DiceLanding.Size sr = DiceLanding.size(40, 1, true);
    check(sr.gap > DiceLanding.size(40, 1, false).gap && sr.rowH > DiceLanding.size(40, 1, false).rowH, "rings spread the dice");
    // the target at (300,300), the attacker at (352,300): the first candidate is the target itself (bad), the second open
    List<Point2D> fight = Arrays.asList(new Point2D.Double(300, 300), new Point2D.Double(352, 300));
    List<Point2D> cands = Arrays.asList(new Point2D.Double(300, 300), new Point2D.Double(274, 255));
    DiceLanding.Landing l = DiceLanding.place(cands, 3, 0, 0, s, R, 800, 600, null, 0, 0, fight, q -> true);
    check(DiceLanding.clear(l.pos, fight, R), "clear of the fight");
    for (int i = 0; i < 3; i++) for (Point2D f : fight) check(f.distance(l.pos[i][0], l.pos[i][1]) >= R * 0.62, "no die on a fight hex middle");
    check(l.split == 3, "one group");
    DiceLanding.Landing l2 = DiceLanding.place(Arrays.asList(new Point2D.Double(274, 255), new Point2D.Double(380, 360)), 3, 0, 0, s, R, 800, 600, null, 0, 0, fight, q -> true, q -> q[0][1] > 300);
    check(l2.pos[0][1] > 300, "the game's own places kept clear");
    double[][] g = DiceLanding.group(new Point2D.Double(5, 5), 6, 0, 0, 0, s, R, 800, 600, null, 0, 0);
    for (int i = 0; i < 6; i++) check(g[i][0] > 0 && g[i][1] > 0, "on the board");
    check(DiceLanding.score(true, false, false, true, 0) > DiceLanding.score(false, true, true, false, 50), "a fight hex is the last choice");
    // the caption keeps off the fight's hexes
    BufferedImage im = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB); Graphics2D gr = im.createGraphics();
    Rectangle2D box = new Rectangle2D.Double(200, 200, 100, 50);
    List<Shape> hexes = Collections.singletonList(new Rectangle2D.Double(150, 250, 300, 80));   // under the dice
    Rectangle2D c = DiceLanding.caption(gr, "French Line Infantry rolls 3 dice", 250, box, hexes, 600, Color.BLUE, R, 1);
    check(!c.intersects(hexes.get(0).getBounds2D()), "caption above the fight: " + c);
    check(DiceLanding.baseRing(100, 100, 30).getCenterY() > 100, "ring at the base");
    // a unit between two rolls takes its own press (Neptune, 31 Dec 2026)
    java.util.List<Rectangle2D> parts = java.util.Arrays.asList(new Rectangle2D.Double(100, 100, 60, 30), new Rectangle2D.Double(100, 135, 140, 14), new Rectangle2D.Double(300, 100, 60, 30));
    java.awt.geom.Point2D unit = new java.awt.geom.Point2D.Double(230, 115);
    check(!DiceLanding.pressed(parts, r -> r.contains(unit)), "a unit between two rolls is not the dice");
    check(DiceLanding.pressed(parts, r -> r.contains(310, 110)), "a die takes the press");
    check(DiceLanding.pressed(parts, r -> r.contains(200, 140)), "a caption takes the press");
    check(!DiceLanding.pressed(null, r -> true), "no dice, no press");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
