package ccue.ai;

import ccue.engine.Side;
import java.util.*;

/**
 * Checks the AI framework on a tiny made-up game whose best play is known. Run: java ccue.ai.AiTest (prints ALL OK).
 *
 * <p>The game: a pile of tokens; on its turn a side takes 1 to 3, then rolls a die, and a 6 takes one more token for it.
 * Whoever takes the last token wins. Each side also holds a hidden card (0-9) dealt from a deck: it changes nothing,
 * which is what the no-peeking test needs.
 */
public final class AiTest {
  static final class Act {
    final String type; final int k; final long seed; List<String> note;
    Act(String type, int k, long seed) { this.type = type; this.k = k; this.seed = seed; }
    static Act note(Coaching.Note n) { Act a = new Act("NOTE", 0, 0); a.note = Coaching.args(n); return a; }
    public String toString() { return type + (type.equals("TAKE") ? " " + k : type.equals("NOTE") ? " " + String.join("|", note) : ""); }
  }
  static final class Pile {
    final int start; final long dealSeed; int pile, turn = 1; Side toAct = Side.TOP; boolean rolling; Side winner;
    final int[] card = new int[2]; final List<Integer> deck = new ArrayList<>();
    final List<Act> history = new ArrayList<>(); final List<String> log = new ArrayList<>();
    Pile(int start, long dealSeed) {
      this.start = start; this.dealSeed = dealSeed; pile = start;
      for (int i = 0; i < 10; i++) deck.add(i);
      Collections.shuffle(deck, new Random(dealSeed));
      card[0] = deck.remove(0); card[1] = deck.remove(0);
    }
    Pile copy() {
      Pile c = new Pile(start, dealSeed); c.pile = pile; c.turn = turn; c.toAct = toAct; c.rolling = rolling; c.winner = winner;
      c.card[0] = card[0]; c.card[1] = card[1]; c.deck.clear(); c.deck.addAll(deck); return c;
    }
    boolean over() { return winner != null; }
    void apply(Act a) {
      if (over()) throw new IllegalStateException("over");
      if (a.type.equals("TAKE")) {
        if (rolling || a.k < 1 || a.k > 3 || a.k > pile) throw new IllegalArgumentException("refused " + a);
        pile -= a.k; log.add(toAct + " takes " + a.k + " leaving " + pile);
        if (pile == 0) winner = toAct; else rolling = true;
      } else if (a.type.equals("ROLL")) {
        if (!rolling) throw new IllegalArgumentException("refused " + a);
        int die = 1 + new Random(a.seed).nextInt(6); rolling = false;
        log.add(toAct + " rolls " + die);
        if (die == 6) { pile--; if (pile == 0) winner = toAct; }
        if (!over()) { toAct = toAct.other(); turn++; }
      } else if (!a.type.equals("NOTE")) throw new IllegalArgumentException("refused " + a);
      history.add(a);
    }
  }

