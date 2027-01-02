// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.SwingUtilities;

/** OrderedClick: a click on an ordered piece takes its order back after the double-click time, or says why not; with
 *  every order given it goes on to movement; a second click cancels the take-back. */
public final class OrderedClickTest {
  static int fails, checks;
  static void check(String what, boolean ok) { checks++; if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    check("orders still to give, may take back: takes it back", OrderedClick.judge(false, true) == OrderedClick.Verdict.TAKE_BACK);
    check("orders still to give, the rules keep it: refuses (and the game says why)", OrderedClick.judge(false, false) == OrderedClick.Verdict.REFUSE);
    check("every order given: goes on to movement", OrderedClick.judge(true, true) == OrderedClick.Verdict.MOVE_ON);
    check("every order given, kept order: still goes on to movement", OrderedClick.judge(true, false) == OrderedClick.Verdict.MOVE_ON);
    check("the wait is the double-click time", OrderedClick.WAIT_MS == DoubleClick.MS);

    // the wait: runs once after WAIT_MS; a second click cancels it
    AtomicInteger ran = new AtomicInteger();
    OrderedClick.Pending p = new OrderedClick.Pending();
    SwingUtilities.invokeAndWait(() -> p.start(7, ran::incrementAndGet));
    check("waiting for piece 7", p.waiting() && p.piece() == 7);
    check("nothing taken back before the wait is over", ran.get() == 0);
    Thread.sleep(OrderedClick.WAIT_MS + 300); SwingUtilities.invokeAndWait(() -> { });
    check("taken back once after the wait", ran.get() == 1 && !p.waiting() && p.piece() == -1);
    SwingUtilities.invokeAndWait(() -> p.start(8, ran::incrementAndGet));
    boolean[] was = new boolean[1];
    SwingUtilities.invokeAndWait(() -> was[0] = p.cancel());   // the double-click's second click
    Thread.sleep(OrderedClick.WAIT_MS + 300); SwingUtilities.invokeAndWait(() -> { });
    check("a second click cancels the take-back", was[0] && ran.get() == 1 && !p.waiting());
    check("cancel with nothing waiting says so", !p.cancel());
    SwingUtilities.invokeAndWait(() -> { p.start(1, ran::incrementAndGet); p.start(2, () -> ran.addAndGet(10)); });
    Thread.sleep(OrderedClick.WAIT_MS + 300); SwingUtilities.invokeAndWait(() -> { });
    check("a new click replaces the old wait", ran.get() == 11);
    System.out.println(fails == 0 ? "ALL OK (" + checks + " checks)" : fails + " FAILED of " + checks);
    System.exit(fails == 0 ? 0 : 1);
  }
}
