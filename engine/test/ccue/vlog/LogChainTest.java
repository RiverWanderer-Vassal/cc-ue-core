package ccue.vlog;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** LogChain: joining a chain of logs as the vlog_join script does. Prints ALL OK. Optional args: a folder to write the
 *  test logs into (to compare with the script). */
public class LogChainTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static byte[] log(String setupMark, int from, int to) throws IOException {
    String md = "<?xml version=\"1.0\"?><data><version>0.1.1</version><name>Test</name></data>";
    String setup = Seq.join(SavedGame.ESC, "begin_save", "+/1/piece;;;;" + setupMark, "end_save");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (SavedGame.LogWriter w = new SavedGame.LogWriter(out, setup, md, "3.8.1")) { for (int i = from; i <= to; i++) w.accept("CHAT<Mark> move " + i + (i % 3 == 0 ? " with \\ and ;" : "")); }
    return out.toByteArray();
  }

  public static void main(String[] a) throws Exception {
    byte[] l1 = log("start", 1, 5), l2 = log("after5", 4, 9), l3 = log("after9", 10, 12), dup = log("start", 6, 7);
    if (a.length > 0) { Path d = Paths.get(a[0]); Files.createDirectories(d);
      Files.write(d.resolve("01.vlog"), l1); Files.write(d.resolve("02.vlog"), l2); Files.write(d.resolve("03.vlog"), l3); }
    List<LogChain.Log> logs = Arrays.asList(LogChain.read("03_c.vlog", l3), LogChain.read("01_a.vlog", l1), LogChain.read("02_b.vlog", l2));
    logs = LogChain.order(logs);
    check(logs.get(0).name.equals("01_a.vlog") && logs.get(2).name.equals("03_c.vlog"), "order by numbers");
    check(LogChain.natural("turn2", "turn10") < 0, "natural order");
    LogChain.Result r = LogChain.join(logs);
    check(r.moves == 12, "12 moves, got " + r.moves);
    check(r.perLog.get(1)[1] == 2, "2 repeated moves dropped");
    check(r.warnings.isEmpty(), "no warnings: " + r.warnings);
    List<String> moves = new ArrayList<>();
    for (String e : SavedGame.entries(SavedGame.text(r.file))) if (e.startsWith("LOG\t")) moves.add(e);
    check(moves.size() == 12, "joined file has 12 moves");
    for (int i = 0; i < moves.size(); i++) check(moves.get(i).contains("move " + (i + 1)), "move " + (i + 1) + " in place");
    check(SavedGame.text(r.file).contains("piece;;;;start"), "keeps the first log's start");
    check(!SavedGame.text(r.file).contains("after5"), "drops later starts");
    if (a.length > 0) Files.write(Paths.get(a[0]).resolve("java.vlog"), r.file);
    LogChain.Result w = LogChain.join(Arrays.asList(LogChain.read("a", l1), LogChain.read("b", dup)));
    check(w.warnings.size() == 1 && w.warnings.get(0).contains("same position"), "same start warned: " + w.warnings);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
