package ccue.results;

/** LuckShare: the spread of hit totals, "luck better than", one attack's chance, "one chance in N". Prints ALL OK. */
public final class LuckShareTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    double[] one = { 1.0 / 3 };
    check(Math.abs(LuckShare.spread(one)[1] - 1.0 / 3) < 1e-9, "one die: chance of a hit");
    check(LuckShare.betterThan(one, 1) == 83 && LuckShare.betterThan(one, 0) == 33, "one die: hit 83%, miss 33%: " + LuckShare.betterThan(one, 1) + " " + LuckShare.betterThan(one, 0));
    double[] four = { 0.5, 0.5, 0.5, 0.5 };   // 1 4 6 4 1 over 16
    check(LuckShare.betterThan(four, 2) == 50, "average luck reads 50");
    check(LuckShare.betterThan(four, 4) == 97, "all hits: (15 + 0.5) / 16");
    check(Math.abs(LuckShare.atLeast(four, 3) - 5.0 / 16) < 1e-9, "at least 3 of 4");
    check(LuckShare.atLeast(four, 0) == 1, "nothing needed");
    check(LuckShare.betterThan(new double[0], 0) == -1, "no dice");
    int[] o = LuckShare.oneIn(1.0 / 3); check(o[0] == 3 && o[1] == 1, "one chance in 3, exact");
    o = LuckShare.oneIn(5.0 / 16); check(o[0] == 3 && o[1] == 0, "about one chance in 3");
    o = LuckShare.oneIn(1.0 / 6); check(o[0] == 6 && o[1] == 1, "one chance in 6");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
