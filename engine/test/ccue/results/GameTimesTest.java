package ccue.results;

/** GameTimes and LogTimes: times, breaks, merges by earliest, early records, tags. Prints ALL OK. */
public final class GameTimesTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    String start = "START|X01|seed=42";
    long[] now = { 1000 };
    GameTimes.clock = () -> now[0];
    GameTimes.reset();
    check(GameTimes.key().isEmpty(), "no key before a game");
    String k = LogTimes.key(start);
    check(k.length() == 12 && k.matches("[0-9a-f]+"), "key 12 hex");
    GameTimes.seen(start, 1, false);
    now[0] = 2000; GameTimes.seen(start, 3, false);
    check(GameTimes.all().equals("0:1000,1:2000,2:2000"), "timed: " + GameTimes.all());
    // a resumed save: a break before the next action made here
    GameTimes.resumed(start, 3);
    now[0] = 90_000; GameTimes.seen(start, 4, false);
    check(GameTimes.all().equals("0:1000,1:2000,2:2000,R3,3:90000"), "break: " + GameTimes.all());
    // replaying: no new times
    GameTimes.seen(start, 6, true);
    check(!GameTimes.all().contains("4:"), "replay untimed");
    // merge keeps the earliest; another game's record waits
    GameTimes.merge(k, "1:1500,4:95000");
    check(GameTimes.all().contains("1:1500") && GameTimes.all().contains("4:95000"), "merge earliest: " + GameTimes.all());
    String other = "START|X02|seed=7", k2 = LogTimes.key(other);
    GameTimes.merge(k2, "0:5,1:6");
    check(!GameTimes.all().contains("0:5"), "other game kept apart");
    GameTimes.game(other);
    check(GameTimes.key().equals(k2) && GameTimes.all().equals("0:5,1:6"), "early record taken: " + GameTimes.all());
    // timeline text and collect by tag
    check(LogTimes.timelineText("0:10,R2,2:30,1:20,1:15").equals("0\t10\n1\t15\nRESUME\n2\t30\n"), "timeline: " + LogTimes.timelineText("0:10,R2,2:30,1:20,1:15"));
    String file = "x\u001bCCN6T\t" + k + "\t0:1,1:2\u001bCCA6T\t" + k + "\t2:3\u001bCCN6T\t" + k2 + "\t9:9";
    check(LogTimes.collect(file, "CCN6T", k).equals("0:1,1:2"), "collect CCN6T");
    check(LogTimes.collect(file, "CCA6T", null).equals("2:3"), "collect CCA6T");
    check(LogTimes.collect(file, "CCN6T", null).equals("0:1,1:2,9:9"), "collect any key");
    check(LogTimes.key("").isEmpty() && LogTimes.collect(null, "T", null).isEmpty(), "empty inputs");
    GameTimes.reset(); GameTimes.clock = System::currentTimeMillis;
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
