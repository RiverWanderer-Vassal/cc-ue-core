package ccue.engine;

/** Core FlagIgnore: the auto-ignore rule. */
public final class FlagIgnoreTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(FlagIgnore.auto(2, 2, true, false, false) == 2, "all free, blocked: ignore all");
    check(FlagIgnore.auto(3, 1, true, false, false) == 1, "short of room: the free one first");
    check(FlagIgnore.auto(2, 1, false, false, false) == FlagIgnore.ASK, "room to retreat: ask");
    check(FlagIgnore.auto(2, 0, true, false, false) == 0, "none free: nothing, no question");
    check(FlagIgnore.auto(2, 2, true, true, false) == FlagIgnore.ASK, "a card could change it: ask");
    check(FlagIgnore.auto(2, 2, true, false, true) == FlagIgnore.ASK, "classic log answers");
    check(FlagIgnore.auto(1, 3, true, false, false) == 1, "never more than the flags");
    check(FlagIgnore.fewest(new int[] { 2, 1, 0, 0 }, false, false) == 2, "fewest flags that lose least");
    check(FlagIgnore.fewest(new int[] { 0, 0 }, false, false) == FlagIgnore.ASK, "nothing saved: ask");
    check(FlagIgnore.fewest(new int[] { 1 }, false, false) == 0, "nothing to ignore");
    check(FlagIgnore.fewest(new int[] { 2, 0 }, true, false) == FlagIgnore.ASK, "a card could change it");
    check(FlagIgnore.askForMore(1, 2) && !FlagIgnore.askForMore(2, 2) && !FlagIgnore.askForMore(0, 0), "more to ignore: asked, with the automatic ones as the least");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
