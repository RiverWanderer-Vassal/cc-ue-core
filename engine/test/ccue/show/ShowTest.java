package ccue.show;

import java.util.*;

/**
 * ccue.show on a simulated board and clock: steps from every intake (a click, the computer player, the other player's
 * command, a game room, a log) arrive in bursts while the board is still showing; each must be applied only once the one
 * before has been shown, in order; a backlog is applied at once; a flush applies everything; whenShown runs in order once
 * its step is shown, and after the safety net; the beat recorder finds an effect shown before its cause and passes a run
 * where every cause comes first.
 *   java -cp <out> ccue.show.ShowTest   (prints ALL OK)
 */
public final class ShowTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL " + what); } }

  /** A board that takes a step in at its next frame and shows it for the step's own time. */
  static final class Board {
    long[] t; int seen; long until;
    final List<Integer> applied = new ArrayList<>();
    final Beats beats;
    Board(long[] t, Beats beats) { this.t = t; this.beats = beats; }
    boolean showing() { return seen < applied.size() || t[0] < until; }
    /** A frame: the board takes in the steps applied since the last, each shown in turn (dice, then hits). */
    void frame() {
      while (seen < applied.size()) {
        int s = applied.get(seen++);
        long from = Math.max(t[0], until), dice = 400 + (s % 3) * 300, hits = 200;
        String id = "s" + s;
        beats.start(id + ".throw", seen > 1 ? "s" + applied.get(seen - 2) + ".hits" : null, from);
        beats.end(id + ".throw", from + dice);
        beats.start(id + ".hits", id + ".throw", from + dice);
        beats.end(id + ".hits", from + dice + hits);
        until = from + dice + hits;
      }
    }
  }

  public static void main(String[] a) {
    queueInOrder();
    backlogAndFlush();
    disabledPassesThrough();
    shownSignal();
    beatsFindFaults();
    System.out.println(bad == 0 ? "ALL OK" : "FAILED " + bad);
    System.exit(bad == 0 ? 0 : 1);
  }

  /** Bursts from five intakes, at random moments: every step applied once the last is shown, all in order. */
  static void queueInOrder() {
    long[] t = { 1000 };
    Beats beats = new Beats(() -> t[0]); beats.on = true;
    Board b = new Board(t, beats);
    List<Long> appliedAt = new ArrayList<>(); List<Boolean> boardIdle = new ArrayList<>();
    StepQueue<Integer> q = new StepQueue<Integer>(b::showing, s -> { boardIdle.add(!b.showing()); b.applied.add(s); appliedAt.add(t[0]); }, 1000, 300, () -> t[0]).manual();
    String[] intakes = { "click", "computer", "other player", "room", "log" };
    Random r = new Random(7); int next = 1;
    for (int burst = 0; burst < 40; burst++) {
      int n = 1 + r.nextInt(4);
      for (int i = 0; i < n; i++) q.offer(next++);   // e.g. intakes[burst % 5] sends n steps at once
      for (int k = 0; k < 10 + r.nextInt(40); k++) { t[0] += 50; b.frame(); q.tick(); }
    }
    for (int k = 0; k < 2000 && q.waiting(); k++) { t[0] += 50; b.frame(); q.tick(); }
    b.frame(); t[0] += 5000;
    check(!q.waiting(), "queue emptied");
    List<Integer> want = new ArrayList<>(); for (int i = 1; i < next; i++) want.add(i);
    check(b.applied.equals(want), "steps applied in order " + b.applied);
    for (int i = 1; i < boardIdle.size(); i++) check(boardIdle.get(i), "step " + (i + 1) + " applied while the one before was still shown");
    for (int i = 1; i < appliedAt.size(); i++) check(appliedAt.get(i) - appliedAt.get(i - 1) >= 300, "the gap between steps " + i + " and " + (i + 1));
    List<String> f = beats.faults(0);
    check(f.isEmpty(), "beats in cause order through " + intakes.length + " intakes: " + (f.isEmpty() ? "" : f.get(0)));
  }

  /** More than the backlog waiting: applied at once; flush applies what waits; clear drops it. */
  static void backlogAndFlush() {
    long[] t = { 0 };
    List<Integer> got = new ArrayList<>();
    boolean[] showing = { true };
    StepQueue<Integer> q = new StepQueue<Integer>(() -> showing[0], got::add, 3, 0, () -> t[0]).manual();
    for (int i = 1; i <= 4; i++) q.offer(i);
    check(got.isEmpty() && q.size() == 4, "steps wait while the board shows");
    q.tick();
    check(got.equals(Arrays.asList(1, 2, 3, 4)) && !q.waiting(), "a backlog is applied at once " + got);
    q.offer(5); q.offer(6);
    q.flush();
    check(got.equals(Arrays.asList(1, 2, 3, 4, 5, 6)), "flush applies what waits, in order " + got);
    q.offer(7); q.clear(); showing[0] = false; q.tick();
    check(got.size() == 6 && !q.waiting(), "clear drops what waits");
    q.offer(8);
    check(got.get(got.size() - 1) == 8, "an idle board takes a step at once");
  }

  /** Waiting turned off (animation off): each step applied as it comes, after anything already waiting. */
  static void disabledPassesThrough() {
    long[] t = { 0 }; boolean[] on = { true };
    List<Integer> got = new ArrayList<>();
    StepQueue<Integer> q = new StepQueue<Integer>(() -> true, got::add, 8, 0, () -> t[0]).manual().enabledWhen(() -> on[0]);
    q.offer(1); on[0] = false; q.offer(2);
    check(got.equals(Arrays.asList(1, 2)), "off: what waited first, then the new step " + got);
  }

  /** whenShown: in order, once the step is applied and shown; the safety net; a jump. */
  static void shownSignal() {
    long[] t = { 0 }; int[] n = { 0 }; boolean[] showing = { false };
    Shown s = new Shown(() -> n[0], () -> showing[0], 9000, () -> t[0]).manual();
    List<String> ran = new ArrayList<>();
    s.whenShown(0, () -> ran.add("now"));
    check(ran.equals(Arrays.asList("now")), "a step already shown runs at once");
    s.whenShown(2, () -> ran.add("a")); s.whenShown(1, () -> ran.add("b"));
    n[0] = 2; showing[0] = true; s.poll();
    check(ran.size() == 1, "nothing runs while the board shows");
    showing[0] = false; s.poll();
    check(ran.equals(Arrays.asList("now", "a", "b")), "run in the order asked " + ran);
    showing[0] = true; s.whenShown(3, () -> ran.add("late")); n[0] = 3;
    t[0] += 9000; s.poll();
    check(ran.contains("late"), "the safety net runs it after the longest wait");
    s.whenShown(4, () -> ran.add("reached")); s.whenShown(9, () -> ran.add("beyond"));
    n[0] = 4; s.jump();
    check(ran.contains("reached") && !ran.contains("beyond") && !s.waiting(), "a jump runs what was reached and drops the rest " + ran);
  }

  /** The recorder: an effect before its cause, and a cause never shown, are faults; cause-first is clean. */
  static void beatsFindFaults() {
    long[] t = { 0 };
    Beats b = new Beats(() -> t[0]);
    b.start("x", null); check(b.all().isEmpty(), "off: nothing recorded");
    b.on = true;
    b.start("throw", null, 0); b.end("throw", 1700);
    b.start("hits", "throw", 1200); b.end("hits", 1500);
    b.start("prompt", "hits", 1600); b.end("prompt", 1600);
    b.start("flip", "turnEnd", 1800);
    List<String> f = b.faults(0);
    check(f.size() == 2, "two faults found " + f);
    check(f.toString().contains("hits: started 500 ms before its cause throw"), "hits before the dice landed " + f);
    check(f.toString().contains("never shown"), "a cause never shown " + f);
    b.clear();
    b.start("throw", null, 0); b.end("throw", 1700); b.start("hits", "throw", 1700); b.end("hits", 2000); b.instant("prompt", "hits");
    t[0] = 2000; b.instant("count", "hits");
    check(b.faults(0).size() == 1 && b.faults(0).get(0).startsWith("prompt"), "a beat at the wrong moment is caught " + b.faults(0));
  }
}
