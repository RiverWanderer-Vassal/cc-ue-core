// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.util.concurrent.atomic.AtomicInteger;

/** Light graphics on slow computers: judged by a timed drawing or by real frames; the Mode overrides; listeners told once. */
public class GraphicsPowerTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    AtomicInteger told = new AtomicInteger();
    GraphicsPower.addListener(told::incrementAndGet);

    GraphicsPower.reset();
    double fast = GraphicsPower.measureNow(400, 300, g -> g.fillRect(0, 0, 400, 300));
    check(fast < GraphicsPower.SLOW_MEASURE_MS && !GraphicsPower.light(), "a quick drawing keeps full graphics (" + fast + " ms)");
    check(told.get() == 0, "no change, no news");

    double slow = GraphicsPower.measureNow(40, 30, g -> sleep(70));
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

    // real frames: quick ones never judge; one busy spell does not; slow for SUSTAIN_MS does, and quick frames lift it
    GraphicsPower.reset();
    long[] now = { 0 };
    GraphicsPower.clock = () -> now[0];
    Boolean[] saved = { null };
    GraphicsPower.setSaver(v -> saved[0] = v);
    for (int i = 0; i < 300; i++) GraphicsPower.frame(8_000_000L);
    check(!GraphicsPower.light(), "quick frames keep full graphics");
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(80_000_000L);
    check(!GraphicsPower.light(), "one window of slow frames (a busy spell) judges nothing");
    now[0] += 5_000;
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(80_000_000L);
    check(!GraphicsPower.light(), "slow frames for 5 s: still nothing");
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(8_000_000L);
    now[0] += GraphicsPower.SUSTAIN_MS;
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(80_000_000L);
    check(!GraphicsPower.light(), "a quick window between slow ones starts the wait again");
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(80_000_000L);
    now[0] += GraphicsPower.SUSTAIN_MS;
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(80_000_000L);
    check(GraphicsPower.light(), "slow frames for SUSTAIN_MS make it light");
    check(saved[0] == null, "nothing saved for the next opening");
    check(GraphicsPower.summary().contains("LIGHT"), "summary: " + GraphicsPower.summary());
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(8_000_000L);
    check(GraphicsPower.light(), "one quick window: still light");
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(8_000_000L);
    check(!GraphicsPower.light(), "quick windows in a row lift it");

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

    // a slow timed drawing is timed again; a later quick one lifts it
    GraphicsPower.reset();
    GraphicsPower.REMEASURE_MS = 50;
    int[] calls = { 0 };
    GraphicsPower.measure(40, 30, g -> { if (calls[0]++ < 6) sleep(70); }, null).join(10000);
    check(!GraphicsPower.light() && calls[0] > 6, "busy at start-up, quick a moment later: full graphics (" + calls[0] + " drawings)");
    GraphicsPower.REMEASURE_MS = 60_000;

    // a drawing that throws says nothing
    GraphicsPower.reset();
    GraphicsPower.measure(10, 10, g -> { throw new IllegalStateException(); }, null).join(5000);
    check(!GraphicsPower.light(), "a failing drawing judges nothing");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new RuntimeException(e); } }
}
