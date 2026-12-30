package ccue.ui;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/** Checks ccue.ui.StandingBlocks: every block inside its hex, back rows first, a Leader behind, shadows up and right. */
public class StandingBlocksTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    StandingBlocks sb = new StandingBlocks(new StandingBlocks.Spec());
    StandingBlocks.Spec s = sb.spec;
    double rr = s.hexR - s.marginMm * s.unitsPerMm / Math.cos(Math.PI / 6), half = rr * Math.cos(Math.PI / 6);
    for (double w : new double[] { 18, 22, 28 })
      for (int n = 1; n <= 6; n++)
        for (boolean two : new boolean[] { false, true })
          for (boolean leader : new boolean[] { false, true })
            for (double spread : new double[] { 1, 4 }) {
              if (two && spread > 1) continue;
              String what = "w" + w + " n" + n + (two ? " two up" : " file") + (leader ? " +Leader" : "") + " spread" + spread;
              double[][] g = sb.ground(n, two, w, leader, w == 22 ? 2 : 0, spread);
              check(g.length == n + (leader ? 1 : 0), what + ": places");
              // the unit's blocks back rows first: each foot no nearer the player than the next
              for (int i = 1; i < n; i++) check(g[i][1] >= g[i - 1][1] - 1e-9, what + ": back rows first");
              if (leader) { double front = -1e9; for (int i = 0; i < n; i++) front = Math.max(front, g[i][1]); check(g[n][1] < front, what + ": Leader behind the front block"); }
              if (w == 18 && n <= 4 || w == 22 && !two && n <= 3)   // these always fit whole (the biggest close up as far as they can)
                for (int i = 0; i < g.length; i++) {
                  double ww = i >= n ? s.leaderMm : w;
                  for (double x : new double[] { g[i][0] - ww / 2, g[i][0] + ww / 2 }) for (double y : new double[] { g[i][1] - s.depthMm, g[i][1] }) {
                    double bx = (x + (y < g[i][1] || x > g[i][0] ? s.sideMm() : 0)) * s.unitsPerMm, by = y * s.unitsPerMm;
                    check(Math.abs(bx) <= half + 1e-6 && Math.abs(bx) / Math.sqrt(3) + Math.abs(by) <= rr + 1e-6, what + ": inside the hex");
                  }
                }
              check(sb.ground(n, two, w, leader, w == 22 ? 2 : 0, spread) == g, what + ": cached");
            }
    // two up: the rear block shows beside the one in front (rearShow), the files apart
    double[][] inf = sb.ground(4, true, 18, false, 0, 1);
    check(inf[0][0] - inf[2][0] > s.sideMm(), "two up: rear block's strip shows");
    check(inf[1][0] - inf[0][0] > 18, "two up: two files");
    check(sb.leaderBeside(sb.ground(1, false, 22, true, 0, 1), 1, 22), "one block: Leader beside it");
    check(!sb.leaderBeside(sb.ground(4, true, 18, true, 0, 1), 4, 18), "four two up: Leader behind them");
    // standBack: moved back, never forward, a copy
    double[][] g = sb.ground(2, true, 18, true, 0, 1), b = sb.standBack(g, 18, 2);
    check(b != g && b[0][1] <= g[0][1] && b[0][0] == g[0][0], "standBack moves back");
    // standOn: a flat camera stands the foot where it was asked
    BufferedImage im = new BufferedImage(18 * 5 + 20, 18 * 5 + 12, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gi = im.createGraphics(); gi.setColor(java.awt.Color.RED); gi.fillRect(1, 11, 90, 90); gi.dispose();
    TiltView tv = new TiltView(); tv.setElevation(80); tv.setup(1000, 1000, 50, 100);
    Point2D hex = new Point2D.Double(500, 500);
    double[] at = sb.standOn(tv, hex, hex, new double[] { 0, 0 }, im, 1.0);
    check(at.length == 3 && at[2] > 0 && !Double.isNaN(at[0]), "standOn gives a place and scale");
    double[] behind = sb.standOn(tv, hex, hex, new double[] { 0, -20 }, im, 1.0);
    check(behind[1] < at[1], "standOn: further back stands higher up the picture");
    // the shadow lies up and to the right of the block's foot
    Object[] sh = sb.makeShadow(im);
    BufferedImage m = (BufferedImage) sh[0]; double ox = (Double) sh[1], oy = (Double) sh[2];
    check(ox + m.getWidth() > im.getWidth() - 20 + 10, "shadow reaches right of the block");
    check(oy + m.getHeight() >= im.getHeight() - 2, "shadow starts at the foot");
    check(oy < im.getHeight() - 30, "shadow goes up (back)");
    s.shadows = false; BufferedImage canvas = new BufferedImage(300, 300, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gc = canvas.createGraphics(); sb.shadow(gc, im, 50, 50, 1); gc.dispose();
    boolean any = false; for (int y = 0; y < 300 && !any; y++) for (int x = 0; x < 300; x++) if ((canvas.getRGB(x, y) >>> 24) != 0) { any = true; break; }
    check(!any, "shadows off: nothing drawn");
    s.shadows = true;
    // mountedFile: Napoleonics' cavalry unchanged; a small hex (Ancients' 37 mm against a 17.6 mm block) never meaner
    // than the plain file
    for (int n = 1; n <= 4; n++) for (boolean lb : new boolean[] { false, true })   // (Napoleonics stands 5 or 6 cavalry two up)
      check(java.util.Arrays.deepEquals(sb.mountedFile(n, 22, lb), sb.ground(n, false, 22, lb, 2, 4)), "Napoleonics' cavalry file n" + n + (lb ? " +Leader" : "") + " unchanged");
    StandingBlocks.Spec ca = new StandingBlocks.Spec();
    ca.hexR = 75; ca.unitsPerMm = 75 * Math.cos(Math.PI / 6) * 2 / 37.1; ca.depthMm = 6.8; ca.depthX = ca.depthY = 12; ca.padW = ca.padH = 12; ca.clear = 0; ca.leaderMm = 14.5;
    StandingBlocks cb = new StandingBlocks(ca);
    for (int n = 2; n <= 4; n++) {
      double plain = StandingBlocks.step(cb.ground(n, false, 17.6, false, 0, 1), n), got = StandingBlocks.step(cb.mountedFile(n, 17.6, false), n);
      check(got >= plain - 1e-6, "small hex n" + n + ": mounted file " + got + " not meaner than plain " + plain);
    }
    check(StandingBlocks.step(cb.mountedFile(3, 17.6, false), 3) > 6, "small hex, three cavalry: about Napoleonics' 6.75 mm step");
    // standardFoot: tucked in front of the second block, a quarter of the medal over its left edge, inside the hex
    for (StandingBlocks t : new StandingBlocks[] { sb, cb }) for (int n = 1; n <= 4; n++) {
      double w = t == sb ? 22 : 17.6, dia = LeaderMark.medal(w, true);
      double[][] gr = t.mountedFile(n, w, false); double[] f = t.standardFoot(gr, n, w, dia);
      StandingBlocks.Spec q = t.spec; double qr = (q.hexR - q.marginMm * q.unitsPerMm / Math.cos(Math.PI / 6)) / q.unitsPerMm;
      check(Math.abs(f[0]) / Math.sqrt(3) + Math.abs(f[1]) <= qr + 1e-6 && Math.abs(f[0]) <= qr * Math.cos(Math.PI / 6), "standard n" + n + ": foot inside the hex");
      if (n >= 2) {
        double[] sec = gr[n - 2];
        check(f[1] > sec[1] && f[1] < gr[n - 1][1], "standard n" + n + ": in front of the second block, behind the front one");
        double over = (f[0] + dia / 2 - (sec[0] - w / 2)) / dia;
        check(over > 0 && over < 0.5, "standard n" + n + ": medal a little over the second block (" + over + ")");
      }
    }
    double[] sa = sb.standardAt(tv, hex, hex, sb.mountedFile(3, 22, false), 3, 22, im, 1.0);
    check(sa.length == 5 && sa[2] > 0 && !Double.isNaN(sa[3]), "standardAt: a place, a medal, and the front block to clear");
    // v0.199.3: a smaller Leader block stands closer in to his unit (Mark: "smaller leader blocks (CCSB foot leader) can be
    // a little closer into their hex")
    StandingBlocks.Spec sbs = new StandingBlocks.Spec(); sbs.leaderMm = 21; StandingBlocks sbb = new StandingBlocks(sbs);
    for (boolean two : new boolean[] { false }) {   // two up he stands behind the files, centred on the same place
      double[][] big = sbb.ground(3, two, 16, true, 0, 1), small = sbb.ground(3, two, 16, true, 0, 1, 16);
      double[] bl = big[big.length - 1], sl = small[small.length - 1], bu = big[big.length - 2], su = small[small.length - 2];
      double gapBig = Math.abs(bl[0] - bu[0]) - 21 / 2.0, gapSmall = Math.abs(sl[0] - su[0]) - 16 / 2.0;
      check(gapSmall <= gapBig + 1e-6, (two ? "two up" : "a file") + ": the 16 mm Leader no farther from his unit than the 21 mm one (" + Math.round(gapSmall * 10) / 10.0 + " vs " + Math.round(gapBig * 10) / 10.0 + ")");
      check(sbb.ground(3, two, 16, true, 0, 1) == big, "the default Leader's places still cached apart");
    }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
