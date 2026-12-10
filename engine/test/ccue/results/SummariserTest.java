package ccue.results;

import java.util.*;

/**
 * Checks the summariser against a tiny made-up game whose figures can be worked out by hand.
 * Die: A A B C F S (CCN-like: "A" twice). Run: java ccue.results.SummariserTest (exit 1 on failure).
 */
public final class SummariserTest {
  /** The made-up game: actions are "ROLL|side|faces|hitFaces|purpose", "CARD|name", "WIN|side", "START". */
  static final class Fake {
    final List<RollInfo> rolls = new ArrayList<>();
    String onTurn = "TOP", winner; int turn = 1; int topBlocks = 10, bottomBlocks = 10; int topBanners, bottomBanners;
  }

  static final class Hooks implements ResultsHooks<Fake> {
    public String module() { return "TESTue"; }
    public String version() { return "0.0.0"; }
    public String stateTag() { return "TESTS"; }
    public String actionTag() { return "TESTA"; }
    public Fake newGame(String s) { return new Fake(); }
    public void apply(Fake g, String a) {
      String[] f = a.split("\\|");
      switch (f[0]) {
        case "ROLL": {
          List<String> faces = Arrays.asList(f[2].split(","));
          Set<String> hit = f[3].isEmpty() ? Set.of() : new HashSet<>(Arrays.asList(f[3].split(",")));
          int hits = 0, flags = 0;
          for (String x : faces) { if (hit.contains(x)) hits++; if (x.equals("F")) flags++; }
          if (f[4].equals("leader-check")) hits = faces.contains("S") ? 1 : 0;
          g.rolls.add(new RollInfo(f[1], f[4], "roll." + f[4], faces, hit, hits, flags));
          if (f[1].equals("TOP")) g.bottomBlocks -= hits; else g.topBlocks -= hits;
          break;
        }
        case "END": g.onTurn = g.onTurn.equals("TOP") ? "BOTTOM" : "TOP"; g.turn++; break;
        case "WIN": g.winner = f[1]; if (f[1].equals("TOP")) g.topBanners = 2; break;
        default: break;
      }
    }
    public List<String> die() { return List.of("A", "A", "B", "C", "F", "S"); }
    public Map<String, Object> scenario(Fake g) { return Map.of("code", "T1"); }
    public Map<String, Object> format(Fake g) { Map<String, Object> m = new LinkedHashMap<>(); m.put("format", "standard"); m.put("players", 2); return m; }
    public Map<String, Object> options(Fake g) { return Map.of(); }
    public List<String> sides() { return List.of("TOP", "BOTTOM"); }
    public String sideName(Fake g, String s) { return s.equals("TOP") ? "French" : "Allies"; }
    public Forces forces(Fake g, String s) { return new Forces(3, s.equals("TOP") ? g.topBlocks : g.bottomBlocks, 1); }
    public int rollCount(Fake g) { return g.rolls.size(); }
    public RollInfo roll(Fake g, int i) { return g.rolls.get(i); }
    public int sideTurn(Fake g) { return g.turn; }
    public String sideOnTurn(Fake g) { return g.onTurn; }
    public String cardPlayed(Fake g, String a) { return a.startsWith("CARD|") ? a.substring(5) : null; }
    public Outcome outcome(Fake g) { return g.winner == null ? null : new Outcome(g.winner, false, "banners", "log.wins"); }
    public int banners(Fake g, String s) { return s.equals("TOP") ? g.topBanners : g.bottomBanners; }
    public int target(Fake g) { return 2; }
    public Map<String, Integer> bannerReasons(Fake g, String s) { return Map.of(); }
    public Map<String, Object> extra(Fake g) { return Map.of(); }
  }

