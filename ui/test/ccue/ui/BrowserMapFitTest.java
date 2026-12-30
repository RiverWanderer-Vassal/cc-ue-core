package ccue.ui;

/** BrowserMapFit: the divider gives the map what its picture needs, keeping the armies and three lines. Headless. */
public class BrowserMapFitTest {
  static int fails;
  static void check(boolean ok, String what) { if (ok) System.out.println("ok   " + what); else { fails++; System.out.println("FAIL " + what); } }
  /** Napoleonics' fitMapSplit as it stood at 0.1.523, for the equivalence check. */
  static int ccn(int avail, int mapW, int imW, int imH, int cardsH, int lineH, int factLines) {
    int lowerMin = cardsH + 8 + 3 * lineH + 6, lowerAll = lowerMin + Math.max(0, factLines - 3) * lineH;
    int want = avail;
    if (imW > 0) want = (int) Math.ceil((mapW - MapButtons.W - 12) * (double) imH / imW) + 6;
    int at = Math.max(160, Math.min(want, avail - lowerMin));
    int atAll = Math.min(want, avail - lowerAll); if (atAll < at && atAll >= at * 9 / 10) at = Math.max(160, atAll);
    return at;
  }
  public static void main(String[] a) {
    java.util.Random r = new java.util.Random(7); int diff = 0;
    for (int i = 0; i < 200000; i++) {
      int avail = 200 + r.nextInt(1200), mapW = 300 + r.nextInt(1400), imW = r.nextInt(5) == 0 ? 0 : 400 + r.nextInt(2000), imH = imW == 0 ? 0 : 200 + r.nextInt(1600);
      int cards = 60 + r.nextInt(120), line = 14 + r.nextInt(10), facts = 1 + r.nextInt(8);
      if (BrowserMapFit.divider(avail, mapW, imW, imH, cards, line, facts) != ccn(avail, mapW, imW, imH, cards, line, facts)) diff++;
    }
    check(diff == 0, "the same divider as Napoleonics' fitMapSplit on 200,000 random columns (" + diff + " differ)");
    // a 13" laptop column: 1080 wide, 900 high, a 13x9 map picture 1690x1100
    int at = BrowserMapFit.divider(900, 1080, 1690, 1100, 140, 20, 3);
    check(at == (int) Math.ceil((1080 - MapButtons.W - 12) * 1100.0 / 1690) + 6, "the map gets the height its width needs (" + at + ")");
    check(BrowserMapFit.divider(500, 1080, 1690, 1100, 140, 20, 5) == 500 - (140 + 8 + 60 + 6), "a short column keeps the armies and three lines");
    check(BrowserMapFit.divider(100, 1080, 1690, 1100, 140, 20, 5) == BrowserMapFit.MIN_MAP, "never under the least map height");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
