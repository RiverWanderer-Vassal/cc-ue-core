package ccue.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** TiltView and ProjectingGraphics (the tilted board, from CCN 0.1.250): the camera's projection and its inverse, upright
 *  pieces and clicks on them, the camera angle's range, the warped board picture and plane drawing. Headless. Prints ALL OK. */
public class TiltViewTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    double bw = 1300, bh = 900, R = 50;
    TiltView tv = new TiltView();
    tv.setup(bw, bh, R * 1.3, R);
    check(Math.abs(tv.width() - bw) < 1e-6 && tv.height() > R * 1.3 && tv.height() < bh, "the tilted board is the board's width, and shorter than the board: " + tv.height());
    check(tv.piece() == R, "the piece size is kept");

    double worst = 0;
    java.util.Random r = new java.util.Random(5);
    for (int i = 0; i < 1000; i++) {
      double x = r.nextDouble() * bw, y = r.nextDouble() * bh;
      Point2D t = tv.toTilt(x, y), b = tv.toBoard(t.getX(), t.getY());
      worst = Math.max(worst, b.distance(x, y));
    }
    check(worst < 1e-6, "board -> tilt -> board comes back: worst " + worst);

    Point2D farL = tv.toTilt(0, 0), farR = tv.toTilt(bw, 0), nearL = tv.toTilt(0, bh), nearR = tv.toTilt(bw, bh);
    check(farR.getX() - farL.getX() < nearR.getX() - nearL.getX() - 1, "the far edge is narrower than the near one");
    check(Math.abs(nearR.getX() - nearL.getX() - bw) < 1e-6, "the near edge fills the width");
    check(farL.getY() > R * 1.3 - 1e-6 && farL.getY() < nearL.getY(), "the far edge is at the top, below the headroom");
    check(tv.scaleAt(bw / 2, 0) < tv.scaleAt(bw / 2, bh), "far pieces are smaller than near ones");

    // an upright piece: a point on it comes back to the board point it was drawn at
    Point2D at = new Point2D.Double(400, 300), on = new Point2D.Double(410, 280);
    Point2D drawn = tv.upright(at).transform(on, null), back = tv.toBoardUpright(drawn.getX(), drawn.getY(), at);
    check(back.distance(on) < 1e-9, "a click on an upright piece finds the point on it");
    Point2D anchor = tv.upright(at).transform(at, null);
    check(anchor.distance(tv.toTilt(at.getX(), at.getY())) < 1e-9, "an upright piece stands where its anchor lies");

    // the camera's angle
    check(tv.setElevation(5) && tv.elevation() == TiltView.MIN_ELEVATION, "the angle stops at its lowest");
    check(tv.setElevation(99) && tv.elevation() == TiltView.MAX_ELEVATION, "and at its highest");
    tv.setup(bw, bh, R * 1.3, R); double h80 = tv.height();
    tv.setElevation(30); tv.setup(bw, bh, R * 1.3, R);
    check(tv.height() < h80, "a lower camera makes a shorter board");
    tv.setElevation(TiltView.ELEVATION); tv.setup(bw, bh, R * 1.3, R);

    // the board picture: left half red, right half blue, drawn into a window that shows the tilted board at 0.8
    int W = 1100, Hh = (int) Math.ceil(tv.height() * 0.8);
    BufferedImage im = new BufferedImage(W, Hh, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); g.scale(0.8, 0.8);
    tv.paintBoard(g, "k1", fg -> { fg.setColor(Color.RED); fg.fill(new Rectangle2D.Double(0, 0, bw / 2, bh)); fg.setColor(Color.BLUE); fg.fill(new Rectangle2D.Double(bw / 2, 0, bw / 2, bh)); },
        0, 0, bw, bh, new Rectangle2D.Double(0, 0, tv.width(), tv.height()), () -> { });
    g.dispose();
    check(tv.warps() == 1 && tv.flats() == 1, "the first picture is made at once: " + tv.warps() + " warp, " + tv.flats() + " flat");
    check(px(im, tv, 0.8, bw * 0.25, bh * 0.5) == Color.RED.getRGB(), "the left of the board is red");
    check(px(im, tv, 0.8, bw * 0.75, bh * 0.1) == Color.BLUE.getRGB(), "the far right is blue");
    check((im.getRGB(3, 3) >>> 24) == 0, "nothing is drawn above the far corner (headroom)");

    // the same key again: no new pictures
    g = im.createGraphics(); g.scale(0.8, 0.8);
    tv.paintBoard(g, "k1", fg -> { throw new AssertionError("redrawn"); }, 0, 0, bw, bh, new Rectangle2D.Double(0, 0, tv.width(), tv.height()), () -> { });
    g.dispose();
    check(tv.warps() == 1 && tv.flats() == 1, "an unchanged board is drawn from the cache");

    // plane drawing: a square on the board lands where the projection puts it; upright text and shapes stand at their centre
    BufferedImage p = new BufferedImage(W, Hh, BufferedImage.TYPE_INT_ARGB);
    Graphics2D pg0 = p.createGraphics(); pg0.scale(0.8, 0.8);
    ProjectingGraphics pg = new ProjectingGraphics(pg0, tv, ProjectingGraphics.Mode.PLANE);
    pg.setColor(Color.GREEN); pg.fill(new Rectangle2D.Double(900, 600, 100, 100));
    pg.dispose();
    check(px(p, tv, 0.8, 950, 650) == Color.GREEN.getRGB(), "a square drawn on the board lies where the board is");
    check((px(p, tv, 0.8, 850, 650) >>> 24) == 0, "and not beside it");
    Shape s = new ProjectingGraphics((Graphics2D) pg0.create(), tv, ProjectingGraphics.Mode.PLANE).project(new Rectangle2D.Double(900, 600, 100, 100));
    Rectangle2D sb = s.getBounds2D(); Point2D c0 = tv.toTilt(900, 600), c1 = tv.toTilt(1000, 700);
    check(Math.abs(sb.getMinX() - Math.min(c0.getX(), tv.toTilt(900, 700).getX())) < 0.5 && Math.abs(sb.getMaxY() - c1.getY()) < 0.5, "projected shapes follow the corners");
    ProjectingGraphics ug = new ProjectingGraphics((Graphics2D) pg0.create(), tv, ProjectingGraphics.Mode.UPRIGHT);
    Rectangle2D ub = ug.project(new Rectangle2D.Double(900, 600, 100, 100)).getBounds2D();
    check(Math.abs(ub.getWidth() - ub.getHeight()) < 1e-6, "upright shapes keep their proportions");
    // anchored: a card and the strip along its foot, drawn in two calls, stand as one (CCA 0.1.197's grey line)
    Rectangle2D card = new Rectangle2D.Double(900, 300, 120, 180), strip = new Rectangle2D.Double(900, 474, 120, 6);
    Rectangle2D loose = ug.project(strip).getBounds2D(), cb = ug.project(card).getBounds2D();
    check(Math.abs(loose.getMaxY() - cb.getMaxY()) > 1, "(each call alone stands at its own centre)");
    ProjectingGraphics ag = ug.anchored(new Point2D.Double(card.getCenterX(), card.getCenterY()));
    Rectangle2D ac = ag.project(card).getBounds2D(), as = ag.project(strip).getBounds2D();
    check(Math.abs(as.getMaxY() - ac.getMaxY()) < 1e-6 && Math.abs(as.getMinX() - ac.getMinX()) < 1e-6 && Math.abs(as.getWidth() - ac.getWidth()) < 1e-6,
        "anchored upright parts keep together");
    check(Math.abs(ac.getCenterX() - cb.getCenterX()) < 1e-6 && Math.abs(ac.getCenterY() - cb.getCenterY()) < 1e-6, "anchored at the thing's centre, it stands where it did");
    ag.dispose();
    pg0.dispose();

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
  /** The window's pixel over board point (x, y), with the window at {@code s} pixels per tilt unit. */
  static int px(BufferedImage im, TiltView tv, double s, double x, double y) {
    Point2D t = tv.toTilt(x, y);
    return im.getRGB((int) (t.getX() * s), (int) (t.getY() * s));
  }
}
