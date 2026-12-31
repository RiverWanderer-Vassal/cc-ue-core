package ccue.ui;

/** TerrainByRule: plain swap = tile name; rule name + "Plays as"; changed effect = "In this battle". */
public final class TerrainByRuleTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  public static void main(String[] a) {
    TerrainByRule.Shown s = TerrainByRule.of("Fordable River", null, false, null);
    check(s.title.equals("Fordable River") && s.note == null, "plain swap: the tile's own name, no note");
    s = TerrainByRule.of("Fordable River", "Town ditch", false, null);
    check(s.title.equals("Town ditch") && "Plays as Fordable River".equals(s.note), "named by the rule: " + s);
    s = TerrainByRule.of("Hill", null, true, null);
    check(s.title.equals("Hill") && "In this battle".equals(s.note), "effect changed: " + s);
    s = TerrainByRule.of("Broken Ground", "Rugged hills", true, null);
    check(s.title.equals("Rugged hills") && s.note.contains("changed in this battle"), "named and changed: " + s);
    s = TerrainByRule.of("Ford", "ford", false, null);
    check(s.title.equals("Ford") && s.note == null, "a rule name that is only the tile's own name is a plain swap");
    s = TerrainByRule.of("Fordable River", "Fossé", false, (k, x) -> k.equals("ui.terrainRule.playsAs") ? "Se joue comme " + x[0] : null);
    check("Se joue comme Fordable River".equals(s.note), "the player's language: " + s.note);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
