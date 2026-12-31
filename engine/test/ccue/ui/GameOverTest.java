package ccue.ui;

import ccue.results.MatchScore;
import ccue.results.SiteResults;
import ccue.results.SiteResultsTest;
import ccue.results.MatchScore.Tie;
import java.awt.Component;
import java.util.*;

/** GameOver: the game-over and Match-over content from a game's figures, the Match option, the words' fallback. Headless. */
public class GameOverTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static class H implements GameOver.Host {
    MatchScore.Figures f = new MatchScore.Figures();
    Collection<String> options = new ArrayList<>();
    EnumSet<Tie> ties = EnumSet.allOf(Tie.class);
    boolean canStart = true; String restarted; int exits; String end;
    @Override public String endLine() { return end; }
    boolean pages; String page; double[] d0, d1; int[] siteFig; int deficit = -1; GameOver.Finish fin; String bot; String p1 = "Varrobot";
    @Override public boolean sitePages() { return pages; }
    @Override public String scenarioPage() { return page; }
    @Override public double[] dieChances(int s) { return s == 0 ? d0 : d1; }
    @Override public int[] siteFigures() { return siteFig; }
    @Override public int worstDeficit(int s) { return deficit; }
    @Override public GameOver.Finish finish() { return fin; }
    @Override public String botName() { return bot; }
    @Override public java.time.LocalDate endDate() { return java.time.LocalDate.of(2026, 11, 23); }
    @Override public String gameKey() { return "game-a"; }
    Map<String, String> words = new HashMap<>();
    @Override public String text(String key, Object... args) { return words.get(key); }
    @Override public Component owner() { return null; }
    @Override public String sideName(int s) { return s == 0 ? "Yorkist" : "Lancastrian"; }
    @Override public String player(int s) { return s == 0 ? "Mark" : p1; }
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

