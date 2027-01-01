package ccue.ui;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/** PieceSizes: GMT's block sizes in the Labels and One block views, the Leader behind his unit on the right, the marker
 *  clear at the upper left, all inside the hex (Mark, 30 Dec 2026, 15:56-16:54). Headless. */
public class PieceSizesTest {
  static int fails;
  static void check(boolean ok, String what) { if (ok) System.out.println("ok   " + what); else { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(PieceSizes.Kind.FOOT.wMm == 16 && PieceSizes.Kind.MOUNTED.wMm == 21 && PieceSizes.Kind.LARGE.wMm == 26, "GMT's blocks: foot 16, cavalry 21, large 26 mm");
    check(PieceSizes.Kind.WIDE.wMm == 26 && PieceSizes.Kind.WIDE.hMm == 21, "artillery 26 x 21 mm");
    check(PieceSizes.Kind.LEADER.wMm == 21 && PieceSizes.Kind.LEADER.hMm == 26, "Leader 21 x 26 mm, tall");
    check(PieceSizes.Kind.FOOT_LEADER.wMm == 16 && PieceSizes.Kind.FOOT_LEADER.hMm == 21, "Samurai Battles foot Leader 16 x 21 mm");
    check(Math.abs(PieceSizes.Kind.MOUNTED.stickerMm() - 21 * 0.86) < 1e-9, "a label on a block is 86% of it");
    PieceSizes.Kind[] units = { PieceSizes.Kind.FOOT, PieceSizes.Kind.MOUNTED, PieceSizes.Kind.LARGE, PieceSizes.Kind.WIDE };
    PieceSizes.Kind[] leaders = { PieceSizes.Kind.LEADER, PieceSizes.Kind.FOOT_LEADER };
    long t0 = System.currentTimeMillis();
    for (boolean block : new boolean[] { false, true }) for (PieceSizes.Kind u : units) for (PieceSizes.Kind l : leaders) {
      PieceSizes.Places p = PieceSizes.places(u, l, block);
      double mk = PieceSizes.Kind.MARKER.wMm, d = block ? PieceSizes.DEPTH_MM : 0;
      double[][] boxes = { { p.unit.getX(), p.unit.getY(), u.wMm, u.hMm }, { p.leader.getX(), p.leader.getY(), l.wMm, l.hMm }, { p.marker.getX(), p.marker.getY(), mk, mk } };
      boolean in = true;
      for (double[] b : boxes) for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {
        double x = b[0] + sx * b[2] / 2, y = b[1] + sy * b[3] / 2;
        if (PieceSizes.margin(x, y) < PieceSizes.EDGE_MM - 1e-6) in = false;
        if (block && sx > 0 && PieceSizes.margin(x + d, y - d) < PieceSizes.EDGE_MM - 1e-6) in = false;   // its depth, up and right
      }
      String w = (block ? "One block" : "Labels") + ", " + u + " with " + l;
      check(in, w + ": unit, Leader and marker inside the hex, 1 mm clear");
      double ov = PieceSizes.overlap(p.leader.getX(), p.leader.getY(), l.wMm, l.hMm, p.unit.getX(), p.unit.getY(), u.wMm, u.hMm);
      check(ov > 0 && 1 - ov / (l.wMm * l.hMm) >= (u == PieceSizes.Kind.LARGE ? 0.55 : 0.80), w + ": the Leader touches his unit and most of him shows (" + Math.round(100 - 100 * ov / (l.wMm * l.hMm)) + "%)");
      check(p.leader.getX() >= p.unit.getX() && p.leader.getY() < p.unit.getY(), w + ": the Leader stands at the upper right");
      check(p.marker.getX() < p.leader.getX() && p.marker.getY() < p.unit.getY(), w + ": the marker at the upper left, beside the Leader");
      double dd = block ? PieceSizes.DEPTH_MM : 0;   // gap() works turned round (x negated)
      double gu = PieceSizes.gap(-p.marker.getX(), p.marker.getY(), mk, mk, -p.unit.getX(), p.unit.getY(), u.wMm, u.hMm, dd);
      double gl = PieceSizes.gap(-p.marker.getX(), p.marker.getY(), mk, mk, -p.leader.getX(), p.leader.getY(), l.wMm, l.hMm, dd);
      if (block && u == PieceSizes.Kind.LARGE && l == PieceSizes.Kind.LEADER) check(Math.min(gu, gl) >= 0, w + ": no room for the gap: the marker clear of both (" + Math.round(gu * 10) / 10.0 + ", " + Math.round(gl * 10) / 10.0 + " mm)");
      else check(Math.abs(gu - PieceSizes.MARKER_GAP_MM) < 0.15 && Math.abs(gl - PieceSizes.MARKER_GAP_MM) < 0.15,
          w + ": the marker the same gap from the unit and the Leader (" + Math.round(gu * 10) / 10.0 + ", " + Math.round(gl * 10) / 10.0 + " mm)");
      System.out.println("   " + w + ": unit " + p.unit + " leader " + p.leader + " marker " + p.marker);
    }
    System.out.println("places worked out in " + (System.currentTimeMillis() - t0) + " ms");
    // the Labels view's own sizes (Mark, 31 Dec 2026, 22:29 and 22:48): foot 24 mm, mounted 29.3 mm, the rest in proportion
    check(Math.abs(PieceSizes.Kind.FOOT.labelW() - 24) < 1e-9 && Math.abs(PieceSizes.Kind.MOUNTED.labelW() - 29.3) < 1e-9, "Labels: foot 24 mm, mounted 29.3 mm");
    check(Math.abs(PieceSizes.Kind.WIDE.labelW() - 26 * 29.3 / 21) < 1e-9 && Math.abs(PieceSizes.Kind.WIDE.labelH() - 29.3) < 1e-9, "Labels: artillery as tall as cavalry, wider in proportion");
    check(Math.abs(PieceSizes.Kind.LEADER.labelH() - 26 * 29.3 / 21) < 1e-9 && Math.abs(PieceSizes.Kind.FOOT_LEADER.labelW() - 24) < 1e-9, "Labels: a Leader with the mounted, a foot Leader with the foot");
    for (PieceSizes.Kind u : units) for (PieceSizes.Kind l : leaders) {
      PieceSizes.Places p = PieceSizes.labelPlaces(u, l);
      double mk = PieceSizes.Kind.MARKER.wMm;
      double[][] boxes = { { p.unit.getX(), p.unit.getY(), u.labelW(), u.labelH() }, { p.leader.getX(), p.leader.getY(), l.labelW(), l.labelH() }, { p.marker.getX(), p.marker.getY(), mk, mk } };
      boolean in = true;
      for (double[] b : boxes) for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2)
        if (PieceSizes.margin(b[0] + sx * b[2] / 2, b[1] + sy * b[3] / 2) < PieceSizes.EDGE_MM - 1e-6) in = false;
      String w = "Labels sizes, " + u + " with " + l;
      check(in, w + ": all inside the hex, 1 mm clear");
      double ov = PieceSizes.overlap(p.leader.getX(), p.leader.getY(), l.labelW(), l.labelH(), p.unit.getX(), p.unit.getY(), u.labelW(), u.labelH());
      double shows = 1 - ov / (l.labelW() * l.labelH());
      check(ov > 0 && shows <= PieceSizes.LABEL_LEADER_SHOWS + 0.01 && shows >= (u == PieceSizes.Kind.LARGE ? 0.05 : u == PieceSizes.Kind.WIDE ? 0.2 : 0.35), w + ": the Leader tucked in, " + Math.round(shows * 100) + "% shows");
      if (u != PieceSizes.Kind.LARGE) check(PieceSizes.overlap(p.marker.getX(), p.marker.getY(), mk, mk, p.unit.getX(), p.unit.getY(), u.labelW(), u.labelH()) == 0, w + ": the marker never over the unit");
    }
    // the One block view at the Labels view's absolute sizes (Mark, 1 Jan 2027, 11:09), the blocks' thickness counted (11:34), all inside the hex
    for (PieceSizes.Kind k : PieceSizes.Kind.values()) check(Math.abs(k.oneW() - k.labelW() * 0.85) < 1e-9 && Math.abs(k.oneH() - k.labelH() * 0.85) < 1e-9, "One block: " + k + " at 85% of its Labels size (Mark, 12:16)");
    for (PieceSizes.Kind k : PieceSizes.Kind.values()) check(Math.abs(k.oneD() / Math.min(k.oneW(), k.oneH()) - 11 / 79.0) < 1e-9, "One block: " + k + "'s thickness in proportion to its face (" + Math.round(k.oneD() * 100) / 100.0 + " mm)");
    for (PieceSizes.Kind u : units) for (PieceSizes.Kind l : leaders) {
      PieceSizes.Places p = PieceSizes.onePlaces(u, l);
      double uw = u.oneW(), uh = u.oneH(), lw = l.oneW(), lh = l.oneH(), dep = Math.max(u.oneD(), l.oneD());
      double[][] boxes = { { p.unit.getX(), p.unit.getY(), uw, uh }, { p.leader.getX(), p.leader.getY(), lw, lh } };
      boolean in = true;
      for (double[] b : boxes) for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2)
        if (PieceSizes.margin(b[0] + sx * b[2] / 2, b[1] + sy * b[3] / 2) < PieceSizes.EDGE_MM - 1e-6) in = false;
      // (boxMargin works turned round: its x is the mirror of the places')
      in &= PieceSizes.boxMargin(-p.unit.getX(), p.unit.getY(), uw, uh, u.oneD()) >= PieceSizes.EDGE_MM - 1e-6 && PieceSizes.boxMargin(-p.leader.getX(), p.leader.getY(), lw, lh, l.oneD()) >= PieceSizes.EDGE_MM - 1e-6;
      check(in, "One block sizes, " + u + " with " + l + ": inside the hex");
      double shows = 1 - PieceSizes.overlap(p.leader.getX(), p.leader.getY(), lw, lh, p.unit.getX(), p.unit.getY(), uw, uh) / (lw * lh);
      check(shows >= (u == PieceSizes.Kind.LARGE ? 0.15 : u == PieceSizes.Kind.WIDE ? 0.4 : 0.5), "One block sizes, " + u + " with " + l + ": enough of the Leader shows to know him (" + Math.round(shows * 100) + "%)");
      check(p.leader.getY() + lh / 2 <= p.unit.getY() + uh / 2 + 1e-9, "One block sizes, " + u + " with " + l + ": the unit's bottom edge level with or below the Leader's (it stands, not hangs)");
    }
    check(PieceSizes.tiltFor("BLOCKS") && PieceSizes.tiltFor("FIGURES") && PieceSizes.tiltFor("ONE_NUMBER") && PieceSizes.tiltFor("ONE_ICONS") && !PieceSizes.tiltFor("LABELS") && !PieceSizes.tiltFor("LABELS_UE") && !PieceSizes.tiltFor(null), "the tilted board in Blocks, Figures and One block, never Labels");
    // the unit's code: one size on every label
    BufferedImage ci = new BufferedImage(400, 200, BufferedImage.TYPE_INT_ARGB);
    int[] chs = new int[2]; String[] codes = { "LN", "GHC" };
    for (int i = 0; i < 2; i++) {
      Graphics2D gg = ci.createGraphics(); gg.setComposite(AlphaComposite.Clear); gg.fillRect(0, 0, 400, 200); gg.setComposite(AlphaComposite.SrcOver);
      PieceSizes.codeMm(gg, codes[i], 200, 100, 10); gg.dispose();
      int y0 = 200, y1 = 0; for (int y = 0; y < 200; y++) for (int x = 0; x < 400; x++) { Color c = new Color(ci.getRGB(x, y), true); if (c.getAlpha() > 200 && c.getRed() < 40) { y0 = Math.min(y0, y); y1 = Math.max(y1, y); } }
      chs[i] = y1 - y0 + 1;
    }
    check(Math.abs(chs[0] - 57) <= 2 && Math.abs(chs[0] - chs[1]) <= 2, "the code's capitals 5.7 mm high on every label, round letters a hair over (" + chs[0] + ", " + chs[1] + " at 10 units a mm)");
    check(PieceSizes.alone().distance(0, 0) == 0, "a unit alone stands in the middle");
    // a framed square sticker: its frame redrawn at the unit's width, the portrait filling the rest
    BufferedImage sq = new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = sq.createGraphics(); g.setColor(new Color(120, 70, 40)); g.fillRect(0, 0, 50, 50); g.setColor(Color.YELLOW); g.fillRect(3, 3, 44, 44); g.dispose();
    check(PieceSizes.frameWidth(sq) == 3, "the frame drawn into the art is found (3 px)");
    BufferedImage t = PieceSizes.tallFace(sq, PieceSizes.Kind.LEADER, true, null, 1.2);
    check(Math.abs((double) t.getHeight() / t.getWidth() - 26.0 / 21) < 0.02, "a tall face 21 x 26");
    int fr = 0; while (new Color(t.getRGB(fr, t.getHeight() / 2)).equals(new Color(120, 70, 40))) fr++;
    check(Math.abs(fr - t.getWidth() * 1.2 / 21) <= 1.5, "his frame is drawn 1.2 mm wide, as the unit's (" + fr + " px)");
    check(new Color(t.getRGB(t.getWidth() / 2, (int) (t.getHeight() * 0.85))).equals(Color.YELLOW), "the portrait fills the tall face");
    // tall art (Samurai Battles) keeps all of its picture: a mark at its foot still shows
    BufferedImage tall = new BufferedImage(54, 72, BufferedImage.TYPE_INT_ARGB);
    g = tall.createGraphics(); g.setColor(Color.BLUE); g.fillRect(0, 0, 54, 72); g.setColor(Color.WHITE); g.fillRect(3, 3, 48, 66); g.setColor(Color.RED); g.fillRect(3, 62, 48, 7); g.dispose();
    BufferedImage tt = PieceSizes.tallFace(tall, PieceSizes.Kind.LEADER, true, null, 0.6);
    check(new Color(tt.getRGB(tt.getWidth() / 2, tt.getHeight() - (int) (tt.getWidth() * 0.6 / 21) - 3)).equals(Color.RED), "tall Leader art keeps its foot (nothing cut off)");
    // Napoleonics: a line drawn into the portrait is taken off, so the game's edge is the same on every label
    BufferedImage lined = new BufferedImage(42, 53, BufferedImage.TYPE_INT_ARGB);
    g = lined.createGraphics(); g.setColor(new Color(218, 33, 41)); g.fillRect(0, 0, 42, 53); g.setColor(new Color(223, 198, 153)); g.fillRect(2, 2, 38, 49); g.dispose();
    BufferedImage nl = PieceSizes.tallFace(lined, PieceSizes.Kind.LEADER, false, null, 0);
    check(!new Color(nl.getRGB(0, nl.getHeight() / 2)).equals(new Color(218, 33, 41)), "an unframed portrait loses the line in its art");
    // a label on a block: its printed frame off, the face's shape, never stretched
    BufferedImage fr9 = new BufferedImage(102, 102, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gf = fr9.createGraphics(); gf.setColor(new Color(1, 50, 127)); gf.fillRect(0, 0, 102, 102); gf.setColor(new Color(166, 224, 249)); gf.fillRect(3, 3, 96, 96);
    gf.setColor(Color.BLACK); gf.fillOval(41, 41, 20, 20); gf.dispose();
    BufferedImage ob = PieceSizes.onBlock(fr9, 21, 21);
    check(new Color(ob.getRGB(0, ob.getHeight() / 2)).equals(new Color(166, 224, 249)), "a label on a block loses its printed frame");
    BufferedImage tall9 = PieceSizes.onBlock(new BufferedImage(62, 80, BufferedImage.TYPE_INT_ARGB), 21, 26);
    check(Math.abs(tall9.getWidth() / (double) tall9.getHeight() - 19.0 / 24) < 0.02, "a Leader's label takes the tall face's shape less the margin");
    BufferedImage circ = new BufferedImage(80, 80, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gc = circ.createGraphics(); gc.setColor(Color.WHITE); gc.fillRect(0, 0, 80, 80); gc.setColor(Color.BLACK); gc.fillOval(10, 10, 60, 60); gc.dispose();
    BufferedImage cs = PieceSizes.onBlock(circ, 21, 26);   // square on tall: trimmed at the sides, the circle stays round
    int cx0 = cs.getWidth(), cx1 = 0, cy0 = cs.getHeight(), cy1 = 0;
    for (int y = 0; y < cs.getHeight(); y++) for (int x = 0; x < cs.getWidth(); x++) if (new Color(cs.getRGB(x, y)).getRed() < 60) { cx0 = Math.min(cx0, x); cx1 = Math.max(cx1, x); cy0 = Math.min(cy0, y); cy1 = Math.max(cy1, y); }
    check(Math.abs((cx1 - cx0) - (cy1 - cy0)) <= 2, "a square picture on a tall face is not stretched (" + (cx1 - cx0) + " x " + (cy1 - cy0) + ")");
    double[] lb = PieceSizes.labelOnBlockMm(16, 16);
    check(lb[0] == 14 && lb[1] == 14, "a 16 mm block's label is 14 mm: 1 mm all round");
    // Labels and One block: the numeral, the same distance from the picture's corner whatever the frame
    BufferedImage im = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = im.createGraphics(); PieceSizes.numeralOn(g2, 3, 0, 0, 100, 100, 100, false); g2.dispose();
    int lo = 100, hi = 0; for (int x = 0; x < 100; x++) for (int y = 50; y < 100; y++) if ((im.getRGB(x, y) >>> 24) > 0) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
    check(lo > 65 && hi >= 90, "the numeral near the picture's lower right corner, not on it");
    // multi-block: the small black disc, 7.5 mm across
    BufferedImage imd = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gd = imd.createGraphics(); PieceSizes.strengthBadge(gd, 3, 90, 90, 4); gd.dispose();
    int l2 = 100, h2 = 0; for (int x = 0; x < 100; x++) for (int y = 0; y < 100; y++) if ((imd.getRGB(x, y) >>> 24) > 0) { l2 = Math.min(l2, x); h2 = Math.max(h2, x); }
    check(Math.abs((h2 - l2 + 1) - 30) <= 1, "the disc 7.5 mm across (" + (h2 - l2 + 1) + ")");
    Color c = new Color(imd.getRGB(l2 + 4, 75), true);
    check(c.getRed() < 40 && c.getAlpha() > 150, "the disc is black");
    BufferedImage im2 = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g3 = im2.createGraphics(); BannerTrack.badge(g3, "4", new Rectangle(0, 0, 100, 100), new Font("SansSerif", Font.BOLD, 19)); g3.dispose();
    Color e = new Color(im2.getRGB(95, 96), true);
    check(e.getRed() < 40 && e.getAlpha() > 150, "the edge's strength is the same black disc");
    BufferedImage im3 = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g4 = im3.createGraphics(); BannerTrack.badge(g4, "4", new Rectangle(0, 0, 100, 100), new Font("SansSerif", Font.BOLD, 19), true); g4.dispose();
    check((im3.getRGB(95, 96) >>> 24) == 0 || new Color(im3.getRGB(95, 96), true).getRed() > 40, "in Labels and One block the edge shows the numeral, not the disc");
    // v0.199.0: one numeral size on every piece (Mark 19:06), the same whatever the block
    int[] hs = new int[2]; double[][] picks = {{56, 56}, {96, 96}};
    for (int i = 0; i < 2; i++) {
      BufferedImage q = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
      Graphics2D gq = q.createGraphics(); PieceSizes.numeralMm(gq, 3, 10, 10, picks[i][0], picks[i][1], 4); gq.dispose();
      int tp = 999, bo = -1; for (int y = 0; y < 120; y++) for (int x = 0; x < 120; x++) if ((q.getRGB(x, y) >>> 24) > 0) { tp = Math.min(tp, y); bo = Math.max(bo, y); }
      hs[i] = bo - tp;
    }
    check(Math.abs(hs[0] - hs[1]) <= 1, "the numeral is one size on a 14 mm and a 24 mm picture (" + hs[0] + ", " + hs[1] + ")");
    check(Math.abs(hs[0] - PieceSizes.NUMERAL_MM * 4) < 6, "the numeral about 6.3 mm high with its edge (" + hs[0] + ")");
    // Leader names on a plate: cream in game, army colour before the game, readable ink
    BufferedImage pl = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gp = pl.createGraphics(); java.awt.geom.Rectangle2D.Double pb = LeaderName.plate(gp, "Hannibal", 100, 80, 4, null); gp.dispose();
    check(pb != null && pb.getMaxY() <= 80 - 3.9 && Math.abs(pb.getCenterX() - 100) < 0.01, "the name plate centred above the piece, clear of it");
    Color pc = new Color(pl.getRGB((int) pb.getX() + 3, (int) pb.getCenterY()), true);
    check(pc.getRed() > 230 && pc.getGreen() > 220, "the in-game plate is cream");
    BufferedImage pr = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gr = pr.createGraphics(); java.awt.geom.Rectangle2D.Double rb = LeaderName.plate(gr, "Miloradovich", 100, 80, 4, null, new java.awt.geom.Rectangle2D.Double(60, 40, 80, 40)); gr.dispose();
    check(rb.getWidth() < pb.getWidth() * 1.6 && rb.getMinX() >= 60 - 0.01 && rb.getMaxX() <= 140 + 0.01, "a long name shrinks to stay inside its room (" + Math.round(rb.getWidth()) + " px)");
    check(LeaderName.inkOn(new Color(40, 60, 150)).equals(Color.WHITE) && !LeaderName.inkOn(new Color(240, 200, 40)).equals(Color.WHITE), "white text on a dark army plate, dark on a light one");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
