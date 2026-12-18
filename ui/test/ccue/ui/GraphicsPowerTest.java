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

    // real frames: quick ones never judge; slow ones do, once, and are saved for the next opening
    GraphicsPower.reset();
    boolean[] saved = { false };
    GraphicsPower.setSaver(v -> saved[0] = v);
    for (int i = 0; i < 300; i++) GraphicsPower.frame(8_000_000L);
    check(!GraphicsPower.light() && !saved[0], "quick frames keep full graphics");
    for (int i = 0; i < GraphicsPower.FRAMES; i++) GraphicsPower.frame(80_000_000L);
    check(GraphicsPower.light() && saved[0], "slow frames make it light and are saved");
    check(GraphicsPower.summary().contains("LIGHT"), "summary: " + GraphicsPower.summary());

    GraphicsPower.reset();
    GraphicsPower.restore(true);
    check(GraphicsPower.light(), "a verdict saved in an earlier session starts light");

    // a drawing that throws says nothing
    GraphicsPower.reset();
    GraphicsPower.measure(10, 10, g -> { throw new IllegalStateException(); }, null).join(5000);
    check(!GraphicsPower.light(), "a failing drawing judges nothing");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new RuntimeException(e); } }
}