  /** Top/Bottom Army tags, the Log result button's states, luck share, the lead-in (Mark, 30 Dec 2026). */
  static void logResult() {
    H h = new H(); h.f = fig(6, 3, 0, 0); h.options = new ArrayList<>();
    GameOver go = new GameOver(h);
    EndDialog.Model m = GameOver.overModel(go);
    check(!m.columns()[0].contains("Top Army") && m.columnTip(0) == null, "no site pages: no tags");
    check(!m.sub().contains("clear win") && !m.sub().contains("decisive"), "nothing given: no lead-in: " + m.sub());
    for (EndDialog.Button b : m.buttons()) check(!b.text.startsWith("Log result"), "no site pages: no Log result button");
    h.pages = true; h.page = null;
    go.startSiteCheck();
    m = GameOver.overModel(go);
    check(m.columns()[0].contains("↑ Top Army") && m.columns()[1].contains("↓ Bottom Army"), "tags");
    check(m.columnTip(1).equals("The Lancastrian are orientated from the bottom edge on commandsandcolors.net."), "tag hover: " + m.columnTip(1));
    EndDialog.Button log = logBtn(m);
    check(log != null && !log.enabled && log.tip.contains("no page on commandsandcolors.net"), "no scenario page: greyed");
    List<EndDialog.Button> bs = m.buttons(); check(bs.get(bs.size() - 3).text.startsWith("Log result") && bs.size() == 5, "Log result just before Save and exit");
    h.page = "https://example.invalid/x.html";
    go.siteDone(null); log = logBtn(GameOver.overModel(go));
    check(!log.enabled && log.tip.contains("can't be reached"), "offline: greyed");
    go.siteDone(SiteResults.parse(SiteResultsTest.PAGE)); log = logBtn(GameOver.overModel(go));
    check(log.enabled && log.tip.contains("Varrobot") == false, "not logged: live");
    h.bot = "Varrobot"; log = logBtn(GameOver.overModel(go));
    check(log.tip.endsWith("Your opponent was Varrobot: tick Solo."), "bot hover: " + log.tip);
    h.bot = null; h.p1 = "Mark"; log = logBtn(GameOver.overModel(go));
    check(log.tip.contains("You played both sides: tick Solo and choose Both sides (Solo)."), "both sides hover");
    h.p1 = "Parry"; h.f = fig(8, 4, 0, 0);
    go.siteDone(SiteResults.parse(SiteResultsTest.PAGE)); log = logBtn(GameOver.overModel(go));
    check(!log.enabled && log.tip.contains("RiverWanderer (8) vs Parry (4)"), "already logged: greyed, names the row: " + log.tip);
    // luck share row and lead-in
    h.f = fig(6, 5, 0, 0); h.f.hits[0] = 4; h.f.hits[1] = 0;
    h.d0 = new double[] { 0.5, 0.5, 0.5, 0.5 }; h.d1 = new double[] { 0.5, 0.5, 0.5, 0.5 };
    go.siteDone(null);
    m = GameOver.overModel(go);
    EndDialog.Row share = m.rows().get(3);
    check(share.label.equals("Luck better than this share of games") && share.a.equals("97%") && share.b.equals("3%"), "luck share row: " + share.label + " " + share.a + " " + share.b);
    String sub = m.sub();
    check(sub.contains("(97% against 3%)") && sub.contains("Lancastrian") == false || sub.contains("97% against 3%"), "big luck line: " + sub);
    check(sub.contains("It went to the last banner.") || sub.contains("It could not have been closer."), "close: " + sub);
    check(sub.equals(GameOver.overModel(go).sub()), "same game, same words");
    h.f.hits[0] = 2; h.f.hits[1] = 2; check(GameOver.overModel(go).sub().matches("(?s).*(Luck was even|Neither side could blame|fair to both).*"), "even luck");
    h.siteFig = new int[] { 35, 24, 11 };   // Top Army 69%
    check(GameOver.overModel(go).sub().matches("(?s).*(As expected|favourites came through).*69% of the 35 games.*"), "favoured side: " + GameOver.overModel(go).sub());
    h.f.winner = 1; h.f.banners[0] = 2; h.f.banners[1] = 6;
    check(GameOver.overModel(go).sub().matches("(?s).*(An upset|Against the run).*Yorkist have won 69%.*"), "upset");
    check(GameOver.overModel(go).sub().matches("(?s).*(A clear win|A decisive victory).*"), "clear win");
    h.deficit = 3; check(GameOver.overModel(go).sub().contains("recovered from 3 banners behind"), "comeback without the score: " + GameOver.overModel(go).sub());
    // how the last banner came, and the deciding attack
    GameOver.Finish f = new GameOver.Finish(GameOver.Finish.Kind.PICKED_OFF);
    f.unit = "a Yorkist Mounted Knights unit"; f.attackers = "Lancastrian Longbowmen"; f.chance = 1.0 / 3;
    h.fin = f; sub = GameOver.overModel(go).sub();
    check(sub.contains("a Yorkist Mounted Knights unit") && sub.contains("one chance in 3") && !sub.contains("about"), "picked off by a lucky potshot: " + sub);
    f.chance = 5.0 / 16; check(GameOver.overModel(go).sub().contains("about one chance in 3"), "about one chance in 3");
    f.chance = 0.9; check(GameOver.overModel(go).sub().matches("(?s).*(overwhelming attack|no escaping it): Lancastrian Longbowmen.*"), "overwhelming");
    f.chance = 0.6; check(GameOver.overModel(go).sub().contains("It fell to Lancastrian Longbowmen."), "plain attack");
    // Mark, 31 Dec 2026, on "It fell to a British Light Infantry unit in melee.": "what fell?"
    GameOver.Finish ot = new GameOver.Finish(GameOver.Finish.Kind.OTHER); ot.unit = "a French Foot Artillery unit"; ot.attackers = "a British Light Infantry unit in melee"; ot.chance = 0.6; h.fin = ot;
    sub = GameOver.overModel(go).sub();
    check(sub.matches("(?s).*(The last to fall was|The last loss was) a French Foot Artillery unit\\. It fell to a British Light Infantry unit in melee\\..*"), "plain last attack names what fell: " + sub);
    GameOver.Finish st = new GameOver.Finish(GameOver.Finish.Kind.STORM); st.banners = 3; st.unit = "a French Foot Artillery unit"; st.attackers = "a British Light Infantry unit in melee"; st.chance = 0.6; h.fin = st;
    sub = GameOver.overModel(go).sub(); check(sub.contains("a French Foot Artillery unit.") && sub.indexOf("Foot Artillery") < sub.indexOf("It fell to"), "storm names what fell before it: " + sub);
    GameOver.Finish nu = new GameOver.Finish(GameOver.Finish.Kind.OTHER); nu.attackers = "a British Light Infantry unit in melee"; nu.chance = 0.2; h.fin = nu;
    sub = GameOver.overModel(go).sub(); check(sub.contains("The last blow came from a British Light Infantry unit in melee.") && !sub.contains("fell to") && !sub.contains("potshot"), "nothing named: no \"it\": " + sub);
    GameOver.Finish o = new GameOver.Finish(GameOver.Finish.Kind.OBJECTIVE); o.place = "the bridge"; o.attackers = "x"; h.fin = o;
    sub = GameOver.overModel(go).sub(); check(sub.contains("the bridge") && !sub.contains("fell to x"), "objective: no attack line: " + sub);
    // a Match's window has no Log result button
    EndDialog.Model mm = GameOver.matchModel(go, fig(6, 3, 0, 0), fig(4, 6, 0, 0), "Mark", "Lars");
    for (EndDialog.Button b : mm.buttons()) check(!b.text.startsWith("Log result"), "Match window: no Log result");
  }
  static EndDialog.Button logBtn(EndDialog.Model m) { for (EndDialog.Button b : m.buttons()) if (b.text.startsWith("Log result")) return b; return null; }