  static int failures;
  static void check(String what, Object got, Object want) {
    boolean ok = Objects.equals(String.valueOf(got), String.valueOf(want));
    System.out.println((ok ? "ok   " : "FAIL ") + what + ": " + got + (ok ? "" : "  (want " + want + ")"));
    if (!ok) failures++;
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> m(Object o, String k) { return (Map<String, Object>) ((Map<String, Object>) o).get(k); }

  public static void main(String[] args) {
    List<String> h = List.of(
      "START",
      "CARD|ATTACK",
      "ROLL|TOP|A,A,B,F|A|ranged",          // 4 dice, hit faces {A}: p = 2/6; expected 1.333; hits 2; 1 flag
      "ROLL|TOP|S,C,A|A,S|melee",           // 3 dice, {A,S}: p = 3/6; expected 1.5; hits 2
      "END",
      "CARD|PROBE",
      "ROLL|BOTTOM|B,B,C|C|ranged",         // 3 dice, {C}: p = 1/6; expected 0.5; hits 1
      "ROLL|BOTTOM|S,F|S|leader-check",     // leader check: counted apart
      "END",
      "WIN|TOP");
    String times = "0\t1000\tL\n1\t61000\tL\n2\t121000\tL\n3\t2121000\tR\nRESUME\n4\t9000000\tL\n5\t9030000\tL\n";
    Map<String, Object> s = Summariser.summarise(new Hooks(), "T1", h, Timeline.parse(times), "g1", Map.of());
    System.out.println(Json.write(s));
    Map<String, Object> top = m(m(s, "dice"), "TOP"), bot = m(m(s, "dice"), "BOTTOM");
    check("TOP dice", top.get("dice"), 7);
    check("TOP hits", top.get("hits"), 4);
    check("TOP expected", top.get("expectedHits"), 2.83);        // 1.333 + 1.5
    check("TOP luck", top.get("luck"), 1.17);
    check("TOP flags", top.get("flagsRolled"), 1);
    check("BOTTOM expected", bot.get("expectedHits"), 0.5);
    check("BOTTOM leader checks", m(bot, "leaderChecks").get("rolled"), 1);
    check("BOTTOM leader hit", m(bot, "leaderChecks").get("leadersHit"), 1);
    check("BOTTOM dice (leader check not counted)", bot.get("dice"), 3);
    check("faces A for TOP", m(top, "faces").get("A"), 3);
    check("winner", m(s, "result").get("winner"), "TOP");
    check("reason", m(s, "result").get("reason"), "banners");
    check("BOTTOM blocks lost", m(m(m(s, "forces"), "BOTTOM"), "lost").get("blocks"), 4);
    check("TOP cards", m(m(m(s, "cards"), "TOP"), "played"), "{ATTACK=1}");
    check("BOTTOM cards", m(m(m(s, "cards"), "BOTTOM"), "played"), "{PROBE=1}");
    Map<String, Object> t = m(s, "time");
    check("elapsed s", t.get("elapsedS"), 9029);
    check("played s (gaps capped at 10 min; RESUME gap left out)", t.get("playedS"), 60 + 60 + 600 + 30);
    check("sessions", t.get("sessions"), 2);
    // abandoned game
    Map<String, Object> ab = Summariser.summarise(new Hooks(), "T1", h.subList(0, 4), null, "g2", Map.of());
    check("abandoned", m(ab, "result").get("outcome"), "abandoned");
    check("no times", m(ab, "time").get("start"), null);
    // merging two clients' timelines takes the earliest time
    Timeline two = Timeline.parse("0\t5000\tL\n1\t9000\tL\n");
    two.add("0\t4000\tR\n1\t9500\tR\n");
    check("merged elapsed", two.summary().get("elapsedS"), 5);
    // a VASSAL log, obfuscated as VASSAL writes it: a state line, actions, an undo (shorter state), more actions
    try {
      java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("ccue-results");
      StringBuilder cmd = new StringBuilder();
      cmd.append("begin_save\u001b").append("TESTS\tT1\t").append(String.join("\u0001", h.subList(0, 3)));
      for (int i = 3; i < 6; i++) cmd.append("\u001bLOG\tTESTA\tTOP\t").append(h.get(i));
      cmd.append("\u001bLOG\tTESTS\tT1\t").append(String.join("\u0001", h.subList(0, 4)));   // undo back to 4 actions
      for (int i = 4; i < h.size(); i++) cmd.append("\u001bLOG\tTESTA\tTOP\t").append(h.get(i));
      byte[] plain = cmd.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
      StringBuilder ob = new StringBuilder("!VCSK5a");
      for (byte b : plain) ob.append(String.format("%02x", (b & 0xff) ^ 0x5a));
      java.nio.file.Path vlog = dir.resolve("Game 001.vlog");
      try (java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(java.nio.file.Files.newOutputStream(vlog))) {
        z.putNextEntry(new java.util.zip.ZipEntry("savedGame")); z.write(ob.toString().getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)); z.closeEntry();
      }
      TimelineRecorder rec = new TimelineRecorder(vlog);
      rec.action(0, true); rec.action(1, true); rec.action(1, false); rec.resume(2); rec.action(2, false); rec.seats(0, "TOP", "*");
      GameLog log = GameLog.read(vlog, "TESTS", "TESTA");
      check("vlog history", log.history, h);
      check("vlog undos", log.undos, 1);
      check("vlog scenario", log.scenarioRef, "T1");
      String recorded = new String(java.nio.file.Files.readAllBytes(dir.resolve("Game 001.times")));
      check("recorder lines", recorded.trim().split("\\R").length, 4);   // 0, 1 (repeat ignored), RESUME, 2
      check("seats file", new String(java.nio.file.Files.readAllBytes(dir.resolve("Game 001.seats"))).trim(), "0\tTOP\t*");
      java.nio.file.Path csv = dir.resolve("games.csv");
      Summarise.main(new String[] { Hooks.class.getName(), dir.toString(), "--csv", csv.toString(), "--out", dir.resolve("json").toString() });
      java.util.List<String> rows = java.nio.file.Files.readAllLines(csv);
      check("csv rows", rows.size(), 2);
      check("csv winner and luck", rows.get(1).split(",")[6] + "/" + rows.get(1).split(",")[21], "TOP/1.17");
      java.nio.file.Path plainGame = dir.resolve("plain.game");
      java.nio.file.Files.write(plainGame, ("TESTS\tT1\t" + String.join("\u0001", h)).getBytes(java.nio.charset.StandardCharsets.UTF_8));
      check("plain game file", GameLog.read(plainGame, "TESTS", "TESTA").history.size(), h.size());
      check("json written", java.nio.file.Files.list(dir.resolve("json")).count(), 1);
    } catch (Exception e) { check("vlog test ran", e, null); }
    System.out.println(failures == 0 ? "ALL OK" : failures + " FAILED");
    System.exit(failures == 0 ? 0 : 1);
  }
}
