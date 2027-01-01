package ccue.ui;

import java.util.Map;

/** Core OneBlockLayout: the table answers every mix, pieces stay in the hex, the nearest match stands in. Prints ALL OK. */
public class OneBlockLayoutTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static final double RC = 54 / Math.sqrt(3);
  /** How far a point lies outside the hex (mm; 0 inside). */
  static double out(double x, double y) { double half = RC * Math.cos(Math.PI / 6); return Math.max(0, Math.max(Math.abs(x) - half, (Math.abs(x) / Math.sqrt(3) + Math.abs(y) - RC) * Math.cos(Math.PI / 6))); }

  public static void main(String[] a) {
    Map<String, OneBlockLayout.Places> t = OneBlockLayout.table();
    check(t.size() >= 80, "table loaded (" + t.size() + " mixes)");
    for (OneBlockLayout.Mix m : OneBlockLayout.allMixes()) {
      OneBlockLayout.Places p = OneBlockLayout.get(m);
      String w = m.key();
      check(p != null, w + ": places");
      if (p == null) continue;
      if (!p.mix.equals(w)) {   // the search found no place: the nearest mix stands in (only chariot/artillery, Battalion Mass and Iconic +1, tilted)
        check(w.equals("WIDE|1|R|1|0|1") && p.mix.equals("WIDE|1|R|0|0|1"), w + ": stands in with " + p.mix);
        continue;
      }
      check((p.unit != null) == (m.unit != null), w + ": unit as asked");
      check((p.leader != null) == m.leader, w + ": Leader as asked");
      check((p.base != null) == m.base, w + ": base block as asked");
      check((p.marker != null) == (m.marker != OneBlockLayout.Marker.NONE), w + ": marker as asked");
      check((p.flat != null) == m.flat, w + ": flat counter as asked");
      if (p.unit != null) {   // the unit's face about the hex: no corner more than 3 mm over (the rule: "up to 3 mm, not routine")
        double hw = m.unit.oneW() / 2, hh = m.unit.oneH() / 2, cy = m.tilted ? p.unit[1] - hh : p.unit[1];
        double o = Math.max(out(p.unit[0] - hw, cy + hh), out(p.unit[0] + hw, cy + hh));
        check(o <= 3.01, w + ": unit's foot inside the hex (" + o + " mm over)");
      }
      if (p.unit != null && p.leader != null && !m.base) {   // the Leader shows beyond the unit's right, behind it
        check(p.leader[0] > p.unit[0], w + ": Leader right of the unit");
        check(p.leader[1] < p.unit[1] + 0.01 || m.tilted && p.leader[1] <= p.unit[1] + 0.01, w + ": Leader behind the unit");
      }
      if (p.marker != null) check(out(p.marker[0], p.marker[1]) < 6, w + ": marker about the hex");
    }
    // a mix not in the table: the nearest one (Mark 15:53)
    OneBlockLayout.Mix odd = new OneBlockLayout.Mix(PieceSizes.Kind.LARGE, true, OneBlockLayout.Marker.ROUND, true, false, false);
    OneBlockLayout.Places n = OneBlockLayout.get(odd);
    check(n != null && n.leader != null && n.unit != null, "nearest match for an elephant with Napoleonics' counters (" + (n == null ? null : n.mix) + ")");
    check(OneBlockLayout.get(odd) == n, "same answer each time");
    // tilted: a block standing on the base block is carried along its lean, one off it is not
    OneBlockLayout.Places b = OneBlockLayout.get(new OneBlockLayout.Mix(PieceSizes.Kind.FOOT, false, OneBlockLayout.Marker.NONE, false, true, true));
    check(b != null && OneBlockLayout.onBase(b, b.base[1] - 5, 0.7) > 0 && OneBlockLayout.onBase(b, b.base[1] + 5, 0.7) == 0, "tilted: carried along the base block's lean");
    check(OneBlockLayout.baseTop(0, 0).getBounds2D().getWidth() > OneBlockLayout.baseW(), "flat: base block's top a parallelogram");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
