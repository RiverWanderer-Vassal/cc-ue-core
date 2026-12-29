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

  /** A board that takes a step in at its next frame and shows it (dice thrown, then hits), recording each beat as it is
   *  seen at a frame, never a planned time. */
  static final class Board {
    final long[] t; final Beats beats;
    final List<Integer> applied = new ArrayList<>();
    int seen; String phase = "idle"; long phaseEnd; int cur = -1; String lastHits;
    Board(long[] t, Beats beats) { this.t = t; this.beats = beats; }
    boolean showing() { return seen < applied.size() || !"idle".equals(phase); }
    void frame() {
      if ("throw".equals(phase) && t[0] >= phaseEnd) { beats.end("s" + cur + ".throw"); beats.start("s" + cur + ".hits", "s" + cur + ".throw"); phase = "hits"; phaseEnd = t[0] + 200; }
      else if ("hits".equals(phase) && t[0] >= phaseEnd) { beats.end("s" + cur + ".hits"); lastHits = "s" + cur + ".hits"; phase = "idle"; }
      if (applied.size() - seen > 3) seen = applied.size() - 1;   // a click's flush left several: the board jumps to the last, as a game's does
      if ("idle".equals(phase) && seen < applied.size()) {
        cur = applied.get(seen++);
        beats.start("s" + cur + ".throw", lastHits); phase = "throw"; phaseEnd = t[0] + 400 + (cur % 3) * 300;
      }
    }
  }

  public static void main(String[] a) {
    queueInOrder();
    backlogAndFlush();
    disabledPassesThrough();
    safetyNets();
    shownSignal();
    beatsFindFaults();
    System.out.println(bad == 0 ? "ALL OK" : "FAILED " + bad);
    System.exit(bad == 0 ? 0 : 1);
  }

  /**
   * Five intakes as a game has them, each on its own schedule: the other player's commands and a game room's moves
   * arriving in bursts, a log stepped by the viewer, the computer player stepping once the board has shown the last
   * (Shown.whenIdle), and the player's own click, which first applies what waits (flush) and then is applied. Every
   * step must be applied in the order it was offered, each only once the one before was shown (but a click's flush),
   * and every beat after its cause.
   */
  static void queueInOrder() {
    long[] t = { 1000 };
    Beats beats = new Beats(() -> t[0]); beats.on = true;
    Board b = new Board(t, beats);
    List<Integer> offered = new ArrayList<>();
    List<Boolean> boardIdle = new ArrayList<>(); List<Boolean> flushed = new ArrayList<>(); boolean[] flushing = { false };
    StepQueue<Integer> q = new StepQueue<Integer>(b::showing, s -> { boardIdle.add(!b.showing()); flushed.add(flushing[0]); b.applied.add(s); }, 1000, 300, () -> t[0]).manual();
    Shown shown = new Shown(b.applied::size, () -> b.showing() || q.waiting(), 9000, () -> t[0]).manual();
    Random r = new Random(7); int[] next = { 1 }; int[] counts = new int[5];
    java.util.function.IntConsumer offer = k -> { counts[k]++; offered.add(next[0]); q.offer(next[0]++); };
    boolean[] botAsked = { false };
    for (int frame = 0; frame < 3000; frame++) {
      t[0] += 50;
      int roll = r.nextInt(200);
      if (roll < 3) { int n = 1 + r.nextInt(4); for (int i = 0; i < n; i++) offer.accept(0); }         // the other player
      else if (roll < 5) { int n = 1 + r.nextInt(3); for (int i = 0; i < n; i++) offer.accept(1); }    // a game room's moves
      else if (roll < 7) offer.accept(2);                                                                // a log stepped
      else if (roll < 8 && !botAsked[0]) { botAsked[0] = true; shown.whenIdle(() -> { botAsked[0] = false; offer.accept(3); }); }   // the computer
      else if (roll < 9) { flushing[0] = true; q.flush(); flushing[0] = false; offer.accept(4); }        // the player's own click
      b.frame(); q.tick(); shown.poll();
    }
    for (int k = 0; k < 4000 && (q.waiting() || b.showing()); k++) { t[0] += 50; b.frame(); q.tick(); }
    check(!q.waiting(), "queue emptied");
    for (int k = 0; k < 5; k++) check(counts[k] > 3, "intake " + k + " used (" + counts[k] + ")");
    check(b.applied.equals(offered), "steps applied in the order offered");
    for (int i = 1; i < boardIdle.size(); i++) if (!flushed.get(i)) check(boardIdle.get(i), "step " + b.applied.get(i) + " applied while the one before was still shown");
    List<String> f = beats.faults(0);
    check(f.isEmpty(), "every beat after its cause: " + (f.isEmpty() ? "" : f.get(0)));
    check(beats.all().size() > 100, "beats recorded as frames reached them (" + beats.all().size() + ")");
  }

  /** More than the backlog waiting: applied at once; flush applies what waits; clear drops it. */
  static void backlogAndFlush() {
    long[] t = { 0 };
    List<Integer> got = new ArrayList<>();
    boolean[] showing = { true };
    StepQueue<Integer> q = new StepQueue<Integer>(() -> showing[0], got::add, 3, 0, () -> t[0]).manual();
    for (int i = 1; i <= 4; i++) q.offer(i);
    check(got.isEmpty() && q.size() == 4, "steps wait while the board shows");
    List<Integer> p = q.pending(); p.clear();
    check(q.pending().equals(Arrays.asList(1, 2, 3, 4)) && got.isEmpty() && q.size() == 4, "pending: a copy of what waits, nothing applied");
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

  /** A board that never says it is done: the step goes after the longest wait. A step that throws leaves the rest. */
  static void safetyNets() {
    long[] t = { 0 };
    List<Integer> got = new ArrayList<>();
    StepQueue<Integer> q = new StepQueue<Integer>(() -> true, got::add, 8, 0, () -> t[0]).manual().maxWait(9000);
    q.offer(1); q.tick();
    check(got.isEmpty(), "waits while the board shows");
    t[0] += 9000; q.tick();
    check(got.equals(Arrays.asList(1)), "applied after the longest wait " + got);
    List<Integer> got2 = new ArrayList<>();
    StepQueue<Integer> q3 = new StepQueue<Integer>(() -> true, s -> { if (s == 2) throw new IllegalStateException("refused"); got2.add(s); }, 8, 0, () -> t[0]).manual();
    q3.offer(1); q3.offer(2); q3.offer(3);
    try { q3.flush(); check(false, "a throwing step is reported"); } catch (IllegalStateException e) { }
    check(got2.equals(Arrays.asList(1)) && q3.size() == 1, "the step after a refused one still waits " + got2 + " " + q3.size());
    q3.flush();
    check(got2.equals(Arrays.asList(1, 3)), "and is applied next " + got2);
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
    n[0] = 4; int dropped = s.jump();
    check(ran.contains("reached") && !ran.contains("beyond") && !s.waiting() && dropped == 1, "a jump runs what was reached and reports what it drops " + ran + " " + dropped);
    showing[0] = false; check(!s.busy().getAsBoolean(), "busy() for older hosts follows the signal");
    showing[0] = true; check(s.busy().getAsBoolean(), "and is busy while the board shows");
  }

  /** The recorder: an effect before its cause, and a cause never shown, are faults; cause-first is clean. */
  static void beatsFindFaults() {
    long[] t = { 0 };
    Beats b = new Beats(() -> t[0]);
    b.start("x", null); check(b.all().isEmpty(), "off: nothing recorded");
    b.on = true;
    b.start("throw", null);
    t[0] = 1200; b.start("hits", "throw");          // the hits fall while the dice still fly
    t[0] = 1500; b.end("hits");
    t[0] = 1700; b.end("throw");
    t[0] = 1800; b.instant("prompt", "hits"); b.start("flip", "turnEnd");
    List<String> f = b.faults(0);
    check(f.size() == 2, "two faults found " + f);
    check(f.toString().contains("hits: started 500 ms before its cause throw"), "hits before the dice landed " + f);
    check(f.toString().contains("never shown"), "a cause never shown " + f);
    b.clear(); t[0] = 0;
    b.start("throw", null); t[0] = 1700; b.end("throw"); b.start("hits", "throw"); b.instant("prompt", "hits");
    t[0] = 2000; b.end("hits"); b.instant("count", "hits");
    check(b.faults(0).size() == 1 && b.faults(0).get(0).startsWith("prompt"), "a beat at the wrong moment is caught " + b.faults(0));
  }

}