  /** Total banners, then blocks lost, by default; the others offered; a Match begun before keeps its order and defaults. */
  static void tieBreaks() {
    check(MatchScore.STANDARD.equals(EnumSet.of(Tie.BLOCKS)) && Tie.BLOCKS.standard() && !Tie.LUCK.standard() && !Tie.LEADERS.standard() && !Tie.OBJECTIVES.standard(), "blocks lost is the only one on by default");
    // level on banners; A lost fewer Leaders, B fewer blocks
    MatchScore.Figures g1 = fig(5, 5, 0, 2), g2 = fig(5, 5, 0, 0);
    g1.blocksLost[0] = 20; g1.blocksLost[1] = 15; g2.blocksLost[0] = 18; g2.blocksLost[1] = 18;
    H h = new H(); h.ties = EnumSet.copyOf(MatchScore.STANDARD); h.f = g1;
    h.options = new ArrayList<>(Collections.singleton(MatchScore.option("1a2bz", 2, g1)));
    GameOver go = new GameOver(h);
    EndDialog.Model m = GameOver.matchModel(go, g1, g2, "Mark", "Lars");
    check(m.heading().equals("Lars wins the Match") && m.sub().endsWith("decided by tie-break 1. Blocks lost: fewer wins."), "standard: blocks decide: " + m.heading() + " / " + m.sub());
    String[] want = { "Match tie-break 1. Blocks lost: fewer wins", "Match tie-break 2. Dice luck", "Match tie-break 3. Objective banners", "Match tie-break 4. Leaders lost" };
    for (int i = 0; i < 4; i++) check(m.rows().get(3 + i).label.startsWith(want[i]) && m.rows().get(3 + i).tick == (i == 0), "row " + i + ": " + m.rows().get(3 + i).label);
    h.ties = EnumSet.allOf(Tie.class);
    check(GameOver.matchModel(go, g1, g2, "Mark", "Lars").heading().equals("Lars wins the Match"), "all ticked: blocks still come first");
    // total banners always decide before any tie-break
    MatchScore.Figures w = fig(6, 5, 0, 2); w.blocksLost[0] = 40;
    m = GameOver.matchModel(go, w, g2, "Mark", "Lars");
    check(m.heading().equals("Mark wins the Match") && !m.sub().contains("tie-break"), "banners in all come first");
    // a Match begun before v0.189.0: Leaders before blocks, and what the player never chose still on
    H o = new H() { @Override public boolean tieBefore(Tie t) { return true; } };
    o.ties = EnumSet.copyOf(MatchScore.STANDARD); o.f = g1;
    o.options = new ArrayList<>(Collections.singleton(MatchScore.option("1a2b", 2, g1)));
    m = GameOver.matchModel(new GameOver(o), g1, g2, "Mark", "Lars");
    check(m.heading().equals("Mark wins the Match") && m.sub().contains("tie-break 3. Leaders lost"), "begun before: decided as then: " + m.sub());
    check(m.rows().get(3).label.contains("1. Dice luck") && m.rows().get(6).label.contains("4. Blocks lost") && m.rows().get(3).tick, "begun before: the order of then");
    m.ticked(3, true); check(o.ties.contains(Tie.LUCK), "a tick reaches the right tie-break");
    o.options = new ArrayList<>(Collections.singleton("MATCH:1a2b:1"));
    check(new GameOver(o).nextMatchOption("zz", g1).startsWith("MATCH:1a2b:2:"), "game 1 of an old Match: its return game stays an old Match");
    check(MatchScore.begunBefore("1a2b") && !MatchScore.begunBefore("1a2bz") && !MatchScore.begunBefore(MatchScore.newId("1a2b", new MatchScore.Rule(MatchScore.STANDARD, false))), "ids");
    // a game's own words, with or without a number of their own
    GameOver.Words fr = (k, a) -> k.equals("ui.flow.tieName") ? "Départage du match " + a[0] : "4. Blocs perdus : le moins gagne";
    check(GameOver.tieLabel(fr, Tie.BLOCKS, false).equals("Départage du match 1. Blocs perdus : le moins gagne"), "label: " + GameOver.tieLabel(fr, Tie.BLOCKS, false));
  }

