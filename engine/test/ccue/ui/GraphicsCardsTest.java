package ccue.ui;

/** Graphics card details for reports: one line, never waits. */
public final class GraphicsCardsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    long t0 = System.nanoTime(); String l = GraphicsCards.line(); long ms = (System.nanoTime() - t0) / 1_000_000;
    check(l.startsWith("Graphics: ") && l.contains("; drawn by "), "line " + l);
    check(ms < 2000, "does not wait (" + ms + " ms)");
    for (int i = 0; i < 120 && GraphicsCards.line().contains("not read yet"); i++) Thread.sleep(100);
    System.out.println(GraphicsCards.line());
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
