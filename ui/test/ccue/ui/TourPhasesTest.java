package ccue.ui;

/** TourPhases: two phases with animation, settled at once without; reveal and pulse follow the clock. Prints ALL OK. */
public final class TourPhasesTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    boolean[] anim = { false }; int[] repaints = { 0 };
    TourPhases p = new TourPhases(() -> repaints[0]++, () -> anim[0], () -> 0L);
    p.clock = 1000L;
    p.show("river", true);
    check(p.phase() == 2 && p.reveal() == 1f && p.pulse() == 0, "animation off: settled at once");
    anim[0] = true;
    p.show("river", true);
    check(p.phase() == 2, "same step: unchanged");
    p.show("river2", true);
    check(p.phase() == 1 && p.ms() == -1 && p.reveal() == 0f, "animation on: first phase");
    p.show("river2", true);
    check(p.phase() == 1, "a refresh keeps the phase");
    p.clock = 2000L; p.toPhase2();
    check(p.phase() == 2 && p.ms() == 0 && p.reveal() == 0f && repaints[0] > 0, "second phase begins");
    p.clock = 2000L + TourPhases.REVEAL_MS / 2;
    check(Math.abs(p.reveal() - 0.5f) < 0.01, "half revealed: " + p.reveal());
    p.clock = 2000L + TourPhases.FLASH_MS / 6;
    check(p.pulse() > 0.99, "pulse peak: " + p.pulse());
    p.clock = 2000L + TourPhases.FLASH_MS + 1;
    check(p.pulse() == 0 && p.reveal() == 1f, "settled");
    p.show("plain", false);
    check(p.phase() == 2 && p.reveal() == 1f, "a one-phase step settles");
    p.stop();
    check(p.phase() == 2, "stopped");
    TourPhases q = new TourPhases(() -> { }, null, null);
    check(q.now() > 0, "default clock");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
