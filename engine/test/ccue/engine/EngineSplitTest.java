package ccue.engine;

import java.util.*;

/**
 * Golden checks for the shared engine pieces: Draws gives exactly the numbers the UE engines drew before the split
 * (vectors taken from CCN UE's Action.next on 5 Nov 2026), and Wire reads and writes the action text unchanged.
 * Run: java -cp <out> ccue.engine.EngineSplitTest (prints ALL OK).
 */
public class EngineSplitTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  static final int[] NS = { 6, 6, 6, 6, 6, 2, 3, 90, 50, 7, 1000, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6 };
  static final String[][] VECTORS = {
    { "00", "0,1,0,5,3,1,2,85,0,5,715,4,1,1,5,1,3,5,5,2,2,2,1,1,2," },
    { "5f2c9e0a1b7d44e3a9c0f6b2d18e7a35c4b9f0e2d6a1c8b7e5f3a2d1c0b9e8f7", "4,1,1,4,1,1,2,58,40,6,970,5,1,0,0,5,1,2,3,1,1,1,3,1,2," },
    { "seed-with-#-and-:", "0,4,2,3,3,1,0,65,13,3,647,1,2,4,5,2,1,5,4,4,1,1,2,4,0," },
  };

  public static void main(String[] a) {
    for (String[] v : VECTORS) {
      Draws d = new Draws(v[0]); StringBuilder sb = new StringBuilder();
      for (int n : NS) sb.append(d.next(n)).append(',');
      check(sb.toString().equals(v[1]), "draws for seed " + v[0] + ": " + sb);
    }
    String[] wire = {
      "PLAY_CARD|ATTACK_CENTER",
      "MOVE|12|4,7",
      "ATTACK|12|5,6|14|~3,1,5",
      "ATTACK|12|5,6|~SL:5f2c9e0a1b7d44e3",
      "ATTACK|3|2,2|~SS:abcd:17:c2lnbmF0dXJl",
      "ORDERS_DONE",
      "RESPOND|PAY:TUCKED",
      "CONCEDE|START|DECK:GMT90|IT6|~SP:00:aa:bb:cc",
      "SELECT_HEX||",
    };
    for (String w : wire) {
      Wire.Parts p = Wire.decode(w);
      check(Wire.encode(p.type, p.args, p.rolls, p.seed, p.prov, p.proof).equals(w), "round trip " + w);
    }
    Wire.Parts s = Wire.decode("ATTACK|3|2,2|~SS:abcd:17:c2lnbmF0dXJl");
    check(s.prov == 'S' && s.seed.equals("abcd") && s.proof.equals("17:c2lnbmF0dXJl") && Wire.serviceN(s.prov, s.proof) == 17, "service seed parts");
    check(Wire.core("RESPOND", Arrays.asList("a|b", "c~d")).equals("RESPOND|a/b|c-d"), "arguments made safe");
    check(Side.TOP.other() == Side.BOTTOM && Side.TOP.homeStep() == -1 && Side.BOTTOM.homeStep() == 1, "Side");
    Msg m = Msg.of("log.x", Msg.k("terrain.HILL"), 3);
    check(m.toString().startsWith("log.x"), "Msg default rendering");
    Msg.english = x -> "EN:" + x.key;
    check(m.toString().equals("EN:log.x"), "Msg rendering set by the game");
    check(new GameError(m, "nope").getMessage().equals("nope") && new GameError(m, "nope").msg == m, "GameError");
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad > 0) System.exit(1);
  }
}
