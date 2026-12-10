package ccue.vassal;

/**
 * DiceService against a running dice service (not part of the offline tests): an undo after a roll costs no refusal.
 *   java -Dccue.diceUrl=http://127.0.0.1:8787 -cp <out> ccue.vassal.DiceServiceCheck
 * Prints ALL OK.
 */
public class DiceServiceCheck {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "PASS  " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    ccue.engine.Fair.SERVICE_MODULE = "CCNue";
    String game = DiceService.newGame("DiceServiceCheck");
    String h1 = "aa".repeat(32), h2 = "bb".repeat(32), h3 = "cc".repeat(32), h2b = "dd".repeat(32);
    DiceService.Roll r1 = DiceService.roll(game, 1, h1), r2 = DiceService.roll(game, 2, h2);
    check(r1.n == 1 && r2.n == 2, "two rolls issued as 1 and 2");
    DiceService.Roll again = DiceService.roll(game, 2, h2);
    check(again.n == 2 && again.seed.equals(r2.seed), "a repeat of action 2 gets the same seed");
    // the player undoes action 2 and plays something else: the module asks for number 2 again
    DiceService.Roll redo = DiceService.roll(game, 2, h2b);
    check(redo.n == 3 && !redo.seed.equals(r2.seed), "after an undo the new action gets number 3 and fresh dice");
    DiceService.Roll next = DiceService.roll(game, 3, h3);
    check(next.n == 4, "the next action follows on (4)");
    String audit = new String(new java.net.URL(DiceService.auditUrl(game) + "?format=json").openStream().readAllBytes(), "UTF-8");
    check(!audit.contains("refused"), "no refusal in the audit record (no 409 round trip)");
    check(DiceService.lastIssued(game) == 4, "the audit record agrees: 4 issued");
    System.out.println(fails == 0 ? "DiceServiceCheck: ALL OK" : "DiceServiceCheck: " + fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
