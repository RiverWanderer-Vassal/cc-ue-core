package ccue.vassal;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;

/** TestReport and ActionComments (core).  java -cp <out> ccue.vassal.TestReportTest  (prints ALL OK) */
public final class TestReportTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } else System.out.println("ok   " + what); }
  public static void main(String[] a) throws Exception {
    // the key: stable, six hex digits, changes with any action
    String k1 = TestReport.key("B001", Arrays.asList("START|x", "PLAY_CARD|A")), k2 = TestReport.key("B001", Arrays.asList("START|x", "PLAY_CARD|B"));
    check(k1.matches("[0-9a-f]{6}") && k1.equals(TestReport.key("B001", Arrays.asList("START|x", "PLAY_CARD|A"))) && !k1.equals(k2), "key " + k1 + " / " + k2);
    // comments: a line and back
    String line = ActionComments.line("rules", "French \"Line\" fires", "two dice?\nor three", "t3.2.57");
    check(line.equals("#comment rules on \"French 'Line' fires\": two dice? / or three  [t3.2.57]"), "line: " + line);
    List<String> got = ActionComments.fromChat(Arrays.asList("- CCNue: last step undone.  [t7.5.205]", "<Mark B> - " + line, "<Nick> - hello  [t3.2.58]"));
    check(got.size() == 1 && got.get(0).equals("- `[t3.2.57]` **Mark B** (rules) on \"French 'Line' fires\": two dice? / or three"), "fromChat: " + got);
    // the zip: the game's files only, text scrubbed, extras added
    File dir = Files.createTempDirectory("tr").toFile(); String home = System.getProperty("user.home");
    Files.write(new File(dir, "G1 chat.txt").toPath(), ("logged to " + home + "/Documents/x.vlog").getBytes(StandardCharsets.UTF_8));
    Files.write(new File(dir, "G1.vlog").toPath(), new byte[] { 1, 2, 3 });
    Files.write(new File(dir, "G2.vlog").toPath(), new byte[] { 4 });
    Files.write(new File(dir, "G1 test report.zip").toPath(), new byte[] { 5 });
    Files.write(new File(dir, "G1 Report.html").toPath(), "<script>".getBytes(StandardCharsets.UTF_8));   // only module game/text files go
    Files.write(new File(dir, "G1 end.jpg").toPath(), new byte[] { 6 });
    Files.write(new File(dir, "G1.seats").toPath(), "1\tTOP\t*".getBytes(StandardCharsets.UTF_8));
    Files.write(new File(dir, "G1.why").toPath(), "3\tFRENCH\tMOVE\tadvance".getBytes(StandardCharsets.UTF_8));   // the computer's reasons go (Mark, 18 Dec 2026)
    Files.write(new File(dir, "G1_v4.vlog").toPath(), new byte[] { 7 });   // the classic copy of the log: never sent (Mark, 13 Dec 2026)
    Map<String, byte[]> extra = new java.util.LinkedHashMap<>();
    extra.put("debug details.txt", "d".getBytes(StandardCharsets.UTF_8)); extra.put("G1_v4.vlog", new byte[] { 8 });
    byte[] zip = TestReport.zip(dir, "G1", extra);
    Map<String, String> in = new TreeMap<>();
    try (ZipInputStream z = new ZipInputStream(new java.io.ByteArrayInputStream(zip))) { ZipEntry e; while ((e = z.getNextEntry()) != null) in.put(e.getName(), new String(z.readAllBytes(), StandardCharsets.UTF_8)); }
    check(in.keySet().equals(new TreeSet<>(Arrays.asList("G1 chat.txt", "G1.seats", "G1.vlog", "G1.why", "debug details.txt"))), "zip holds " + in.keySet());
    check(TestReport.v4Copy("x_V4.vlog") && !TestReport.reportFile("G1_v4.vlog") && TestReport.reportFile("G1.vlog"), "v4 copies left out");
    check(in.get("G1 chat.txt").equals("logged to ~/Documents/x.vlog"), "chat scrubbed: " + in.get("G1 chat.txt"));
    // the record of games sent
    File rec = new File(dir, ".test-reports.txt");
    check(!TestReport.sent(rec, k1), "not sent yet");
    TestReport.record(rec, k1, 14);
    check(TestReport.sent(rec, k1) && !TestReport.sent(rec, k2), "recorded as sent");
    // kept when it can't be sent
    String kept = TestReport.keep(new File(dir, "G1 test report.zip"), "T", Collections.singletonMap("what-happened", "at " + home), zip, null);
    boolean holds = false;
    if (kept != null) try (java.util.zip.ZipFile zf = new java.util.zip.ZipFile(kept)) { holds = zf.getEntry("game files.zip") != null && zf.getEntry("report.txt") != null; }
    check(holds, "kept " + kept);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
