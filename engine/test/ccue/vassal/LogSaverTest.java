package ccue.vassal;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * LogSaver's file handling: the new log replaces the old one whole, and a file someone else wrote since is told apart
 * (the background write itself, with a running VASSAL, is checked by each game's harness). Prints ALL OK.
 */
public class LogSaverTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { System.out.println("FAIL " + what); bad++; } }

  public static void main(String[] a) throws Exception {
    File dir = Files.createTempDirectory("logsaver").toFile();
    File log = new File(dir, "Game 001.vlog"), tmp = new File(dir, ".Game 001.vlog.saving");
    Files.write(log.toPath(), "old".getBytes(StandardCharsets.UTF_8));
    LogSaver.Stamp before = LogSaver.Stamp.of(log);
    check(before.equals(LogSaver.Stamp.of(log)), "the same file, the same stamp");
    Files.write(tmp.toPath(), "the new log".getBytes(StandardCharsets.UTF_8));
    LogSaver.move(tmp, log);
    check(!tmp.exists(), "the new file is moved, not left beside the log");
    check(new String(Files.readAllBytes(log.toPath()), StandardCharsets.UTF_8).equals("the new log"), "the log is the new one");
    check(!before.equals(LogSaver.Stamp.of(log)), "a rewritten log has a new stamp");
    check(LogSaver.Stamp.of(new File(dir, "none")).equals(LogSaver.Stamp.of(new File(dir, "none either"))), "missing files stamp alike");
    check(!LogSaver.Stamp.of(new File(dir, "none")).equals(LogSaver.Stamp.of(log)), "a missing file is not the log");
    check(LogSaver.idle(5000), "the writer is idle when nothing was asked");
    // each write has a file of its own (two quick undos in CCN MD15, 1 Dec 2026: a shared one was deleted mid-write)
    check(!LogSaver.tmpFor(log, 7).equals(LogSaver.tmpFor(log, 8)), "two writes never share a hidden file");
    check(LogSaver.tmpFor(log, 7).getName().startsWith(".") && LogSaver.tmpFor(log, 7).getParentFile().equals(dir), "the hidden file sits beside the log");
    File old = new File(dir, ".Game 001.vlog.saving"), w6 = LogSaver.tmpFor(log, 6), w9 = LogSaver.tmpFor(log, 9), other = new File(dir, ".Game 002.vlog.3.saving");
    for (File f : new File[] { old, w6, w9, other }) Files.write(f.toPath(), "x".getBytes(StandardCharsets.UTF_8));
    LogSaver.sweep(log, 8);
    check(!old.exists() && !w6.exists(), "older writes' hidden files (and the old shared name) are swept");
    check(w9.exists(), "a newer write's hidden file is left alone");
    check(other.exists(), "another log's hidden file is left alone");
    for (File f : new File[] { w9, other }) f.delete();
    // a background write never starts VASSAL's Module Manager update (a new Java process each time; Mark's iMac, 3 Dec 2026)
    byte[] cls;
    try (java.io.InputStream in = LogSaver.class.getResourceAsStream("LogSaver.class")) { cls = in.readAllBytes(); }
    check(!new String(cls, StandardCharsets.ISO_8859_1).contains("ModuleManagerUpdateHelper"), "the background write does not call the Module Manager update");
    log.delete(); dir.delete();
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
}
