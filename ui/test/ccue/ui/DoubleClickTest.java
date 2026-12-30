package ccue.ui;

import java.util.Arrays;
import java.util.Collections;

public final class DoubleClickTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static final class T implements DoubleClick.Trial<String> {
    final String reveals; boolean last; boolean acts; String refuse;
    T(String reveals, boolean acts) { this.reveals = reveals; this.acts = acts; }
    public void apply(String a) { if (a.equals(refuse)) throw new IllegalStateException(); last = a.equals(reveals); }
    public boolean lastRevealed() { return last; }
  }
  public static void main(String[] x) {
    java.util.List<String> moveDone = Collections.singletonList("MOVES_DONE"), orderDone = Arrays.asList("ORDER", "ORDERS_DONE");
    check(DoubleClick.judge("NONE", moveDone, false, () -> new T(null, true), t -> t.acts) == DoubleClick.Verdict.PASS, "off");
    check(DoubleClick.judge("UNDOABLE", moveDone, false, () -> new T(null, true), t -> t.acts) == DoubleClick.Verdict.GO, "moving: acts in combat");
    check(DoubleClick.judge("UNDOABLE", moveDone, false, () -> new T(null, false), t -> t.acts) == DoubleClick.Verdict.NOTHING, "moving: cannot battle");
    check(DoubleClick.judge("UNDOABLE", moveDone, false, () -> new T("MOVES_DONE", true), t -> t.acts) == DoubleClick.Verdict.NOTHING, "would draw: not undoable");
    check(DoubleClick.judge("ALWAYS", moveDone, false, () -> new T("MOVES_DONE", true), t -> t.acts) == DoubleClick.Verdict.ASK, "would draw: ask");
    check(DoubleClick.judge("UNDOABLE", orderDone, true, () -> new T("ORDERS_DONE", false), t -> t.acts) == DoubleClick.Verdict.GO, "ordering always ends");
    T r = new T(null, true); r.refuse = "ORDER";
    check(DoubleClick.judge("UNDOABLE", orderDone, true, () -> r, t -> t.acts) == DoubleClick.Verdict.PASS, "refused: a click");
    check(DoubleClick.judge("UNDOABLE", Collections.<String>emptyList(), false, () -> new T(null, true), t -> t.acts) == DoubleClick.Verdict.PASS, "no skip");
    check(DoubleClick.isDouble(2, 300) && !DoubleClick.isDouble(2, 600) && !DoubleClick.isDouble(1, 100), "0.4 s");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
