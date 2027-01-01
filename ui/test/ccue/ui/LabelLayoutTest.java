package ccue.ui;

import java.util.Map;

/** Core LabelLayout: the table answers every flat mix, the Leader shows right of his unit and behind it, counters lie
 *  whole about the hex, only counters are marked as under the labels, the nearest match stands in. Prints ALL OK. */
public class LabelLayoutTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    Map<String, OneBlockLayout.Places> t = LabelLayout.table();
    check(t.size() >= 45, "table loaded (" + t.size() + " mixes)");
    for (OneBlockLayout.Mix m : LabelLayout.allMixes()) {
      OneBlockLayout.Places p = LabelLayout.get(m);
      String w = m.key();
      check(p != null && p.mix.equals(w), w + ": its own places");
      if (p == null) continue;
      check((p.unit != null) == (m.unit != null), w + ": unit as asked");
      check((p.leader != null) == m.leader, w + ": Leader as asked");
      check((p.base != null) == m.base, w + ": base block as asked");
      check((p.marker != null) == (m.marker != OneBlockLayout.Marker.NONE), w + ": marker as asked");
      check((p.flat != null) == m.flat, w + ": flat counter as asked");
      check(!p.markerUnder || p.marker != null, w + ": only a marker there is lies under the labels");
      check(!p.flatUnder || p.flat != null, w + ": only a flat counter there is lies under the labels");
      if (p.unit != null && p.leader != null && !m.base) {
        check(p.leader[0] > p.unit[0], w + ": Leader right of the unit");
        check(p.leader[1] < p.unit[1], w + ": Leader behind the unit");
      }
      for (double[] c : new double[][] { p.marker, p.flat }) if (c != null) check(OneBlockLayoutTest.out(c[0], c[1]) < 3, w + ": counter about the hex");
    }
    // the approved sheet's Paper Strength: tucked left and up, partly under the labels (Mark 19:59)
    OneBlockLayout.Places ps = LabelLayout.get(new OneBlockLayout.Mix(PieceSizes.Kind.FOOT, true, OneBlockLayout.Marker.SQUARE, true, false, false));
    check(ps.flatUnder && !ps.markerUnder, "Paper Strength under the labels, the square marker not");
    // Labels are never tilted: a tilted ask gets the flat places
    OneBlockLayout.Mix tilted = new OneBlockLayout.Mix(PieceSizes.Kind.MOUNTED, true, OneBlockLayout.Marker.NONE, false, false, true);
    check(LabelLayout.get(tilted) != null && LabelLayout.get(tilted).mix.endsWith("|0"), "tilted ask: the flat places");
    // a mix not in the table: the nearest one
    OneBlockLayout.Places n = LabelLayout.get(new OneBlockLayout.Mix(PieceSizes.Kind.LARGE, true, OneBlockLayout.Marker.ROUND, true, false, false));
    check(n != null && n.unit != null && n.leader != null, "nearest match for an elephant with Napoleonics' counters (" + (n == null ? null : n.mix) + ")");
    check(LabelLayout.baseW() > LabelLayout.baseH(), "base block: a Leader label laid across");
    // the label itself: face-on and bevelled, no drop shadow (Mark 19:42: the bevel must show)
    java.awt.image.BufferedImage pic = new java.awt.image.BufferedImage(20, 20, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    java.awt.image.BufferedImage sheet = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g = sheet.createGraphics(); g.scale(2, 2);
    java.awt.Color navy = new java.awt.Color(40, 60, 140);
    PieceLook.labelCounterBevelled(g, pic, navy, 10, 10, 24, 24, 1.2, 4, null); g.dispose();
    check((sheet.getRGB(70, 70) >>> 24) == 0 && (sheet.getRGB(73, 73) >>> 24) == 0, "no drop shadow beside the label");
    java.awt.Color tl = new java.awt.Color(sheet.getRGB(22, 40)), br = new java.awt.Color(sheet.getRGB(66, 40));
    check(tl.getRed() + tl.getGreen() + tl.getBlue() > navy.getRed() + navy.getGreen() + navy.getBlue(), "left edge lit");
    check(br.getRed() + br.getGreen() + br.getBlue() < navy.getRed() + navy.getGreen() + navy.getBlue(), "right edge shaded");
    java.awt.image.BufferedImage again = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g2 = again.createGraphics(); g2.scale(2, 2); PieceLook.labelCounterBevelled(g2, pic, navy, 10, 10, 24, 24, 1.2, 4, null); g2.dispose();
    check(again.getRGB(40, 40) == sheet.getRGB(40, 40), "the same face again (kept)");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
