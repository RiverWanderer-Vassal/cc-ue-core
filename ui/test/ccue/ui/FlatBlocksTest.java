package ccue.ui;

import java.awt.Color;
import java.awt.image.BufferedImage;

/** Checks ccue.ui.FlatBlocks (flat multi-block layout) and ccue.ui.Bevel. */
public class FlatBlocksTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  /** Napoleonics' approved look (Mark, 1 Jan 2027 17:17-17:33). */
  static FlatBlocks.Spec napoleonics() {
    FlatBlocks.Spec s = new FlatBlocks.Spec();
    s.rowMoreMm = 3; s.footShiftMm = 4; s.mountedMoreMm = 6; s.twoUpGapMm = 5.96;
    return s;
  }
  /** Ancients' approved look (Mark, 1 Jan 2027 17:37-18:36). */
  static FlatBlocks.Spec ancients() {
    FlatBlocks.Spec s = new FlatBlocks.Spec();
    s.stepXmm = 0; s.stepYmm = 0; s.stepXshare = 0.27; s.stepYshare = 0.21; s.fit = false; s.kMax = 1; s.kMaxMounted = 1;
    s.kFileByN = new double[] { 1, 2.1, 2.1, 1.65, 1.35, 1.35, 1.35 }; s.twoUpKx = 2.0; s.twoUpKy = 1.7; s.twoUpGapFace = 0; s.twoUpGapShare = 1.18;
    s.leaderFollowsSpread = false; s.leaderGapShare = 0.98; s.leaderTwoUpX = 0.35; s.leaderTwoUpY = 0.30; s.leaderFileX = 0.30; s.leaderFileY = 0.46;
    s.markerMm = 16; s.centreGroup = true;
    return s;
  }
  static FlatBlocks.Ask ask(int n, double face, boolean twoUp, boolean mounted) {
    FlatBlocks.Ask a = new FlatBlocks.Ask(); a.n = n; a.faceW = face; a.sideX = 3.46; a.picW = face + 4; a.picH = face * (mounted ? 1 : 1.0) + 2.4; a.clear = 0.2;
    a.twoUp = twoUp; a.mounted = mounted; return a;
  }

  public static void main(String[] x) {
    FlatBlocks nap = new FlatBlocks(napoleonics());
    for (double face : new double[] { 18, 22 })
      for (int n = 1; n <= 6; n++)
        for (boolean lead : new boolean[] { false, true })
          for (boolean mark : new boolean[] { false, true }) {
            boolean two = face == 18 ? n >= 2 : n >= 5;
            FlatBlocks.Ask a = ask(n, face, two, face == 22);
            if (lead) { a.leaderW = 26; a.leaderH = 32; }
            a.marker = mark;
            String what = "nap " + face + " n" + n + (lead ? " +L" : "") + (mark ? " +M" : "");
            FlatBlocks.Layout l = nap.solve(a);
            check(l.blocks.length == n, what + ": blocks");
            check(nap.solve(a) == l, what + ": cached");
            for (int i = 1; i < n; i++) check(l.blocks[i][1] >= l.blocks[i - 1][1] - 1e-9, what + ": back rows first");
            if (n <= 4 && !two) for (double[] o : l.blocks) check(nap.inside(o[0], o[1], a.picW / 2 - a.clear, a.picH / 2 - a.clear, 0.99), what + ": inside the hex");
            check(l.k >= 1 && l.k <= 2.2 + 1e-9, what + ": spread in range");
            if (lead) {
              double front = -1e9; for (double[] o : l.blocks) front = Math.max(front, o[1]);
              check(l.leader != null && l.leader[1] < front, what + ": Leader behind the front block");
            } else check(l.leader == null, what + ": no Leader");
            if (mark) {
              check(l.marker != null, what + ": marker placed");
              check(nap.inside(l.marker[0], l.marker[1], a.picW > 0 ? nap.spec.markerMm / 2 : 0, nap.spec.markerMm / 2, 0.99), what + ": marker inside the hex");
              if (lead) check(l.marker[0] > l.leader[0], what + ": marker right of the Leader");
            } else check(l.marker == null, what + ": no marker");
          }
    // mounted two up stands balanced: its two files' overhang the same either side (the side face counted)
    FlatBlocks.Layout six = nap.solve(ask(6, 22, true, true));
    double minX = 1e9, maxX = -1e9; for (double[] o : six.blocks) { minX = Math.min(minX, o[0] - 13); maxX = Math.max(maxX, o[0] + 13); }
    check(Math.abs(minX + maxX) <= 3.46 + 0.1, "six cavalry about balanced across the hex (" + (minX + maxX) + ")");
    // foot two up stands right of the mounted balance by footShift
    FlatBlocks.Layout four = nap.solve(ask(4, 18, true, false));
    check(four.blocks[1][0] > four.blocks[0][0], "two up: left then right in a row");

    FlatBlocks anc = new FlatBlocks(ancients());
    // two foot blocks in one column (Mark 17:37): the game passes twoUp = false; each behind up and right of the other
    FlatBlocks.Layout two = anc.solve(ask(2, 16, false, false));
    check(two.blocks[0][0] > two.blocks[1][0] && two.blocks[0][1] < two.blocks[1][1], "Ancients: 2 foot in a column");
    // group centred in the hex
    FlatBlocks.Ask cav = ask(3, 21, false, true); cav.leaderW = 23.9; cav.leaderH = 29.6;
    FlatBlocks.Layout lc = anc.solve(cav);
    double gx0 = 1e9, gx1 = -1e9; for (double[] o : lc.blocks) { gx0 = Math.min(gx0, o[0] - cav.picW / 2); gx1 = Math.max(gx1, o[0] + cav.picW / 2); }
    gx0 = Math.min(gx0, lc.leader[0] - cav.leaderW / 2); gx1 = Math.max(gx1, lc.leader[0] + cav.leaderW / 2);
    check(Math.abs(gx0 + gx1) < 1e-6, "Ancients: group centred across");
    // on a base block: the unit closes up and stands on the block's face
    FlatBlocks.Ask fw = ask(4, 16, true, false); FlatBlocks.Layout open = anc.solve(fw);
    FlatBlocks.Ask fb = ask(4, 16, true, false); fb.base = true; FlatBlocks.Layout on = anc.solve(fb);
    check(on.base != null, "base block placed");
    double front = -1e9; for (double[] o : on.blocks) front = Math.max(front, o[1] + fb.picH / 2);
    check(on.base[1] < front && front < on.base[1] + on.base[3], "units stand on the base block's face");
    check(Math.abs(on.blocks[1][0] - on.blocks[0][0]) < Math.abs(open.blocks[1][0] - open.blocks[0][0]), "two up closes up on a base block");
    // a Leader alone: left, the base block right (Mark 18:07)
    FlatBlocks.Ask la = new FlatBlocks.Ask(); la.leaderW = 23.9; la.leaderH = 29.6; la.base = true; FlatBlocks.Layout ll = anc.solve(la);
    check(ll.leader[0] < ll.base[0] + ll.base[2] / 2, "Leader alone: left of the base block");
    // a marked unit on a base block with no Leader stands lower, the marker keeps its place (Mark 18:35)
    FlatBlocks.Ask mk = ask(4, 16, true, false); mk.base = true; mk.marker = true; FlatBlocks.Layout lm = anc.solve(mk);
    check(Math.abs(lm.blocks[0][1] - on.blocks[0][1] - anc.spec.markedDropMm) < 1e-6, "marked unit steps down on a base block");
    check(lm.marker[1] < lm.blocks[0][1], "marker above the rear blocks");
    // with a Leader on a base block: the marker just clear of his block, never under it (Mark 18:36)
    FlatBlocks.Ask ml = ask(4, 16, true, false); ml.base = true; ml.marker = true; ml.leaderW = 23.9; ml.leaderH = 29.6; FlatBlocks.Layout lml = anc.solve(ml);
    check(lml.marker[0] - anc.spec.markerMm / 2 >= lml.leader[0] + ml.leaderW / 2 + 1.4, "marker clear of the Leader");
    // base block alone
    FlatBlocks.Ask ba = new FlatBlocks.Ask(); ba.base = true; check(anc.solve(ba).base != null && anc.solve(ba).leader == null, "base block alone");

    // markerShowShare (Medieval, Mark 18:35): a mounted file of 3 or 4 with a Leader hides the usual spot; with the option
    // on the marker shows, the group no further out of the hex than it stood
    for (int n : new int[] { 1, 2, 3, 4 }) for (boolean mounted : new boolean[] { false, true }) {
      FlatBlocks.Spec sp = napoleonics(); sp.markerShowShare = 0.8; FlatBlocks rev = new FlatBlocks(sp);
      FlatBlocks.Ask q = ask(n, mounted ? 22 : 18, false, mounted); q.marker = true; q.leaderW = 24; q.leaderH = 30;
      FlatBlocks.Layout plain = nap.solve(q), shown = rev.solve(q);
      String w = "reveal " + (mounted ? "mounted " : "foot ") + n;
      double before = nap.shows(q, plain, plain.marker, nap.spec.markerMm), after = rev.shows(q, shown, shown.marker, sp.markerMm);
      check(after >= Math.min(0.8, before) - 1e-9 && after >= before - 1e-9, w + ": marker shows (" + Math.round(before * 100) + "% -> " + Math.round(after * 100) + "%)");
      check(rev.inside(shown.marker[0], shown.marker[1], sp.markerMm / 2, sp.markerMm / 2, sp.markerMarginMm - 1e-6), w + ": marker inside the hex");
      for (int i = 0; i < shown.blocks.length; i++) {   // each block no further out of the hex than it stood (Medieval: mounted 3 and 4 with a Leader)
        double[] b0 = plain.blocks[i], b1 = shown.blocks[i];
        check(!rev.inside(b0[0], b0[1], q.picW / 2, q.picH / 2, 0) || rev.inside(b1[0], b1[1], q.picW / 2, q.picH / 2, -1e-6), w + ": block " + i + " stays inside the hex");
      }
      if (before >= 0.8) check(shown.marker[0] == plain.marker[0] && shown.blocks[0][0] == plain.blocks[0][0], w + ": nothing moves when it already shows");
    }

    // Bevel: lighter at the top left, darker at the bottom right, the middle as it was
    BufferedImage im = new BufferedImage(60, 60, BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g = im.createGraphics(); g.setColor(new Color(160, 30, 30)); g.fillRect(0, 0, 60, 60); g.dispose();
    BufferedImage b = Bevel.of(im);
    check(Bevel.of(im) == b, "bevel cached");
    int tl = (b.getRGB(2, 2) >> 16) & 255, br = (b.getRGB(57, 57) >> 16) & 255, mid = (b.getRGB(30, 30) >> 16) & 255;
    check(tl > 160 && br < 160 && mid == 160, "bevel lights the top left, shades the bottom right (" + tl + " " + br + " " + mid + ")");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
