// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.util.*;

/** OrderedClick: a click on an ordered piece picks it up, never takes its order back; never past dice or a card. */
public final class OrderedClickTest {
  static int fails, checks;
  static void check(String what, boolean ok) { checks++; if (!ok) { fails++; System.out.println("FAIL " + what); } }
  /** A pretend game: "DONE" ends the ordering; "ROLL" rolls dice; "BAD" is refused; movable says who may move after. */
  static final class G implements DoubleClick.Trial<String> {
    boolean revealed, done; final Set<Integer> movable;
    G(Integer... m) { movable = new HashSet<>(Arrays.asList(m)); }
    public void apply(String a) { if (a.equals("BAD")) throw new IllegalStateException("refused"); revealed = a.equals("ROLL"); if (a.equals("DONE")) done = true; }
    public boolean lastRevealed() { return revealed; }
  }
  public static void main(String[] a) {
    List<String> done = Collections.singletonList("DONE");
    // orders left or not, the piece is picked up when it can move next
    check("an ordered piece that can move is picked up", OrderedClick.judge(done, () -> new G(7), t -> t.done && t.movable.contains(7)) == OrderedClick.Verdict.PICK_UP);
    // it cannot move next (a card that only battles, say): the orders stay as they are
    check("a piece that cannot move next: orders left as they are", OrderedClick.judge(done, () -> new G(), t -> t.movable.contains(7)) == OrderedClick.Verdict.STAY);
    // ending the ordering rolls dice or draws a card: Back could not give the orders back, so no pick-up
    check("never past dice or a card", OrderedClick.judge(Arrays.asList("DONE", "ROLL"), () -> new G(7), t -> true) == OrderedClick.Verdict.STAY);
    // refused, no copy, nothing to apply
    check("refused: stays", OrderedClick.judge(Collections.singletonList("BAD"), () -> new G(7), t -> true) == OrderedClick.Verdict.STAY);
    check("no copy: stays", OrderedClick.judge(done, () -> null, t -> true) == OrderedClick.Verdict.STAY);
    check("a copy that fails: stays", OrderedClick.judge(done, () -> { throw new RuntimeException("x"); }, t -> true) == OrderedClick.Verdict.STAY);
    check("no actions: stays", OrderedClick.judge(Collections.<String>emptyList(), () -> new G(7), t -> true) == OrderedClick.Verdict.STAY);
    // the real game is never touched: only the copy
    G real = new G(7); OrderedClick.judge(done, () -> new G(7), t -> true);
    check("the game itself is untouched", !real.done);
    check("unused orders", OrderedClick.unused(3, 1) == 2 && OrderedClick.unused(2, 2) == 0 && OrderedClick.unused(1, 4) == 0);
    System.out.println(checks + " checks, " + fails + " failed");
    System.out.println(fails == 0 ? "ALL OK" : "FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
