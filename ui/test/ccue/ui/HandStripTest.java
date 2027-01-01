// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.awt.*;
import java.util.*;
import java.util.List;

/** Every card and the detach button stay on the strip, in every layout and size (Mark, 1 Jan 2027). ALL OK. */
public final class HandStripTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; if (fails < 30) System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    // Napoleonics' numbers, kept: a band 800 x 150, 5 Command cards and 2 Tactician cards
    HandStrip.Layout b = HandStrip.layout(new HandStrip.Spec(HandStrip.Kind.BAND, 800, 150).groups(5, 2));
    check(b.button.equals(new Rectangle(6, 7, 22, 22)), "band button at the top left: " + b.button);
    check(b.ch == 136 && b.cards.get(0).x == 30 && b.cards.get(0).y == 7, "band cards after the button: " + b.cards.get(0) + " ch " + b.ch);
    check(b.step == b.cw + 6, "room: side by side");
    check(b.cards.get(5).x == 30 + 4 * b.step + b.cw + 18, "the second group after the gap");
    check(b.separators.size() == 1, "one separator");
    HandStrip.Layout r = HandStrip.layout(new HandStrip.Spec(HandStrip.Kind.ROW, 1000, 140).groups(6));
    check(r.heading.equals(new Rectangle(8, 7, 74, 126)) && r.button.equals(new Rectangle(60, 11, 18, 18)) && r.cards.get(0).x == 92, "row: heading, button in its corner, cards after");
    check(r.cardAt(new Point(r.cards.get(2).x + 3, 40)) == 2, "click on a card");
    check(r.cardAt(new Point(5, 3)) == -1, "click off the cards");
    // overlap keeps the later card on top
    HandStrip.Layout o = HandStrip.layout(new HandStrip.Spec(HandStrip.Kind.BAND, 300, 150).groups(8));
    check(o.step < o.cw && o.cardAt(new Point(o.cards.get(3).x + o.step + 2, 50)) == 4, "overlapped: the card drawn last wins");
    // every kind, size and count: nothing off the strip
    int checks = 0;
    for (HandStrip.Kind k : HandStrip.Kind.values())
      for (int w : new int[] { 90, 140, 240, 400, 700, 1000, 1440, 2560 })
        for (int h : new int[] { 60, 100, 140, 190, 300, 600, 875 })
          for (int[] gr : new int[][] { {}, { 0 }, { 1 }, { 3 }, { 7 }, { 12 }, { 5, 2 }, { 0, 3 }, { 6, 2, 2, 1 }, { 20, 8 } })
            for (boolean bottom : new boolean[] { false, true }) {
              if (k == HandStrip.Kind.COLUMN && h < 200) continue;
              if (k == HandStrip.Kind.WINDOW && (w < HandStrip.WIN_MIN_W || h < HandStrip.WIN_MIN_H)) continue;   // the window is never smaller
              if (k != HandStrip.Kind.COLUMN && bottom) continue;
              HandStrip.Spec s = new HandStrip.Spec(k, w, h).groups(gr); s.fromBottom = bottom; s.colCW = Math.min(w - 16, 120);
              if (k == HandStrip.Kind.COLUMN && s.colCW < 20) continue;
              HandStrip.Layout L = HandStrip.layout(s);
              List<String> p = L.problems(); checks++;
              check(p.isEmpty(), k + " " + w + "x" + h + " " + Arrays.toString(gr) + (bottom ? " from bottom" : "") + ": " + p);
              int all = 0; for (int x : gr) all += x;
              if (k != HandStrip.Kind.COLUMN) check(L.cards.size() == all, k + " every card placed");
              if (k == HandStrip.Kind.BAND || k == HandStrip.Kind.ROW) check(L.button != null, k + " has its button");
              if (k == HandStrip.Kind.WINDOW) check(L.button == null, "no button in the window");
            }
    System.out.println(checks + " layouts checked");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
