package ccue.ui;

/** Dice already seen are not shown again. */
public final class DiceSeenTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(DiceSeen.sameTable("A1", "A1", 5, 5), "resync, same rolls: same table");
    check(!DiceSeen.sameTable("A1", "A1", 5, 6) && !DiceSeen.sameTable("A1", "B1", 5, 5), "not the same table");
    check(DiceSeen.decide(true, 5, 5, false) == DiceSeen.NONE, "nothing new");
    check(DiceSeen.decide(true, 5, 7, false) == DiceSeen.NEW, "new rolls");
    check(DiceSeen.decide(false, 5, 7, false) == DiceSeen.RESET, "another game");
    check(DiceSeen.decide(true, 5, 3, false) == DiceSeen.RESET, "an undo past dice");
    check(DiceSeen.decide(true, 5, 12, false) == DiceSeen.RESET, "many at once");
    check(DiceSeen.decide(true, 5, 6, true) == DiceSeen.RESET && DiceSeen.decide(true, 5, 5, true) == DiceSeen.NONE, "jump");
    check(DiceSeen.decide(true, -1, 2, false) == DiceSeen.RESET, "first look");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
