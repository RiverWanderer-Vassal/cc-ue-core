package ccue.ui;

/** CardSizes and TrueSize: Napoleonics' card and piece sizes, in core. Headless. */
public class CardSizesTest {
  static int fails;
  static void check(boolean ok, String what) { if (ok) System.out.println("ok   " + what); else { fails++; System.out.println("FAIL " + what); } }
  /** Napoleonics 0.1.523: GamePanel.startHandWidth and HandBar.cw (role 0) with columnMaxCH. */
  static int ccnStart(int h) { return Math.max(84, Math.min(300 + 22, Math.round(h * 0.09f))); }
  static int ccnCw(int w, int h, boolean tac) {
    int maxCh = h <= 0 ? 300 * 87 / 62 : (int) ((h - (tac ? 110 : 60)) / (tac ? 3.4 : 2.3));
    return Math.max(62, Math.min(Math.min(300, w - 22), maxCh * 62 / 87));
  }
  public static void main(String[] a) {
    java.util.Random r = new java.util.Random(11); int d1 = 0, d2 = 0;
    for (int i = 0; i < 200000; i++) {
      int h = r.nextInt(3000), w = r.nextInt(500); boolean tac = r.nextBoolean();
      if (CardSizes.startHandWidth(h) != ccnStart(h)) d1++;
      if (CardSizes.columnCardW(w, h, 62, 87, tac ? 3.4 : 2.3, tac ? 110 : 60) != ccnCw(w, h, tac)) d2++;
    }
    check(d1 == 0, "the hand column starts as Napoleonics' (" + d1 + " of 200,000 differ)");
    check(d2 == 0, "hand cards fill the column as Napoleonics' (" + d2 + " of 200,000 differ)");
    check(CardSizes.startHandWidth(875) == 84 && CardSizes.startHandWidth(2100) == 189 && CardSizes.startHandWidth(9000) == 322, "13\" laptop 84, 4K 189, never past the zoomed card");
    check(CardSizes.inPlayH(62, 87) == 157, "In Play 112 x 157 for Napoleonics' cards");
    check(CardSizes.inPlayH(62, 91) == 164, "In Play 112 x 164 for Ancients' cards");
    check(Math.abs(CardSizes.landedH(75, 1200, 1) - 567) < 1e-6 && CardSizes.landedH(75, 400, 1) == 240, "a landed card 7.56 hex radii, at most 60% of the board");
    check(Math.abs(CardSizes.landedH(30, 2000, 0.5) - 568) < 1e-6, "never under 284 px on screen (board at half size: 568 units)");
    check(Math.abs(CardSizes.landedH(75, 2000, 2) - 567) < 1e-6, "zoomed in, it grows with the board");
    check(CardSizes.landedH(75, 1200) == CardSizes.landedH(75, 1200, 1), "the two-argument form is scale 1");
    double u = TrueSize.unitsPerMm(75, TrueSize.GMT_HEX_MM);
    check(Math.abs(u - 2 * 75 * Math.cos(Math.PI / 6) / 54) < 1e-12, "Napoleonics' UNITS_PER_MM (" + u + ")");
    check(Math.abs(TrueSize.scale(18, 90, u, 1) * 90 - 18 * u) < 1e-9 && TrueSize.scale(18, 0, u, 1.5) == 1.5, "a block drawn at its printed width");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
