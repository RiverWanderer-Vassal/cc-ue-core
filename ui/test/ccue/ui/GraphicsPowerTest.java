// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.util.concurrent.atomic.AtomicInteger;

/** Light graphics on slow computers: judged by a timed drawing or by real frames; the Mode overrides; listeners told once. */
public class GraphicsPowerTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    // the module's own work is what counts: a fake processor clock that each drawing moves on by its cost
    GraphicsPower.clock = () -> cpu.get() * 1_000_000L;
    AtomicInteger told = new AtomicInteger();
    GraphicsPower.addListener(told::incrementAndGet);

    GraphicsPower.reset();
    double fast = GraphicsPower.measureNow(400, 300, g -> g.fillRect(0, 0, 400, 300));
    check(fast < GraphicsPower.SLOW_MEASURE_MS && !GraphicsPower.light(), "a quick drawing keeps full graphics (" + fast + " ms)");
    check(told.get() == 0, "no change, no news");

    double slow = GraphicsPower.measureNow(40, 30, g -> work(70));
    check(slow >= 70 && GraphicsPower.light(), "a slow drawing makes it light (" + slow + " ms)");
    check(told.get() == 1, "listeners told once");
    check(GraphicsPower.reason().contains(ccue.setup.Settings.name()), "the hover says where to change it");

    GraphicsPower.setMode(GraphicsPower.Mode.FULL);
    check(!GraphicsPower.light() && GraphicsPower.judgedSlow(), "Full: never light, the verdict kept");
    check(told.get() == 2, "listeners told of the Mode");
    GraphicsPower.setMode(GraphicsPower.Mode.AUTO);
    check(GraphicsPower.light(), "Automatic: light again");

    GraphicsPower.reset();
    GraphicsPower.setMode(GraphicsPower.Mode.LIGHT);
    check(GraphicsPower.light() && !GraphicsPower.judgedSlow(), "Light: always light");
    check(GraphicsPower.reason().contains("Light"), "the hover names the setting");

    // nothing during play changes the graphics, either way (Mark, 23:25-23:26)
    GraphicsPower.reset();
    Boolean[] saved = { null };
    GraphicsPower.setSaver(v -> saved[0] = v);
    for (int i = 0; i < 20 * GraphicsPower.FRAMES; i++) GraphicsPower.frame(200_000_000L);
    check(!GraphicsPower.light(), "slow frames during play never bring light graphics on");
    check(saved[0] == null, "nothing saved in the game's preference");
    GraphicsPower.measureNow(40, 30, g -> work(70));
    check(GraphicsPower.light(), "judged slow");
    for (int i = 0; i < 20 * GraphicsPower.FRAMES; i++) GraphicsPower.frame(2_000_000L);
    check(GraphicsPower.light(), "quick frames during play never lift it");

    // an earlier version's saved "slow": not used, and cleared through the saver (either order of the game's calls)
    GraphicsPower.reset();
    Boolean[] cleared = { null };
    GraphicsPower.restore(true);
    check(!GraphicsPower.light(), "an old saved verdict no longer starts light");
    GraphicsPower.setSaver(v -> cleared[0] = v);
    check(Boolean.FALSE.equals(cleared[0]), "the old verdict is cleared once the saver is known");
    GraphicsPower.reset();
    Boolean[] cleared2 = { null };
    GraphicsPower.setSaver(v -> cleared2[0] = v);
    GraphicsPower.restore(true);
    check(Boolean.FALSE.equals(cleared2[0]), "cleared when the saver came first");
    GraphicsPower.reset();
    Boolean[] none = { null };
    GraphicsPower.setSaver(v -> none[0] = v); GraphicsPower.restore(false);
    check(none[0] == null, "nothing stored, nothing written");

    // the one check, the first time on this computer: a busy moment is timed again; kept; never again
    GraphicsPower.PREF_NODE = "ccue/graphicsPowerTest";
    GraphicsPower.forgetCheck(); GraphicsPower.reset();
    GraphicsPower.REMEASURE_MS = 20;
    int[] calls = { 0 };
    GraphicsPower.measure(40, 30, g -> { if (calls[0]++ < 6) work(70); }, null).join(10000);
    check(!GraphicsPower.light() && calls[0] > 6, "busy at the first opening, quick a moment later: full graphics (" + calls[0] + " drawings)");
    check(GraphicsPower.measure(40, 30, g -> work(70), null) == null && !GraphicsPower.light(), "later in the session: not checked again");
    GraphicsPower.reset();   // the next opening
    int[] again = { 0 };
    check(GraphicsPower.measure(40, 30, g -> { again[0]++; work(70); }, null) == null && again[0] == 0 && !GraphicsPower.light(), "next opening: the kept answer, no timing");
    GraphicsPower.forgetCheck(); GraphicsPower.reset();
    GraphicsPower.measure(40, 30, g -> work(70), null).join(20000);
    check(GraphicsPower.light(), "slow at every timing of the first check: light");
    GraphicsPower.reset();
    check(GraphicsPower.measure(40, 30, g -> {}, null) == null && GraphicsPower.light(), "next opening: still light from the kept answer");
    GraphicsPower.setMode(GraphicsPower.Mode.FULL);
    check(!GraphicsPower.light(), "the player's Full wins");
    GraphicsPower.forgetCheck(); GraphicsPower.reset();
    GraphicsPower.REMEASURE_MS = 2_000; GraphicsPower.PREF_NODE = "ccue/graphicsPower2";

    // a drawing that throws says nothing
    GraphicsPower.reset();
    GraphicsPower.PREF_NODE = "ccue/graphicsPowerTest"; GraphicsPower.forgetCheck();
    GraphicsPower.measure(10, 10, g -> { throw new IllegalStateException(); }, null).join(5000);
    GraphicsPower.reset();
    Thread th = GraphicsPower.measure(10, 10, g -> {}, null);
    check(th != null, "a failed check is not kept: checked again next time");
    if (th != null) th.join(5000);
    GraphicsPower.forgetCheck(); GraphicsPower.PREF_NODE = "ccue/graphicsPower2";
    check(!GraphicsPower.light(), "a failing drawing judges nothing");

    // the real clock (v0.247.0): time the computer spends on other programs is not the module's work
    GraphicsPower.clock = oldClock; GraphicsPower.reset();
    if (GraphicsPower.countsOwnWork()) {
      double waited = GraphicsPower.measureNow(40, 30, g -> sleep(70));
      check(waited < GraphicsPower.SLOW_MEASURE_MS && !GraphicsPower.light(), "a drawing held up 70 ms by other work, doing little itself: full graphics (" + waited + " ms)");
      java.util.List<Thread> hogs = new java.util.ArrayList<>(); volatile_stop = false;
      int n = Runtime.getRuntime().availableProcessors() * 2;
      for (int i = 0; i < n; i++) { Thread h = new Thread(() -> { long x = 0; while (!volatile_stop) x += System.nanoTime() % 7; if (x == 42) System.out.print(""); }); h.setDaemon(true); h.start(); hogs.add(h); }
      double busy = GraphicsPower.measureNow(1440, 875, GraphicsPower.typicalFrame(1440, 875));
      volatile_stop = true; for (Thread h : hogs) h.join(2000);
      check(!GraphicsPower.light(), "the typical battlefield on a computer busy with " + n + " other threads: full graphics (" + Math.round(busy) + " ms own work)");
      System.out.println("  typical battlefield 1440x875, own work: busy " + Math.round(busy) + " ms");
    } else System.out.println("  (this Java gives no processor time: the clock is used)");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static final java.util.concurrent.atomic.AtomicLong cpu = new java.util.concurrent.atomic.AtomicLong();
  static final java.util.function.LongSupplier oldClock = GraphicsPower.clock;
  static volatile boolean volatile_stop;
  /** A drawing that costs the module ms of its own work (the fake processor clock). */
  static void work(long ms) { cpu.addAndGet(ms); }
  static void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new RuntimeException(e); } }
}
