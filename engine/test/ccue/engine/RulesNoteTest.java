package ccue.engine;

/** Rules notes: the wording, a source's answer, a source that throws, and the hover's cache. */
public class RulesNoteTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] a) {
    check("Rules note: A leader alone in a hex must evade.".equals(RulesNote.text("a leader alone in a hex must evade")), "capitalised, with a full stop");
    check("Rules note: Two hexes at most (here)".equals(RulesNote.text("Two hexes at most (here)")), "a closing bracket keeps the line as given");
    check(RulesNote.text("Rules note: Already said.").equals("Rules note: Already said."), "the prefix is never said twice");
    check(RulesNote.text(null) == null && RulesNote.text("  ") == null, "no rule, no note");

    int[] asked = { 0 };
    RulesNote.Source<String, String, Integer> src = (g, p, k, h) -> { asked[0]++; return h == 3 ? "units may not end their move on another unit" : h == 9 ? null : h == 7 ? thrower() : "too far"; };
    check("Rules note: Units may not end their move on another unit.".equals(RulesNote.note(src, "g", "LI", RulesNote.Kind.MOVE, 3)), "the source's reason");
    check(RulesNote.note(src, "g", "LI", RulesNote.Kind.MOVE, 9) == null, "allowed: no note");
    check(RulesNote.note(src, "g", "LI", RulesNote.Kind.MOVE, 7) == null, "a source that fails gives no note, never an error");
    check(RulesNote.note(null, "g", "LI", RulesNote.Kind.MOVE, 3) == null && RulesNote.note(src, "g", null, RulesNote.Kind.MOVE, 3) == null, "no source or no piece: no note");

    RulesNote.Hover<String, String, Integer> hov = new RulesNote.Hover<>(src);
    asked[0] = 0;
    String h1 = hov.at("g", "LI", RulesNote.Kind.MOVE, 3, 10), h2 = hov.at("g", "LI", RulesNote.Kind.MOVE, 3, 10);
    check(h1 != null && h1 == h2 && asked[0] == 1, "a mouse held still asks once");
    hov.at("g", "LI", RulesNote.Kind.MOVE, 4, 10); hov.at("g", "LI", RulesNote.Kind.MOVE, 4, 11); hov.at("g", "HI", RulesNote.Kind.MOVE, 4, 11); hov.at("g", "HI", RulesNote.Kind.ATTACK, 4, 11);
    check(asked[0] == 5, "a new hex, step, piece or kind asks again");
    hov.clear(); hov.at("g", "HI", RulesNote.Kind.ATTACK, 4, 11);
    check(asked[0] == 6, "cleared: asks again");

    String old = RulesNote.prefix; RulesNote.prefix = "Note de règle : ";
    check("Note de règle : Trop loin.".equals(RulesNote.text("trop loin")), "the game's own prefix");
    RulesNote.prefix = old;

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static String thrower() { throw new IllegalStateException("boom"); }
}