  /** The tie-breaks of the player who starts the Match, for both players; any but the standard told before the start
   *  (Mark, 30 Dec 2026: "tie break settings apply to both but any variations should be clear to players before the start"). */
  static void sharedTies() {
    for (int i = 0; i < 32; i++) {   // every choice survives the id
      EnumSet<Tie> e = EnumSet.noneOf(Tie.class); for (Tie t : Tie.values()) if ((i >> t.ordinal() & 1) == 1) e.add(t);
      MatchScore.Rule x = new MatchScore.Rule(e, i >= 16), y = MatchScore.Rule.of(MatchScore.newId("1a2b", x));
      Object[] back = MatchScore.parse(Collections.singleton(MatchScore.option(MatchScore.newId("1a2b", x), 2, fig(1, 2, 0, 0))));
      check(x.equals(y) && y.ties.equals(e) && y.guard == (i >= 16 && e.contains(Tie.LEADERS)) && x.equals(MatchScore.Rule.of((String) back[0])), "rule " + i + " " + x.code());
    }
    check(MatchScore.Rule.of("1a2bz") == null && MatchScore.Rule.of("1a2b") == null && MatchScore.Rule.of(null) == null, "no rule in an older id");
    // A lost fewer Leaders, B fewer blocks; Mark starts the Match with Leaders only, Lars has the standard
    MatchScore.Figures g1 = fig(5, 5, 0, 2), g2 = fig(5, 5, 0, 0);
    g1.blocksLost[0] = 20; g1.blocksLost[1] = 15; g2.blocksLost[0] = 18; g2.blocksLost[1] = 18;
    H a = new H(), b = new H(); a.f = b.f = g1; a.ties = EnumSet.of(Tie.LEADERS); b.ties = EnumSet.copyOf(MatchScore.STANDARD);
    GameOver ga = new GameOver(a), gb = new GameOver(b);
    check(GameOver.overModel(ga).note().contains("uses your own tie-breaks for both players") && GameOver.overModel(ga).note().contains("Leaders lost"), "the starter sees it by the button: " + GameOver.overModel(ga).note());
    check(GameOver.overModel(gb).note() == null, "standard: nothing to say");
    String tag = ga.matchTag();
    check(tag.equals("~tC"), "tag " + tag);
    String q = gb.askMatch("Agree?", "abc-x3" + tag);
    check(q.startsWith("Agree?\n\n") && q.contains("Leaders lost: fewer wins"), "the question says so: " + q);
    for (String line : q.split("\n")) check(line.length() <= 91, "wrapped: " + line);
    check(gb.askMatch("Agree?", "abc-x3").equals("Agree?") && gb.askMatch("Agree?", "abc-x3~tB").equals("Agree?"), "older module or standard: the plain question");
    gb.askMatch("Agree?", "abc-x3" + tag);
    a.ties = EnumSet.allOf(Tie.class);   // changed after asking: what was agreed stands
    String opt = ga.nextMatchOption("1a2b", g1);
    check(opt.startsWith("MATCH:1a2btCz:2:"), "option " + opt);
    a.options = b.options = Collections.singleton(opt); a.f = b.f = g2;
    H c = new H() { @Override public int turns() { return 1; } }; c.options = a.options; c.f = g2;
    H b1 = new H() { @Override public int turns() { return 1; } }; b1.options = a.options; b1.f = g2; GameOver gc = new GameOver(c);
    String n = gc.matchBegins();
    check(n != null && n.contains("Leaders lost") && gc.matchBegins() == null, "turn-based opponent: told once at the start");
    GameOver gb1 = new GameOver(b1); gb1.askMatch("Agree?", "x~tC"); check(gb1.matchBegins() == null, "agreed to it: not told again");
    check(new GameOver(b).matchBegins() == null, "not later in the game");
    for (GameOver g : new GameOver[] { ga, gb }) {
      EndDialog.Model m = GameOver.matchModel(g, g1, g2, "Mark", "Lars");
      check(m.heading().equals("Mark wins the Match") && m.rows().size() == 4 && m.rows().get(3).tick == null && m.rows().get(3).decided, "the same result for both: " + m.heading());
      check(m.note().contains("the same for both players"), "note " + m.note());
    }
    // the asked player's module sets it out (a Guest asked)
    GameOver gs = new GameOver(b); b.options = new ArrayList<>(); gs.askMatch("Agree?", "x~tBL");
    check(gs.nextMatchOption("9", g1).startsWith("MATCH:9tBLz:2:"), "set out with the asker's tie-breaks");
    // none at all: a level Match is drawn, and both are told
    b.ties = EnumSet.noneOf(Tie.class);
    check(GameOver.overModel(new GameOver(b)).note().contains("the Match is drawn"), "none");
  }

