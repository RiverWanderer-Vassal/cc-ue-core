package ccue.vassal;

import java.io.File;
import java.nio.file.Files;

/** LogFolders: the games' folders in Documents/C&C Ultimate Edition for Vassal, and the move from the old ones. Prints ALL OK. */
public class LogFoldersTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { System.out.println("FAIL " + what); bad++; } }
  static File write(File f, String text) throws Exception { f.getParentFile().mkdirs(); Files.write(f.toPath(), text.getBytes("UTF-8")); return f; }
  static String read(File f) throws Exception { return new String(Files.readAllBytes(f.toPath()), "UTF-8"); }

  public static void main(String[] a) throws Exception {
    File home = Files.createTempDirectory("lf").toFile();
    System.setProperty("user.home", home.getPath());
    System.setProperty("os.name", "Mac OS X");   // documents() = home/Documents
    File docs = new File(home, "Documents");
    check(LogFolders.documents().equals(docs), "documents on a Mac");
    check(LogFolders.of("Ancients").equals(new File(new File(docs, "C&C Ultimate Edition for Vassal"), "Ancients")), "the new folder");

    // 1. a fresh rename: the whole old folder becomes the new one, hidden files and all
    File old = new File(docs, "CCAUE Logs");
    write(new File(old, "Issus - 333 BC/Game 012/Game 012.vlog"), "log12");
    write(new File(old, ".test-reports.txt"), "rec");
    write(new File(old, "cache/X01.jpg"), "map");
    File to = LogFolders.forGame("Ancients", "CCAUE Logs");
    check(to.equals(LogFolders.of("Ancients")), "forGame gives the new folder");
    check(!old.exists(), "old folder gone after the rename");
    check(read(new File(to, "Issus - 333 BC/Game 012/Game 012.vlog")).equals("log12"), "log moved");
    check(read(new File(to, ".test-reports.txt")).equals("rec"), "hidden file moved");
    check(read(new File(to, "cache/X01.jpg")).equals("map"), "cache moved");
    check(LogFolders.moved("Ancients") != null && LogFolders.moved("Ancients").moved == 1, "one rename noted");

    // 2. once per session: a second call does not look again
    write(new File(old, "later.txt"), "x");
    LogFolders.forGame("Ancients", "CCAUE Logs");
    check(new File(old, "later.txt").exists(), "not looked at twice in a session");

    // 3. a merge: the new folder exists; nothing is overwritten, a taken name stays behind, an empty old folder goes
    LogFolders.reset();
    File n = LogFolders.of("Napoleonics"), o = new File(docs, "CCNUE Logs");
    write(new File(n, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.vlog"), "new");
    write(new File(o, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.vlog"), "old");   // the same name: kept in the old folder
    write(new File(o, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.times"), "times");
    write(new File(o, "Rolica/Game 001/Game 001.vlog"), "g1");
    write(new File(o, "Waterloo/w.vlog"), "w");
    LogFolders.Moved m = LogFolders.migrate(o, n);
    check(read(new File(n, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.vlog")).equals("new"), "never overwritten");
    check(read(new File(o, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.vlog")).equals("old"), "a clash stays in the old folder");
    check(read(new File(n, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.times")).equals("times"), "the rest of a game folder merged");
    check(read(new File(n, "Rolica/Game 001/Game 001.vlog")).equals("g1"), "another game moved");
    check(read(new File(n, "Waterloo/w.vlog")).equals("w"), "another scenario moved");
    check(m.left.size() == 1 && m.left.get(0).endsWith("abc123.vlog"), "the clash listed: " + m.left);
    check(o.isDirectory() && !new File(o, "Waterloo").exists(), "old folder kept while it holds a clash");
    new File(o, "Rolica/CCNB001-AVsB-abc123/CCNB001-AVsB-abc123.vlog").delete();
    m = LogFolders.migrate(o, n);
    check(!o.exists(), "empty old folder removed: " + m);

    // 4. nothing there: nothing done; same folder: nothing done
    check(!LogFolders.migrate(new File(docs, "nope"), n).any(), "no old folder");
    check(!LogFolders.migrate(n, n).any() && n.isDirectory(), "same folder");

    // 5. a file where the new folder should be: left alone, error noted
    File f = write(new File(LogFolders.parent(), "Medieval"), "a file");
    write(new File(docs, "CCMUE Logs/x.vlog"), "x");
    m = LogFolders.migrate(new File(docs, "CCMUE Logs"), f);
    check(m.error != null && new File(docs, "CCMUE Logs/x.vlog").exists() && read(f).equals("a file"), "a file in the way: nothing moved");

    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad != 0) System.exit(1);
  }
}
