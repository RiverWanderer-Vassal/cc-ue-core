package ccue.ui;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Core OpeningCounts and CentredPair. Prints ALL OK. */
public class OpeningCentredTest {
  static int fails;
  static void check(String what, boolean ok) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  public static void main(String[] a) {
    OpeningCounts<String> oc = new OpeningCounts<>(); int[] deals = { 0 };
    check("before the start: the copy", "copy".equals(oc.of("game", false, "A", () -> { deals[0]++; return "copy"; })));
    check("the same set-up: dealt once", "copy".equals(oc.of("game", false, "A", () -> { deals[0]++; return "copy2"; })) && deals[0] == 1);
    check("a new set-up: dealt again", "copy2".equals(oc.of("game", false, "B", () -> { deals[0]++; return "copy2"; })) && deals[0] == 2);
    check("started: the game itself", "game".equals(oc.of("game", true, "B", () -> "x")));
    check("a deal that fails: the game itself", "other".equals(oc.of("other", false, "C", () -> { throw new IllegalStateException(); })));
    double r = 30;
    List<double[]> seen = Arrays.asList(new double[] { -20, -10, 0, 10 }), foot = seen;
    double[] s = CentredPair.shift(seen, foot, r);
    check("a group left of the middle moves right to it", Math.abs(s[0] - 10) < 1e-9 && Math.abs(s[1]) < 1e-9);
    List<double[]> wide = Collections.singletonList(new double[] { -27, -5, 20, 5 });
    double was = CentredPair.overEdge(wide, 0, 0, r), now = CentredPair.overEdge(wide, CentredPair.shift(wide, wide, r)[0], 0, r);
    check("never further over the edge than before", now <= was + 1e-6);
    check("a box inside the hex is not over the edge", CentredPair.overEdge(seen, 0, 0, r) == 0);
    check("a box past the flat side is over by the amount", Math.abs(CentredPair.overEdge(Collections.singletonList(new double[] { 0, -1, r * Math.cos(Math.PI / 6) + 2, 1 }), 0, 0, r) - 2) < 1e-9);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
