// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

/** DiceFlight: in the air until the landing time whether or not the dice are painted; landed() ends it; the repaint timer
 *  stops once the dice are down. Prints ALL OK. */
public class DiceFlightTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    long[] now = { 1000 };
    DiceFlight f = new DiceFlight(); f.clock = () -> now[0];
    check(!f.inAir(), "no throw: not in the air");
    f.thrown(1500);
    check(f.inAir(), "thrown: in the air");
    now[0] += 1000;   // light graphics come on in mid-throw: nothing paints the dice any more
    check(f.inAir(), "still in the air before the landing time");
    now[0] += 600;
    check(!f.inAir(), "down at the landing time, though nothing painted them");
    f.thrown(1500); f.landed();
    check(!f.inAir(), "landed(): down at once (dice clicked away)");
    javax.swing.Timer t = new javax.swing.Timer(33, e -> {});
    f.thrown(500); t.start();
    check(!f.stopWhenDown(t) && t.isRunning(), "the repaint timer runs while the dice fly");
    now[0] += 600;
    check(f.stopWhenDown(t) && !t.isRunning(), "the repaint timer stops once they are down");
    check(!f.stopWhenDown(null), "no timer: nothing to stop");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