  static final class PileRules implements Search<Pile, Act> {
    boolean leak;   // a deliberately peeking sample, to show the no-peeking test can fail
    public Side toAct(Pile g) { return g.over() ? null : g.toAct; }
    public boolean over(Pile g) { return g.over(); }
    public Side winner(Pile g) { return g.winner; }
    public int turn(Pile g) { return g.turn; }
    public int historySize(Pile g) { return g.history.size(); }
    public String decisionKey(Pile g) { return (g.rolling ? "ROLL " : "TAKE ") + g.toAct + " " + g.pile; }
    public String decisionKind(Pile g) { return g.rolling ? "ROLL" : "TAKE"; }
    public void apply(Pile g, Act a) { g.apply(a); }
    public Act random(Pile g, Random r) { return g.rolling ? new Act("ROLL", 0, r.nextLong()) : new Act("TAKE", 1 + r.nextInt(Math.min(3, g.pile)), r.nextLong()); }
    public boolean replaysIdentically(Pile g) { Pile re = new Pile(g.start, g.dealSeed); for (Act a : g.history) re.apply(a); return re.log.equals(g.log); }
    public boolean searchable(Pile g) { return !g.over() && !g.rolling; }
    public List<Candidate<Act>> candidates(Pile g) {
      List<Candidate<Act>> l = new ArrayList<>();
      for (int k = 1; k <= Math.min(3, g.pile); k++) l.add(new Candidate<>(new Act("TAKE", k, 0), "takes " + k, 0));
      return l;
    }
    public Pile sample(Pile g, Side me, Random r) {
      Pile c = g.copy();
      if (leak) return c;
      List<Integer> unseen = new ArrayList<>(c.deck); unseen.add(c.card[me.other().ordinal()]);
      Collections.sort(unseen); Collections.shuffle(unseen, r);
      c.card[me.other().ordinal()] = unseen.remove(0); c.deck.clear(); c.deck.addAll(unseen);
      return c;
    }
    public Act fresh(Act a) { return a; }
    public Bot<Pile, Act> rolloutPolicy(Side s) { return Bot.random(this); }
    public double eval(Pile g, Side me) {
      if (g.over()) return g.winner == me ? 1000 : -1000;
      double v = g.toAct == me.other() && g.pile % 4 == 0 ? 1 : -1;
      return v + 0.01 * ((g.card[me.other().ordinal()] + g.pile) % 3);   // the hidden card nudges ties: harmless only if re-dealt
    }
  }

  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  static Map<Side, Random> rand(long seed) { Map<Side, Random> m = new EnumMap<>(Side.class); m.put(Side.TOP, new Random(seed)); m.put(Side.BOTTOM, new Random(seed * 31 + 7)); return m; }
  static Map<Side, Bot<Pile, Act>> seats(Side botSide, Bot<Pile, Act> bot, Bot<Pile, Act> opp) { Map<Side, Bot<Pile, Act>> m = new EnumMap<>(Side.class); m.put(botSide, bot); m.put(botSide.other(), opp); return m; }

