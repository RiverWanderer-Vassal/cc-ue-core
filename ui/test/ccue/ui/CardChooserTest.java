// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.util.*;

/** CardChooser: the row fits the screen; under the least height the cards go onto more rows. */
public final class CardChooserTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static List<int[]> cards(int n) { List<int[]> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(new int[] { 750, 1050 }); return l; }
  static double rowW(int h, int n) { return n * (750.0 * h / 1050 + 4 + CardChooser.GAP) + CardChooser.GAP; }
  public static void main(String[] a) {
    int h6 = CardChooser.fitHeight(400, cards(6), 1920);
    check(h6 < 400 && rowW(h6, 6) <= 1920 * 0.95, "six cards on 1920: one row on the screen (h " + h6 + ", row " + rowW(h6, 6) + ")");
    check(CardChooser.perRow(h6, cards(6), 1920) == 6, "six across");
    check(CardChooser.fitHeight(400, cards(2), 1920) == 400, "two cards keep their height");
    int h12 = CardChooser.fitHeight(400, cards(12), 1440);
    check(h12 == CardChooser.MIN_H, "twelve cards on 1440: the least height " + h12);
    int per = CardChooser.perRow(h12, cards(12), 1440);
    check(per < 12 && per >= 2 && rowW(h12, per) <= 1440 * 0.95, "twelve cards: " + per + " a row, each row on the screen");
    check(CardChooser.fitHeight(260, cards(0), 1440) == 260, "no cards: unchanged");
    check(CardChooser.fitHeight(180, cards(10), 1440) == 180, "a height already under the least stays");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); System.exit(fails == 0 ? 0 : 1);
  }
}
