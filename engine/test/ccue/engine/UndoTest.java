package ccue.engine;

import java.util.*;

/**
 * Undo and Redo (docs/standards.md, "Undo and Redo") and the lesson dice. Run: java -cp <out> ccue.engine.UndoTest (prints ALL OK).
 */
public class UndoTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  public static void main(String[] a) {
    // a record: 0 start; 1 A plays a card (draw: revealed); 2 A orders; 3 A moves; 4 B answers (B's decision); 5 A moves; 6 A moves
    String[] side = { null, "A", "A", "A", "B", "A", "A" };
    boolean[] rev = { false, true, false, false, false, false, false };
    int n = side.length;
    check(Undo.limit(n, i -> rev[i], i -> side[i], "A") == 5, "A undoes back to just after B's answer: " + Undo.limit(n, i -> rev[i], i -> side[i], "A"));
    check(Undo.limit(4, i -> rev[i], i -> side[i], "A") == 2, "back to just after the reveal: " + Undo.limit(4, i -> rev[i], i -> side[i], "A"));
    check(Undo.limit(2, i -> rev[i], i -> side[i], "A") == 2 && !Undo.canUndo(2, i -> rev[i], i -> side[i], "A"), "a step that revealed cannot be undone");
    check(Undo.limit(5, i -> rev[i], i -> side[i], "B") == 4 && Undo.canUndo(5, i -> rev[i], i -> side[i], "B"), "B may undo his own answer");
    check(Undo.limit(n, i -> rev[i], i -> side[i], "B") == n && !Undo.canUndo(n, i -> rev[i], i -> side[i], "B"), "B never undoes A's steps");
    check(Undo.limit(n, i -> rev[i], i -> side[i], null) == 1, "solo: back to just after the start");
    check(Undo.limit(1, i -> false, i -> null, "A") == 1 && Undo.limit(0, i -> false, i -> null, "A") == 0, "nothing to undo");
    // once B undoes his answer, A may undo on (worked out from the record as it now stands)
    check(Undo.limit(4, i -> rev[i], i -> side[i], "A") == 2, "after the opponent's undo, further back");

    Undo.Redo r = new Undo.Redo();
    check(!r.canRedo(6), "nothing to redo at first");
    r.undone("s6", 7); r.undone("s5", 6);   // two undos: the record is now 5 long
    check(r.canRedo(5) && !r.canRedo(6), "redo only from where the undo left the record");
    check("s5".equals(r.redo(5)) && r.canRedo(6) && "s6".equals(r.redo(6)) && !r.canRedo(7), "redo puts the steps back in order");
    r.undone("s6", 7); r.clear();
    check(!r.canRedo(6) && r.size() == 0, "a new action clears redo");
    r.undone("s6", 7); r.undone("s3", 4);   // the record moved some other way between the two undos
    check(r.size() == 1 && r.canRedo(3), "redo forgets steps from another line of play");

    LessonDice d = new LessonDice(7), e = new LessonDice(7);
    int x1 = d.nextInt(6), x2 = d.nextInt(6); check(x1 == e.nextInt(6) && x2 == e.nextInt(6), "lesson dice follow the lesson's seed");
    d.switchTo(99); Random f = new Random(99);
    check(d.nextInt(1000) == f.nextInt(1000) && d.nextInt(1000) == f.nextInt(1000), "then the try's own seed");

    // a Manual correction stays (CCA Issus Game 010): refused even in hot-seat; the step after it may be undone
    java.util.function.IntPredicate none = i -> false, corr = i -> i == 2;
    java.util.function.IntFunction<String> mine = i -> "A";
    check("ui.undo.correction".equals(Undo.refusal(false, false, false, false, 3, none, mine, null, corr)), "a correction is not undone (hot-seat)");
    check("ui.undo.correction".equals(Undo.refusal(false, false, false, false, 3, none, mine, "A", corr)), "a correction is not undone (a player)");
    check(Undo.refusal(false, false, false, false, 4, none, mine, "A", corr) == null, "the step after a correction is");
    check(Undo.refusal(false, false, false, false, 3, none, mine, "A", null) == null, "no corrections: as before");

    if (bad == 0) System.out.println("ALL OK"); else { System.out.println(bad + " FAILED"); System.exit(1); }
  }
}