  public static void main(String[] a) {
    PileRules rules = new PileRules();
    Lookahead.Settings set = new Lookahead.Settings();

    // 1. the look-ahead beats random clearly (the die's extra token makes some games unwinnable: about 80%), and every game ends and replays
    Match.Tally t = new Match.Tally();
    for (Side side : Side.values()) for (int i = 0; i < 100; i++) {
      Pile g = new Pile(15 + i % 11, i);
      Lookahead<Pile, Act> la = new Lookahead<>(rules, Bot.random(rules), set);
      t.add(Match.play(rules, g, seats(side, la, Bot.random(rules)), rand(i), 1000, EnumSet.of(side), null), side, "pile " + i);
    }
    System.out.println("  " + t.report("lookahead", "random"));
    check(t.clean() && t.games == 200, "200 games end and replay identically");
    check(t.wins >= 150, "look-ahead beats random (won " + t.wins + " of 200)");
    check(t.fallbackKinds.keySet().equals(Collections.singleton("ROLL")), "fallbacks only where it has no rule (the roll): " + t.fallbackKinds);

    // 2. it takes the known best move: leave a multiple of 4
    Pile p = new Pile(10, 1); Lookahead<Pile, Act> la = new Lookahead<>(rules, Bot.random(rules), set);
    Act best = la.choose(p, new Random(5));
    check(best.k == 2, "from 10 it takes 2 (took " + best + "; " + la.reason() + ")");
    check(la.reason().startsWith("takes 2 [look-ahead"), "it explains the choice: " + la.reason());

    // 3. the same Random gives the same answer, on one thread or two
    set.threads = 2; List<String> two = choicesOf(rules, set, 42); set.threads = 1; List<String> one = choicesOf(rules, set, 42);
    check(one.equals(two) && !one.isEmpty(), "one thread and two give the same game (" + one.size() + " choices)");

    // 4. no peeking: the opponent's real card does not change the choice; a peeking sample would
    int differs = 0, leakDiffers = 0;
    for (int pile = 4; pile <= 24; pile += 4) for (int s = 0; s < 5; s++) {
      for (boolean leak : new boolean[] { false, true }) {
        rules.leak = leak; Set<Integer> picks = new HashSet<>();
        for (int opp = 0; opp < 10; opp++) {
          Pile g = new Pile(pile, 3); if (g.card[0] == opp) continue;
          if (g.card[1] != opp) { int at = g.deck.indexOf(opp); g.deck.set(at, g.card[1]); g.card[1] = opp; }   // the same game with another hidden card
          picks.add(new Lookahead<>(rules, Bot.random(rules), set).choose(g, new Random(100 + s)).k);
        }
        if (picks.size() > 1) { if (leak) leakDiffers++; else differs++; }
      }
    }
    rules.leak = false;
    check(differs == 0, "the opponent's hidden card never changes the choice");
    check(leakDiffers > 0, "a peeking sample would be caught (" + leakDiffers + " positions)");

    // 5. a bot whose answers are refused: the Guard turns the next answer random and the game ends; without it, a stall
    Bot<Pile, Act> bad = Bot.of((g, r) -> new Act("TAKE", 9, 0), "always 9");
    Guard<Pile, Act> guard = new Guard<>(rules, bad);
    Match.Outcome o = Match.play(rules, new Pile(20, 2), seats(Side.TOP, guard, Bot.random(rules)), rand(9), 1000, EnumSet.of(Side.TOP), null);
    check(o.over && guard.refused > 0 && o.fallbacks[0] == guard.refused, "a guarded bot's refused answers become random (" + guard.refused + ") and the game ends");
    Match.Outcome stall = Match.play(rules, new Pile(20, 2), seats(Side.TOP, bad, Bot.random(rules)), rand(9), 1000, EnumSet.of(Side.TOP), null);
    Match.Tally st = new Match.Tally(); st.add(stall, Side.TOP, "bad");
    check(!stall.over && st.stuck == 1 && stall.error.startsWith("stalled"), "an unguarded one is reported as stuck");

    // 6. the watcher sees every answer
    int[] seen = { 0 };
    Match.Outcome w = Match.play(rules, new Pile(12, 4), seats(Side.TOP, Bot.random(rules), Bot.random(rules)), rand(3), 1000, EnumSet.of(Side.TOP), (g, s, act, why) -> seen[0]++);
    check(seen[0] == w.steps, "the watcher sees each of the " + w.steps + " answers");


    // 7. training data: a game against the computer with a comment, read back as rows; position tests
    String key = "pile-game-7"; Pile live = new Pile(19, 7); Lookahead<Pile, Act> cpu = new Lookahead<>(rules, Bot.random(rules), set);
    Random human = new Random(70); int firstCpu = -1;
    while (!live.over()) {
      Act x = live.toAct == Side.TOP ? cpu.choose(live, Coaching.botRandom(key, live.history.size())) : rules.random(live, human);
      if (live.toAct == Side.TOP && firstCpu < 0 && x.type.equals("TAKE")) firstCpu = live.history.size();
      live.apply(x);
      if (firstCpu >= 0 && live.history.size() == firstCpu + 1) live.apply(Act.note(new Coaching.Note(firstCpu, Coaching.Verdict.MISTAKE, "TAKE 1", "leaves 4 | then \u00e9 \"quoted\"")));
    }
    Coaching.Note back = Coaching.parse(Coaching.args(new Coaching.Note(3, Coaching.Verdict.DOUBT, "", "a|b~c \u00e9")));
    check(back != null && back.index == 3 && back.verdict == Coaching.Verdict.DOUBT && back.text.equals("a|b~c \u00e9"), "a comment survives the wire (separators, accents)");
    check(Coaching.botRandom(key, 5).nextLong() == Coaching.botRandom(key, 5).nextLong() && Coaching.botRandom(key, 5).nextLong() != Coaching.botRandom(key, 6).nextLong(), "the computer's Random depends only on the game and the history size");
    final Pile done = live;
    Record<Pile, Act> rec = record(rules, done, key, done.history.size());
    List<TrainingData.Row> rows = TrainingData.rows(rec, s -> new Lookahead<>(rules, Bot.random(rules), set), true);
    long cpuRows = rows.stream().filter(r -> r.by.equals("computer")).count(), cpuSame = rows.stream().filter(r -> r.by.equals("computer") && Boolean.TRUE.equals(r.agrees)).count();
    check(cpuRows > 0 && cpuSame == cpuRows, "every computer choice comes back from the record (" + cpuSame + " of " + cpuRows + ")");
    TrainingData.Row noted = rows.stream().filter(r -> r.note != null).findFirst().orElse(null);
    check(noted != null && noted.index == firstCpu && noted.by.equals("computer") && noted.toJson().contains("\"verdict\":\"MISTAKE\"") && noted.toJson().contains("\\\"quoted\\\""), "the comment lands on the computer's move, and its row is valid JSON text: " + (noted == null ? "none" : noted.toJson()));
    check(rows.stream().anyMatch(r -> r.by.equals("player") && r.agrees != null), "the player's choices are compared with the computer's: " + TrainingData.summary(rows));
    // the comment becomes a case: keep passes, avoid fails, on the computer's own choice
    TrainingData.Row first = rows.stream().filter(r -> r.index == noted.index).findFirst().get();
    Cases.Case keep = new Cases.Case(); keep.id = "pile-1"; keep.rule = Cases.Rule.KEEP; keep.action = first.choice;
    Cases.Case avoid = Cases.parse(Cases.write(keep).replace("rule: keep", "rule: avoid"));
    Record<Pile, Act> upTo = record(rules, done, key, noted.index);
    check(Cases.check(upTo, new Lookahead<>(rules, Bot.random(rules), set), keep).passed, "a keep case passes on the computer's own choice");
    check(!Cases.check(upTo, new Lookahead<>(rules, Bot.random(rules), set), avoid).passed && avoid.rule == Cases.Rule.AVOID && avoid.id.equals("pile-1"), "an avoid case on it fails (and a case file round-trips)");

    // 8. measuring: the interval and verdict; a sampled-search case judged over several samples
    check(Math.abs(Match.Tally.wilson(0.55, 200)[0] - 0.481) < 0.01 && Math.abs(Match.Tally.wilson(0.55, 200)[1] - 0.617) < 0.01, "55% of 200 reads 48-62% (Wilson)");
    Match.Tally even = new Match.Tally(); even.games = 200; even.wins = 110; Match.Tally clear = new Match.Tally(); clear.games = 200; clear.wins = 130;
    check(even.verdict().equals("UNCLEAR") && clear.verdict().equals("BETTER"), "110 of 200 is unclear, 130 of 200 is better");
    Cases.Result multi = Cases.check(upTo, () -> new Lookahead<>(rules, Bot.random(rules), set), keep, 5);
    check(multi.passed && multi.share >= 0.5, "a keep case judged over 5 samples: " + multi);

    // 9. successive halving (budget): beats random, still finds the best move, and replays the same on one thread or two
    Lookahead.Settings sh = new Lookahead.Settings(); sh.budget = 24;
    Match.Tally th = new Match.Tally();
    for (Side side : Side.values()) for (int i = 0; i < 100; i++) {
      Pile g = new Pile(15 + i % 11, i);
      th.add(Match.play(rules, g, seats(side, new Lookahead<>(rules, Bot.random(rules), sh), Bot.random(rules)), rand(i), 1000, EnumSet.of(side), null), side, "pile " + i);
    }
    System.out.println("  " + th.report("halving", "random"));
    check(th.clean() && th.wins >= 150, "halving beats random (won " + th.wins + " of 200)");
    Lookahead<Pile, Act> hl = new Lookahead<>(rules, Bot.random(rules), sh);
    check(hl.choose(new Pile(10, 1), new Random(5)).k == 2, "halving: from 10 it takes 2 (" + hl.reason() + ")");
    sh.threads = 2; List<String> h2 = choicesOf(rules, sh, 42); sh.threads = 1; List<String> h1 = choicesOf(rules, sh, 42);
    check(h1.equals(h2) && !h1.isEmpty(), "halving: one thread and two give the same game");

    // 10. a fitted position score: from self-play, the winning-position feature gets a clear positive weight, the hidden
    // card (which changes nothing) next to none, and held-out games are predicted better than a coin
    Features<Pile> pf = new Features<Pile>() {
      public List<String> names() { return Arrays.asList("winning", "card", "pile"); }
      public double[] of(Pile g, Side me) {
        boolean win = g.toAct == me ? g.pile % 4 != 0 : g.pile % 4 == 0;
        return new double[] { win ? 1 : -1, g.card[me.ordinal()] / 9.0 - 0.5, g.pile / 25.0 };
      }
    };
    Fit.Data data = Fit.selfPlay(rules, i -> new Pile(15 + i % 11, 500 + i), s -> new Lookahead<>(rules, Bot.random(rules), set), pf, 400, 9, 1000);
    Fit.Data[] tt = data.split(0.25); Fit.Model fm = Fit.logistic(tt[0], 1.0); Fit.Check fc = Fit.check(fm, tt[1]);
    System.out.println("  fitted: " + fm.toText().replace("\n", "; ") + " held out: " + fc);
    // compared by effect (weight times the feature's spread: about 1 for winning, 0.32 for the card)
    check(fm.weight("winning") > 0.3 && Math.abs(fm.weight("card")) * 0.32 < fm.weight("winning") / 4, "the fit weighs the winning position, not the hidden card");
    check(fc.logLoss < 0.65 && fc.accuracy > 0.6, "held-out games predicted better than a coin (" + fc + ")");
    check(Fit.Model.parse(fm.toText()).weight("winning") == Double.parseDouble(String.format(Locale.ROOT, "%.6f", fm.weight("winning"))), "a model round-trips as text");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }


