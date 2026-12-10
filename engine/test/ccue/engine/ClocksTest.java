package ccue.engine;

/** PlayerClocks: flip, hold, pause and resume, the record and its format. Prints ALL OK. */
public final class ClocksTest {
  public static void main(String[] a) {
    PlayerClocks c = new PlayerClocks("TOP", "BOTTOM");
    c.waitOn("TOP", 0);
    check(c.ms("TOP", 5000) == 5000 && c.ms("BOTTOM", 5000) == 0, "the side waited on runs");
    c.waitOn("BOTTOM", 5000);
    check(c.ms("TOP", 9000) == 5000 && c.ms("BOTTOM", 9000) == 4000, "a flip stops one and starts the other");
    c.hold(true, 9000);
    check(c.ms("BOTTOM", 20000) == 4000 && c.running() == null, "held while dice are shown");
    c.hold(false, 20000);
    c.pause("Mark", 21000);
    check(c.paused() && "Mark".equals(c.pausedBy()) && c.ms("BOTTOM", 99000) == 5000, "paused: both stop");
    c.resume(100000);
    check(!c.paused() && c.ms("BOTTOM", 101000) == 6000, "resumed");
    c.pause("Mark", 101000); c.waitOn("TOP", 200000);
    check(!c.paused() && c.ms("BOTTOM", 200000) == 6000 && c.ms("TOP", 201000) == 6000, "the next step ends a pause");
    String e = c.encode(201000);
    PlayerClocks d = PlayerClocks.decode(e, 500000);
    check(d != null && d.ms("TOP", 501000) == 7000 && d.ms("BOTTOM", 501000) == 6000, "the record travels: " + e);
    check(PlayerClocks.decode("nonsense", 0) == null && PlayerClocks.decode("TOP=x;", 0) == null, "not a record");
    check(PlayerClocks.format(2527000).equals("0:42:07") && PlayerClocks.format(3600000L * 11 + 1000).equals("11:00:01"), "h:mm:ss");
    System.out.println("ALL OK");
  }
  static void check(boolean ok, String what) { if (!ok) { System.out.println("FAIL " + what); System.exit(1); } }
}
