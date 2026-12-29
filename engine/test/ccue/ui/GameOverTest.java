package ccue.ui;

import ccue.results.MatchScore;
import ccue.results.MatchScore.Tie;
import java.awt.Component;
import java.util.*;

/** GameOver: the game-over and Match-over content from a game's figures, the Match option, the words' fallback. Headless. */
public class GameOverTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static final class H implements GameOver.Host {
    MatchScore.Figures f = new MatchScore.Figures();
    Collection<String> options = new ArrayList<>();
    EnumSet<Tie> ties = EnumSet.allOf(Tie.class);
    boolean canStart = true; String restarted; int exits; String end;
    @Override public String endLine() { return end; }
    Map<String, String> words = new HashMap<>();
    @Override public String text(String key, Object... args) { return words.get(key); }
    @Override public Component owner() { return null; }
    @Override public String sideName(int s) { return s == 0 ? "Yorkist" : "Lancastrian"; }
    @Override public String player(int s) { return s == 0 ? "Mark" : "Varrobot"; }
    @Override public String winsLine(int s) { return sideName(s) + " wins"; }
    @Override public int turns() { return 9; }
    @Override public int actions() { return 368; }
    @Override public MatchScore.Figures figures() { return f; }
    @Override public int bannersNeeded() { return 6; }
    @Override public Collection<String> options() { return options; }
    @Override public boolean canStart() { return canStart; }
    @Override public void restart(boolean swap, boolean asMatch) { restarted = swap + "/" + asMatch; }
    @Override public void saveAndExit() { exits++; }
    @Override public boolean tie(Tie t) { return ties.contains(t); }
    @Override public void setTie(Tie t, boolean on) { if (on) ties.add(t); else ties.remove(t); }
  }

  static MatchScore.Figures fig(int b0, int b1, int lead0, int lead1) {
    MatchScore.Figures f = new MatchScore.Figures();
    f.banners[0] = b0; f.banners[1] = b1; f.leaders[0] = lead0; f.leaders[1] = lead1;
    f.winner = b0 > b1 ? 0 : b1 > b0 ? 1 : -1;
    return f;
  }

  public static void main(String[] a) {
    H h = new H(); h.f = fig(6, 3, 0, 1);
    GameOver go = new GameOver(h);
    EndDialog.Model m = GameOver.overModel(go);
    check(m.heading().equals("Yorkist wins"), "heading from the game: " + m.heading());
    check(m.title().equals("Game over"), "English fallback");
    check(m.sub().contains("Turns: 9. Actions: 368."), "length line: " + m.sub());
    h.end = "Yorkist wins"; check(!GameOver.overModel(go).sub().contains("Yorkist wins"), "an end line equal to the heading is not repeated");
    h.end = "Yorkist reach 6 Victory Banners"; check(GameOver.overModel(go).sub().startsWith("Yorkist reach"), "another end line is shown");
    h.end = null;
    check(m.rows().size() == 5 && m.rows().get(0).label.equals("Victory Banners (6 to win)") && m.rows().get(0).a.equals("6"), "core rows");
    check(m.rows().get(3).label.equals("Leaders lost"), "no Guard: Leaders lost");
    check(m.columns()[0].contains("Yorkist") && m.columns()[0].contains("Mark"), "column names side and player");
    check(m.winnerColumn() == 0, "winner column");
    List<EndDialog.Button> b = m.buttons();
    check(b.size() == 4 && b.get(1).primary, "four buttons, Swap sides (Match) the main one outside a Match");
    b.get(0).run.run(); check("false/false".equals(h.restarted), "Play again");
    b.get(1).run.run(); check("true/true".equals(h.restarted), "Swap sides starts the return game");
    b.get(2).run.run(); check(h.exits == 1, "Save and exit");
    h.canStart = false; check(GameOver.overModel(go).buttons().size() == 2, "Guest: Save and exit and Close only"); h.canStart = true;
    h.words.put("ui.flow.over.title", "Partie terminée");
    check(GameOver.overModel(go).title().equals("Partie terminée"), "game's translation wins");

    // a Match: game 1 then the return game
    String opt = GameOver.nextMatchOption(h.options, "abc", h.f);
    check(opt.startsWith(MatchScore.OPTION + "abc:2:"), "return game carries game 1: " + opt);
    h.options = new ArrayList<>(Collections.singleton(opt));
    // game 2: player A (Mark, side 0 in game 1) is side 1 now; the sides' banners 4 - 3 to side 0
    h.f = fig(4, 3, 2, 0);
    m = GameOver.overModel(go);
    check(m.sub().contains("Game 2 of a Match"), "game 2 line");
    check(m.buttons().get(1).text.equals("Match result…"), "Match result button");
    MatchScore.Figures g1 = (MatchScore.Figures) MatchScore.parse(h.options)[2];
    EndDialog.Model mm = GameOver.matchModel(go, g1, h.f, "Mark", "Lars");
    // A: 6 + 3 = 9, B: 3 + 4 = 7
    check(mm.heading().equals("Mark wins the Match"), "Match winner: " + mm.heading());
    check(mm.rows().get(2).a.equals("9") && mm.rows().get(2).b.equals("7"), "totals");
    check(mm.rows().size() == 3 + Tie.values().length, "a row per tie-break");
    // level on banners: Leaders decide (A lost 0 + 0, B lost 1 + 2)
    MatchScore.Figures l1 = fig(5, 5, 0, 1), l2 = fig(5, 5, 2, 0);
    h.ties = EnumSet.of(Tie.LEADERS);
    mm = GameOver.matchModel(go, l1, l2, "Mark", "Lars");
    check(mm.heading().equals("Mark wins the Match") && mm.sub().contains("tie-break"), "tie-break decides: " + mm.sub());
    check(mm.sub().contains("Leaders lost: fewer wins") && !mm.sub().contains("Guard"), "no Guard: the deciding tie-break is Leaders only: " + mm.sub());
    mm.ticked(3 + Tie.LEADERS.ordinal(), false);
    check(!h.tie(Tie.LEADERS), "untick keeps the preference");
    mm = GameOver.matchModel(go, l1, l2, "Mark", "Lars");
    check(mm.heading().equals("The Match is drawn"), "nothing ticked: drawn");
    check(GameOver.matchModel(go, l1, l2, null, null).columns()[0].contains("Player 1"), "unnamed players");
    // after game 2: a new Match starts at game 1
    check(GameOver.nextMatchOption(h.options, "def", h.f).equals(MatchScore.OPTION + "def:1"), "after the Match: game 1 of a new one");
    // once per game
    check(go.gameEnded("k1") && !go.gameEnded("k1") && go.gameEnded("k2"), "gameEnded once per game");
    check(GameOver.EN.get("ui.flow.btn.close").equals("Close"), "EN table");
    // Tip moved with EndDialog
    check(Tip.wrap("short").equals("short") && Tip.wrap("a b c d e f g h i j k l m n o p q r s t u v w x y z aa bb cc dd ee ff").contains("<br>"), "Tip.wrap");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