  public static void main(String[] a) {
    H h = new H(); h.f = fig(6, 3, 0, 1);
    GameOver go = new GameOver(h);
    EndDialog.Model m = GameOver.overModel(go);
    check(m.heading().equals("Yorkist wins"), "heading from the game: " + m.heading());
    check(m.title().equals("Game over"), "English fallback");
    check(m.sub().contains("Turns: 9. Actions: 368."), "length line: " + m.sub());
    h.end = "Yorkist wins"; check(!GameOver.overModel(go).sub().contains("Yorkist wins"), "an end line equal to the heading is not repeated");
    h.end = "Yorkist wins!"; check(!GameOver.overModel(go).sub().contains("Yorkist wins"), "nor with a mark after it");
    h.end = "Yorkist reach 6 Victory Banners"; check(GameOver.overModel(go).sub().startsWith("Yorkist reach"), "another end line is shown");
    h.end = null;
    check(m.rows().size() == 5 && m.rows().get(0).label.equals("Victory Banners (6 to win)") && m.rows().get(0).a.equals("6"), "core rows");
    check(m.rows().get(4).label.equals("Leaders lost") && m.rows().get(1).label.equals("Blocks lost"), "no Guard: Leaders lost");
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
    String opt = go.nextMatchOption("abc", h.f);
    check(opt.startsWith(MatchScore.OPTION + "abctBLOCz:2:"), "return game carries game 1: " + opt);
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
    h.options = new ArrayList<>(Collections.singleton("MATCH:abcz:2:" + g1.encode()));   // from here a Match whose tie-breaks were not fixed: this player's ticks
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
    h.ties = EnumSet.copyOf(MatchScore.STANDARD);
    check(go.nextMatchOption("def", h.f).equals(MatchScore.OPTION + "deftBz:1"), "after the Match: game 1 of a new one");
    tieBreaks();
    sharedTies();
    // once per game
    check(go.gameEnded("k1") && !go.gameEnded("k1") && go.gameEnded("k2"), "gameEnded once per game");
    check(GameOver.EN.get("ui.flow.btn.close").equals("Close"), "EN table");
    // Tip moved with EndDialog
    check(Tip.wrap("short").equals("short") && Tip.wrap("a b c d e f g h i j k l m n o p q r s t u v w x y z aa bb cc dd ee ff").contains("<br>"), "Tip.wrap");
    logResult();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
