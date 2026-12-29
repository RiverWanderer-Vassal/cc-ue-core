package ccue.vassal;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;

/** GameFiles: battle.txt, .why and .undo beside the log; undone reasons marked; nothing written without a log. */
public class GameFilesTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static String read(File f) throws Exception { return new String(Files.readAllBytes(f.toPath()), "UTF-8"); }
  public static void main(String[] a) throws Exception {
    File dir = Files.createTempDirectory("gamefiles").toFile();
    File log = new File(dir, "CCMWOTR01-Mark-v-VarRobot-00619f.vlog");
    GameFiles.log = () -> null;
    GameFiles.why("g1", 3, "TOP", "MOVE|a", "nothing written yet");
    check(dir.list().length == 0, "no log: no files");
    GameFiles.newGame();
    GameFiles.log = () -> log;
    GameFiles.why("g1", 5, "BOTTOM", "CARD|7", "best section");
    GameFiles.why("g1", 7, "BOTTOM", "MOVE|x|~extra", "close the gap\tnow");
    File why = new File(dir, "CCMWOTR01-Mark-v-VarRobot-00619f.why");
    check(why.isFile() && read(why).split("\n").length == 2, ".why has two lines");
    check(read(why).contains("close the gap now"), "tabs in a reason are spaces");
    String u = GameFiles.undone(6, Arrays.asList("MOVE|x"), "Mark");
    File undo = new File(dir, "CCMWOTR01-Mark-v-VarRobot-00619f.undo");
    check(undo.isFile() && read(undo).contains("undo from step 6 (1 step) by Mark") && u.contains("\tMOVE|x"), ".undo written");
    check(read(why).split("\n")[1].endsWith("\tUNDONE") && !read(why).split("\n")[0].endsWith("UNDONE"), "the undone reason is marked, the earlier kept");
    check(GameFiles.lastWhy("g1", 8, 25).size() == 1, "lastWhy leaves out undone reasons");
    check(GameFiles.undos().size() == 1, "undos for the report");
    GameFiles.battleLog(log, "[1] Yorkist plays Foot Onslaught\n");
    File bt = new File(dir, "CCMWOTR01-Mark-v-VarRobot-00619f battle.txt");
    check(bt.isFile() && read(bt).contains("Foot Onslaught"), "battle.txt written");
    GameFiles.why("g2", 1, "TOP", "X", "new game");
    check(read(why).split("\n").length == 1, "a new game key starts the reasons again");
    GameFiles.newGame(); check(GameFiles.undos().isEmpty(), "newGame clears undos");
    for (File f : dir.listFiles()) f.delete(); dir.delete();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
