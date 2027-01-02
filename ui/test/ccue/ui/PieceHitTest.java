// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/** PieceHit: a click means the piece drawn on top there; the whole of a Leader that shows is the Leader; a margin round
 *  a Leader where nothing is drawn; tilted outlines; a point in every piece that shows. */
public final class PieceHitTest {
  static int fails, checks;
  static void check(String what, boolean ok) { checks++; if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    // a Leader block drawn first (behind, up and right), then his unit's blocks over its lower left: the Akragas case
    PieceHit h = new PieceHit(3);
    int L = 1, U = 2, OTHER = 3;
    h.add(L, PieceHit.Role.LEADER, 40, 0, 30, 40);       // Leader 40..70 x 0..40
    h.add(U, PieceHit.Role.UNIT, 20, 20, 30, 30);        // unit 20..50 x 20..50, over the Leader's lower left
    h.add(U, PieceHit.Role.UNIT, 25, 25, 30, 30);        // a second block of the unit
    check("the Leader's top left shows: his", h.at(42, 5) == L);
    check("the Leader's bottom right shows: his", h.at(68, 38) == L);
    check("the Leader's right half, low down: his (the old strip test gave this to the unit)", h.at(60, 30) == L);
    check("over the Leader where his unit's blocks cover him: the unit", h.at(45, 30) == U);
    check("the unit alone: the unit", h.at(22, 45) == U);
    check("just right of the Leader, nothing drawn: still the Leader (margin)", h.at(72, 20) == L);
    check("well clear of everything: none", h.at(90, 20) == -1);
    check("just left of the unit: none (no margin round a unit)", h.at(18, 40) == -1);
    double share = h.shownShare(L);
    check("about 80% of the Leader shows (" + Math.round(share * 100) + "%)", share > 0.75 && share < 0.85);
    Point2D m = h.middle(L);
    check("the Leader's middle is his", m != null && h.at(m.getX(), m.getY()) == L);
    Point2D mu = h.middle(U);
    check("the unit's middle is the unit's", mu != null && h.at(mu.getX(), mu.getY()) == U);
    check("ids in the order first drawn", h.ids().size() == 2 && h.ids().get(0) == L && h.ids().get(1) == U);

    // a Leader drawn in front (a standard, a figure): all of him
    PieceHit f = new PieceHit(3);
    f.add(U, PieceHit.Role.UNIT, 0, 0, 40, 40);
    f.add(L, PieceHit.Role.LEADER, 30, 10, 20, 40);
    check("a Leader in front: all of him, over his unit too", f.at(35, 20) == L && f.shownShare(L) > 0.99);
    check("the unit where he isn't", f.at(10, 10) == U);

    // fully hidden piece: no middle, no share
    PieceHit z = new PieceHit(3);
    z.add(L, PieceHit.Role.LEADER, 10, 10, 10, 10);
    z.add(U, PieceHit.Role.UNIT, 0, 0, 40, 40);
    check("a Leader hidden wholly: no middle", z.middle(L) == null && z.shownShare(L) == 0 && z.shownArea(L) == 0);
    check("a click there is the unit's", z.at(15, 15) == U);

    // tilted board: outlines given through the tilt (a squash and shear), clicks in the same coordinates
    AffineTransform tilt = new AffineTransform(1, 0, 0.3, 0.7, 0, 0);
    PieceHit t = new PieceHit(3);
    t.add(L, PieceHit.Role.LEADER, tilt.createTransformedShape(new Rectangle2D.Double(40, 0, 30, 40)));
    t.add(U, PieceHit.Role.UNIT, tilt.createTransformedShape(new Rectangle2D.Double(20, 20, 30, 30)));
    Point2D pl = tilt.transform(new Point2D.Double(62, 10), null), pu = tilt.transform(new Point2D.Double(30, 40), null);
    check("tilted: the Leader where he shows", t.at(pl.getX(), pl.getY()) == L);
    check("tilted: the unit", t.at(pu.getX(), pu.getY()) == U);
    Point2D tm = t.middle(L);
    check("tilted: the Leader's middle is his", tm != null && t.at(tm.getX(), tm.getY()) == L);


    // one outline per block: a Leader showing through the gap between two blocks is pressed there (never a unit box)
    PieceHit gp = new PieceHit(3);
    gp.add(L, PieceHit.Role.LEADER, 0, 0, 60, 30);
    gp.add(U, PieceHit.Role.UNIT, 0, 10, 25, 30);
    gp.add(U, PieceHit.Role.UNIT, 35, 10, 25, 30);
    check("the gap between two blocks: the Leader behind", gp.at(30, 20) == L);
    check("below the Leader, in the gap: nothing (the game falls back to the hex)", gp.at(30, 35) == -1);

    // a picture: only its drawn pixels count, its clear corners fall through to what is behind
    java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(20, 20, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    for (int x = 0; x < 20; x++) for (int y = 0; y < 20; y++) if (x >= 5 && x < 15) im.setRGB(x, y, 0xff336699);   // a staff-like middle band
    PieceHit pi = new PieceHit(0);
    pi.add(U, PieceHit.Role.UNIT, 0, 0, 40, 40);
    pi.addImage(L, PieceHit.Role.LEADER, im, 0, 0, 40, 40);   // drawn 2x: band from x 10 to 30
    check("a picture: its drawn band is the Leader", pi.at(20, 20) == L);
    check("a picture: its clear side shows the unit behind", pi.at(4, 20) == U && pi.at(36, 20) == U);
    double ps = pi.shownShare(L);
    check("a picture: all of what is drawn shows (" + Math.round(ps * 100) + "%)", ps > 0.97);
    Point2D pm = pi.middle(L);
    check("a picture: its middle is in the drawn band", pm != null && pm.getX() > 10 && pm.getX() < 30);
    AffineTransform tt = new AffineTransform(tilt); tt.translate(0, 0); tt.scale(2, 2);
    PieceHit pt = new PieceHit(0);
    pt.addImage(L, PieceHit.Role.LEADER, im, tt);
    Point2D in = tilt.transform(new Point2D.Double(20, 20), null), out = tilt.transform(new Point2D.Double(4, 20), null);
    check("a tilted picture: the band hit, the clear side not", pt.at(in.getX(), in.getY()) == L && pt.at(out.getX(), out.getY()) == -1);
    // another piece drawn on top (a marker) takes the click where it is drawn
    double la = h.shownArea(L);
    check("the Leader's pressable area about 960 (" + Math.round(la) + ")", la > 900 && la < 1020);
    h.add(OTHER, PieceHit.Role.OTHER, 60, 0, 10, 10);
    check("a counter drawn over the Leader takes its own spot", h.at(65, 5) == OTHER && h.at(50, 5) == L);
    h.clear();
    check("cleared", h.isEmpty() && h.at(50, 5) == -1);
    System.out.println(fails == 0 ? "ALL OK (" + checks + " checks)" : fails + " FAILED of " + checks);
    System.exit(fails == 0 ? 0 : 1);
  }
}
