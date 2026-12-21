package ccue.legacy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The game-neutral parts of the legacy bridge that need no Vassal running: the restore's reveal test (CCN v4.2.11's own
 * patterns), the child's memory and command line, and the password file read once and deleted. Prints ALL OK.
 */
public class V4BridgeTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    V4Restore.Reveals ccn = V4Restore.patterns(Pattern.compile("Roll_Dice\\.mp3|\\brolls \\d+ dic"),
      Pattern.compile("OldDeckName;(Draw Deck|Tactic Draw Deck|CommandCardsNew|TacticCards|[A-Za-z]+ shuffle);"),
      Pattern.compile(" draws |reshuffles|Scout Action"), Pattern.compile(" plays "));
    check("dice".equals(ccn.reveals("x Roll_Dice.mp3 y")), "a dice roll is a reveal");
    check("draw".equals(ccn.reveals("m OldDeckName;Draw Deck; Mark draws 1 card")), "a card drawn is a reveal");
    check(ccn.reveals("m OldDeckName;Draw Deck; Mark plays Probe Left Flank from French Hand") == null, "a card played from the hand is not");
    check(ccn.reveals("a unit moved") == null, "a move is not");

    String h = V4Child.heap();
    int mb = Integer.parseInt(h.replaceAll("\\D", ""));
    check(h.startsWith("-Xmx") && mb >= 1024 && mb <= 2048, "child memory " + h);

    Path f = Files.createTempFile("pw", ".txt"); Files.write(f, "  secret-1  ".getBytes("UTF-8"));
    System.setProperty("x.test.secret", f.toString());
    check("secret-1".equals(V4Rooms.readSecret("x.test.secret")), "the password is read");
    check(!Files.exists(f), "and its file deleted");
    check(V4Rooms.readSecret("x.test.none") == null, "no file: none");

    Path home = Files.createTempDirectory("v4child");
    try { V4Child.command(home, home.resolve("missing.vmod").toString(), "x/hush/", "Main", Collections.emptyList()); check(false, "a module without its silent classes refused"); }
    catch (Exception e) { check(true, "a module without its silent classes refused (" + e.getClass().getSimpleName() + ")"); }
    V4Child.deleteTree(home.toFile());
    check(!Files.exists(home), "the child's home removed");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
