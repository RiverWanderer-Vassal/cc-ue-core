package ccue.engine;

import java.util.*;

/** Play-flow rules shared by every module. */
public final class PlayFlowTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(!PlayFlow.undoAllowed(true) && PlayFlow.undoAllowed(false), "touch move");
    check(PlayFlow.correction(true, true) == PlayFlow.Correction.OPPONENT_APPROVES, "competitive online asks");
    check(PlayFlow.correction(true, false) == PlayFlow.Correction.AT_ONCE && PlayFlow.correction(false, true) == PlayFlow.Correction.AT_ONCE, "never solo, hot-seat or friendly");
    check(PlayFlow.askEndTurn(false, false, false), "ask");
    check(!PlayFlow.askEndTurn(true, false, false) && !PlayFlow.askEndTurn(false, true, false) && !PlayFlow.askEndTurn(false, false, true), "no ask");
    check(PlayFlow.enemyClick(0, false) == PlayFlow.GO && PlayFlow.enemyClick(2, false) == PlayFlow.OUTLINE && PlayFlow.enemyClick(2, true) == PlayFlow.GO, "click through");
    Random r = new Random(3); Map<String, Integer> n = new HashMap<>();
    for (int i = 0; i < 2000; i++) n.merge(PlayFlow.randomSide(List.of("A", "B"), "OBS", r), 1, Integer::sum);
    check(n.get("A") > 800 && n.get("B") > 800 && !n.containsKey("OBS"), "both sides drawn " + n);
    check("B".equals(PlayFlow.randomSide(List.of("B"), "OBS", r)) && "OBS".equals(PlayFlow.randomSide(List.of(), "OBS", r)), "free sides only");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