  /** The pile game's record: replayed from its start with the first n actions. */
  static Record<Pile, Act> record(PileRules rules, Pile g, String key, int n) {
    List<Act> acts = new ArrayList<>(g.history.subList(0, n));
    return new Record<Pile, Act>() {
      public Pile fresh() { return new Pile(g.start, g.dealSeed); }
      public List<Act> actions() { return acts; }
      public String encode(Act a) { return a.toString(); }
      public Coaching.Note note(Act a) { return a.type.equals("NOTE") ? Coaching.parse(a.note) : null; }
      public Side computerSide() { return Side.TOP; }
      public String gameKey() { return key; }
      public Side toAct(Pile p) { return rules.toAct(p); }
      public boolean over(Pile p) { return rules.over(p); }
      public Side winner(Pile p) { return rules.winner(p); }
      public int turn(Pile p) { return rules.turn(p); }
      public int historySize(Pile p) { return rules.historySize(p); }
      public String decisionKey(Pile p) { return rules.decisionKey(p); }
      public String decisionKind(Pile p) { return rules.decisionKind(p); }
      public void apply(Pile p, Act a) { rules.apply(p, a); }
      public Act random(Pile p, Random r) { return rules.random(p, r); }
    };
  }

  static List<String> choicesOf(PileRules rules, Lookahead.Settings set, long seed) {
    Pile g = new Pile(23, seed); Lookahead<Pile, Act> la = new Lookahead<>(rules, Bot.random(rules), set);
    Map<Side, Random> r = rand(seed); List<String> out = new ArrayList<>();
    Match.play(rules, g, seats(Side.TOP, la, la), r, 1000, EnumSet.allOf(Side.class), (gg, s, act, why) -> out.add(act + " / " + why));
    return out;
  }
}
