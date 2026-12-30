package ccue.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;

public final class BackResetTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  /** A record of steps: key per step, revealed set. */
  static final class G implements BackReset.Host {
    List<String> keys = new ArrayList<>(); List<Boolean> rev = new ArrayList<>(); String now; int undoFloor = 1;
    G step(String k, boolean r) { keys.add(k); rev.add(r); now = k; return this; }
    public int size() { return keys.size(); }
    public Object stepKey(int i) { return keys.get(i); }
    public Object nowKey() { return now; }
    public boolean revealed(int i) { return rev.get(i); }
    public int undoFloor() { return undoFloor; }
    public boolean canUndo() { return size() > 1; }
    public void undo() { keys.remove(keys.size() - 1); rev.remove(rev.size() - 1); }
  }
  public static void main(String[] a) {
    G g = new G().step("start", false).step("1:ORDER", false).step("1:ORDER", false).step("1:MOVE", false).step("1:MOVE", false);
    check(BackReset.resetTarget(g) == 3, "reset: to this phase's start " + BackReset.resetTarget(g));
    g.now = "1:COMBAT";   // just entered combat: Reset takes movement back
    check(BackReset.resetTarget(g) == 3 && BackReset.previous(g.size(), g::stepKey, g.now), "reset: previous phase");
    g.step("1:COMBAT", true).step("1:COMBAT", false);   // a roll, then a step
    check(BackReset.floor(g) == 6, "floor after the roll");
    check(BackReset.resetTarget(g) == 6, "reset: not past the roll");
    check(BackReset.canBack(g), "back: the step after the roll");
    BackReset.back(g); check(g.size() == 6 && !BackReset.canBack(g) && !BackReset.canReset(g), "after back: nothing more");
    g.undoFloor = 7; g.step("1:COMBAT", false); check(!BackReset.canBack(g), "undo floor holds");
    G h = new G().step("start", false).step("2:MOVE", false).step("2:MOVE", false).step("2:MOVE", false);
    BackReset.reset(h); check(h.size() == 1, "reset to the start of movement " + h.size());
    // the buttons, through a stand-in button maker
    G k = new G().step("start", false).step("1:ORDER", false); List<String> made = new ArrayList<>();
    JButton[] bs = BackReset.add(k, null, (l, r) -> { made.add(l); return PromptKit.button(l, PromptKit.Role.DECLINE, null, r); }, null);
    check(made.size() == 2 && made.get(0).equals("Reset") && made.get(1).equals("\u25c0 Back"), "Reset then Back " + made);
    check(bs[0].getToolTipText().contains("previous") || bs[0].getToolTipText().contains("phase"), "reset tip " + bs[0].getToolTipText());
    G e = new G().step("start", false); JButton[] none = BackReset.add(e, null, (l, r) -> PromptKit.button(l, PromptKit.Role.DECLINE, null, r), null);
    check(none[1].getToolTipText().contains("Nothing to take back"), "nothing yet " + none[1].getToolTipText());
    check(BackReset.t(null, "ui.panel.resetPhasePartTip").contains("phase's"), "apostrophe kept");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
