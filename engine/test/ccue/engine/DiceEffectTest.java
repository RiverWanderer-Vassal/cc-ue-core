package ccue.engine;

import java.util.*;

/** Core DiceEffect: settle arithmetic and the log window search. */
public final class DiceEffectTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  enum F { HIT, FLAG, MISS }
  public static void main(String[] a) {
    // overkill: 3 hits on a 2-block unit that lost 2 and was wiped: 2 hits, no flags
    check(Arrays.equals(DiceEffect.settle(3, 1, 2, true, 0, true, true, 0), new int[] { 2, 0 }), "overkill and flags on a wiped unit");
    // flags ignored
    check(Arrays.equals(DiceEffect.settle(1, 2, 1, false, 1, true, false, 3), new int[] { 1, 1 }), "an ignored flag is uncircled");
    // not yet taken: hits up to the blocks
    check(Arrays.equals(DiceEffect.settle(4, 0, -1, false, 0, true, false, 2), new int[] { 2, 0 }), "hits count up to the blocks while unresolved");
    // target gone without a loss line: nothing
    check(Arrays.equals(DiceEffect.settle(2, 1, -1, false, 0, false, true, 0), new int[] { 0, 0 }), "target gone");
    check(Arrays.equals(DiceEffect.settle(2, 1, -1, false, 0, false, false, 4), new int[] { 2, 1 }), "no log line: all of them");
    // window: two rolls, each with its line; roll 0's window ends at roll 1's line
    List<F> r0 = Arrays.asList(F.HIT, F.FLAG), r1 = Arrays.asList(F.MISS);
    List<Msg> log = new ArrayList<>();
    log.add(new Msg("x"));
    log.add(new Msg("roll", new Msg.P(5), Msg.dice(r0)));
    log.add(new Msg("loses", new Msg.P(9), 1));
    log.add(new Msg("roll", new Msg.P(9), Msg.dice(r1)));
    log.add(new Msg("y"));
    List<List<F>> rolls = Arrays.asList(r0, r1); int[] who = { 5, 9 };
    int[] w = DiceEffect.window(log, 2, 0, j -> m -> DiceEffect.rollLine(m, rolls.get(j), who[j]), 80);
    check(w != null && w[0] == 1 && w[1] == 3, "window of roll 0: " + Arrays.toString(w));
    w = DiceEffect.window(log, 2, 1, j -> m -> DiceEffect.rollLine(m, rolls.get(j), who[j]), 80);
    check(w != null && w[0] == 3 && w[1] == 5, "window of the last roll runs to the log's end");
    check(DiceEffect.window(log, 2, 0, j -> m -> DiceEffect.rollLine(m, rolls.get(j), 77), 80) == null, "another piece's dice are not its line");
    check(DiceEffect.window(log, 2, 0, j -> m -> DiceEffect.rollLine(m, rolls.get(j), -1), 80) != null, "no piece named: dice alone");
    check(DiceEffect.pid(new Msg.P(4)) == 4 && DiceEffect.pid("x") == -1, "pid");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
