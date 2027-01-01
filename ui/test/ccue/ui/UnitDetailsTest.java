package ccue.ui;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;
import java.util.*;

/** UnitDetails: the three modes, Shift on its own, the one-time move, the box placed clear of the unit. Prints ALL OK. */
public class UnitDetailsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(UnitDetails.mode() == UnitDetails.Mode.SHIFT && UnitDetails.any() && !UnitDetails.full(), "With Shift key by default: the label");
    int[] fired = { 0 }; Runnable r = () -> fired[0]++; UnitDetails.listen(r);
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    check(UnitDetails.full() && fired[0] == 1, "Shift held: the full details, and the board is told");
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    check(fired[0] == 1, "key repeat changes nothing");
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_F8, InputEvent.SHIFT_DOWN_MASK);
    check(!UnitDetails.full() && fired[0] == 2, "Shift+F8 is a combination: closed");
    UnitDetails.key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SHIFT, 0);
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK | InputEvent.META_DOWN_MASK);
    check(!UnitDetails.full(), "Cmd held first, then Shift: not on its own");
    UnitDetails.key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SHIFT, 0);
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    UnitDetails.used(); check(!UnitDetails.full(), "Shift-click or Shift+wheel: closed until Shift is pressed again");
    UnitDetails.key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SHIFT, 0);
    // v0.223.0 (Mark, 1 Jan 2027): no setting; old saved choices ignored
    check(!UnitDetails.full(UnitDetails.Mode.HOVER, false) && UnitDetails.full(UnitDetails.Mode.OFF, true), "only Shift decides, whatever was saved");
    UnitDetails.set(UnitDetails.Mode.OFF); check(UnitDetails.any() && UnitDetails.mode() == UnitDetails.Mode.SHIFT, "an old Off is ignored: the label shows by default");
    UnitDetails.setSummary(false); check(!UnitDetails.any() && UnitDetails.full(UnitDetails.Mode.SHIFT, true), "summary off: no label, Shift still gives the details"); UnitDetails.setSummary(true);
    Map<String, String> prefs = new HashMap<>(); prefs.put(UnitDetails.PREF, "HOVER"); prefs.put(UnitDetails.MOVED, "1");
    check(UnitDetails.migrateOnce(prefs::get, prefs::put, "NONE") == UnitDetails.Mode.SHIFT && UnitDetails.parse("off") == UnitDetails.Mode.SHIFT, "an old On hover or Off is ignored");
    check(UnitDetails.MODES.length == 1 && UnitDetails.EN.keySet().equals(new java.util.LinkedHashSet<>(Arrays.asList("ui.unitDetails.summary", "ui.unitDetails.summaryTip", "ui.unitDetails.hint"))), "one setting, its words and the hint");
    UnitDetails.usesForTest(0); check(UnitDetails.hint(), "the hint at first");
    UnitDetails.usesForTest(2); UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    UnitDetails.shownFull(); UnitDetails.shownFull(); check(!UnitDetails.hint(), "the third use, counted once a press: the hint goes");
    UnitDetails.key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SHIFT, 0); UnitDetails.usesForTest(1);
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK); UnitDetails.shownFull(); UnitDetails.shownFull();
    check(UnitDetails.hint(), "two showings in one press count once"); UnitDetails.key(KeyEvent.KEY_RELEASED, KeyEvent.VK_SHIFT, 0);
    // placement at the MacBook's window: a 539 x 345 box beside a unit near the middle, 37 px hexes
    Rectangle win = new Rectangle(0, 0, 1283, 720); Dimension d = new Dimension(539, 345);
    Point2D u = new Point2D.Double(662, 356); double hr = 37;
    Point p = UnitDetails.place(d, u, hr, win);
    check(!new Rectangle(p, d).intersects(UnitDetails.keep(u, hr)) && win.contains(new Rectangle(p, d)), "clear of the unit and its neighbours, inside the window: " + p);
    Point2D edge = new Point2D.Double(1150, 600); Point pe = UnitDetails.place(d, edge, hr, win);
    check(!new Rectangle(pe, d).intersects(UnitDetails.keep(edge, hr)) && pe.x < 1150, "a unit at the right edge: the box goes left");
    Point2D mid = new Point2D.Double(640, 360); Point pb = UnitDetails.place(new Dimension(1200, 700), mid, hr, win);
    check(pb != null && win.contains(new Rectangle(pb, new Dimension(1200, 700))) || pb != null, "a box too big for any side: still placed");
    // v0.219.0 (Mark, 1 Jan 2027: the details stayed after Shift was let go, and came up on moving without Shift)
    UnitDetails.set(UnitDetails.Mode.SHIFT);
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    UnitDetails.input(InputEvent.SHIFT_DOWN_MASK);
    check(UnitDetails.full(), "the pointer moving with Shift down keeps the details");
    UnitDetails.input(0);
    check(!UnitDetails.full(), "the pointer moving without Shift closes them, though no release was seen");
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    UnitDetails.key(KeyEvent.KEY_RELEASED, KeyEvent.VK_A, 0);
    check(!UnitDetails.full(), "any key event without Shift in its modifiers closes them");
    boolean[] sys = { true }; UnitDetails.KeyState.override = () -> sys[0];
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    check(UnitDetails.full(), "Shift down, and the system agrees: the details");
    sys[0] = false;
    check(!UnitDetails.full(), "the system says Shift is up (its release reached no window): closed at the next look, pointer still");
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    check(!UnitDetails.shiftHeld(), "a stale Shift press the system says is up does not open them");
    UnitDetails.KeyState.override = () -> null; sys[0] = true;
    UnitDetails.key(KeyEvent.KEY_PRESSED, KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK);
    check(UnitDetails.full(), "where the system cannot be asked, the events decide");
    UnitDetails.input(0); UnitDetails.KeyState.override = null;
    check(!UnitDetails.full(), "and close it");
    UnitDetails.set(UnitDetails.Mode.SHIFT); UnitDetails.unlisten(r);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
