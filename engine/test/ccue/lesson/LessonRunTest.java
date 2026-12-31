package ccue.lesson;

import ccue.engine.LessonDice;
import java.util.*;

/** Core lessons on a toy game: steps, practice, Back and Next, undo, the try, translations. Prints ALL OK. */
public final class LessonRunTest {
  /** A toy game: a token on a line; the side to play moves it (STEP|k, k 1-3) and ENDs its turn. */
  static final class Toy {
    int pos, turn; final List<String> hist = new ArrayList<>(); final Random dice;
    Toy(Random dice) { this.dice = dice; }
    void apply(String a) {
      if (a.startsWith("STEP|")) { int k = Integer.parseInt(a.substring(5)); if (k < 1 || k > 3) throw new IllegalArgumentException("no"); pos += turn == 0 ? k : -k; }
      else if (a.equals("ROLL")) pos += 1 + dice.nextInt(6);
      else if (a.equals("END")) turn = 1 - turn;
      else throw new IllegalArgumentException("unknown " + a);
      hist.add(a);
    }
  }
  static final class Run extends LessonRun<Toy, String> {
    Run(Lesson l) { super(l); begin(); }
    @Override protected Toy fresh(LessonDice d) { return new Toy(d); }
    @Override protected void startIds(Toy g, Map<String, Integer> into) { into.put("0,0", 7); }
    @Override protected String decode(String a) { return a; }
    @Override protected String core(String a) { return a; }
    @Override protected void play(Toy g, String a) { g.apply(a); }
    @Override protected int historySize(Toy g) { return g.hist.size(); }
    @Override protected boolean playerAsked(Toy g) { return g.turn == 0 && g.pos < 20; }
    @Override protected boolean othersAsked(Toy g) { return g.turn == 1 && g.pos < 20; }
    @Override protected boolean over(Toy g) { return g.pos >= 20; }
    @Override protected Object active(Toy g) { return g.turn; }
    @Override protected boolean playerActive(Toy g) { return g.turn == 0; }
    @Override protected String answer(Toy g) { return "END"; }
    @Override protected boolean leftForLesson(Toy g) { return false; }
    @Override protected boolean answersDecision(String p) { return false; }
    @Override protected boolean otherTurnStarts(Toy g) { return g.turn == 1; }
    @Override protected boolean holdsGame(String c, String[] w) {
      switch (w[0]) { case "pos": return game.pos >= Integer.parseInt(w[1]); default: throw new IllegalArgumentException(c); }
    }
    @Override public List<String> candidates() { return Arrays.asList("STEP|1", "STEP|2", "STEP|3", "END"); }
  }
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static final String TEXT = String.join("\n",
      "lesson: t1", "course: rules", "title: Moving", "seed: 3", "dragons: BOTTOM A B", "dragons: TOP C",
      "scenario:", "any", "end",
      "step:", "say: Read this.",
      "step:", "say: Move two.", "do: STEP|2", "done: Good.",
      "step:", "say: Practise.", "free: STEP", "until: pos 6",
      "step:", "say: End your turn.", "do: END",
      "try:", "from: here", "say: Reach ten.", "goal: pos 10", "hint: Move three.", "success: Well done.");

  public static void main(String[] a) {
    Lesson l = Lesson.parse(TEXT);
    check(l.steps.size() == 4 && l.tryIt != null && l.tryIt.hints.size() == 1, "parse");
    check(l.sideLists("dragons").get("TOP").equals(Collections.singletonList("C")) && l.sideLists("dragons").get("BOTTOM").size() == 2, "game lines");
    check(Lesson.matches("STEP|2", "STEP|*") && Lesson.matches("STEP|2", "STEP") && !Lesson.matches("STEP|2", "STEP|3") && Lesson.matches("A|1|2", "A|**"), "matches");
    Lesson x = Lesson.parse("step:\ndo: A x+\ndo: B x3");
    check(x.steps.get(0).lines.get(0).count == -1 && x.steps.get(0).lines.get(1).count == 3, "x+ and xN");

    Run r = new Run(l);
    check(r.step == 0 && r.canNext() && !r.canBack(), "read step");
    // doing what the next step asks while reading moves on to it (#151)
    check(r.act("STEP|2") == LessonRun.Result.STEP_DONE && r.step == 1 && r.game.pos == 2, "early action leads on");
    // the practice step's own action from a done step moves on to it (#199)
    check(r.act("STEP|1") == LessonRun.Result.ACCEPTED && r.step == 2 && r.game.pos == 3, "done step leads into practice");
    check(r.canUndo() && r.undo() && r.game.pos == 2, "undo one action");
    check(r.act("STEP|3") == LessonRun.Result.ACCEPTED && r.act("STEP|1") == LessonRun.Result.STEP_DONE && r.game.pos == 6, "until met");
    check(r.act("STEP|1") != LessonRun.Result.REFUSED && r.game.pos == 7, "practice goes on after until");
    r.next();
    check(r.step == 3 && r.act("STEP|1") == LessonRun.Result.REFUSED && "End your turn.".equals(r.hint), "scripted step refuses others with its text");
    // Back, then Next forward to where the player was (#192)
    r.back();
    check(r.step == 2 && r.game.pos == 2, "back sets the step out as it began");
    check(r.canForward(), "forward offered");
    r.next();
    check(r.step == 3 && r.game.pos == 7, "next goes forward to the step left");
    check(r.act("END") == LessonRun.Result.STEP_DONE, "end turn");
    r.next();
    check(r.inTry() && r.trying && r.game.turn == 0, "try begins, other side answered");
    check("Move three.".equals(r.nextHint()) && r.nextHint() == null, "hints one at a time");
    check(r.act("STEP|3") == LessonRun.Result.TRY_SUCCESS, "goal met");
    check(r.act("STEP|1") == LessonRun.Result.ACCEPTED, "the turn may be finished after the goal");
    r.startTry();
    check(r.game.pos == 7 && r.tries == 2, "try again from where the steps left it");
    check(r.act("END") == LessonRun.Result.TRY_OVER, "try over when the turn passes");
    r.restartLesson();
    check(r.step == 0 && r.game.pos == 0, "restart");

    // the module course: signals and early signals
    Lesson m = Lesson.parse("lesson: m1\nwhere: module\nstep:\nsay: Open it.\nwait: window:Browser\nstep:\nsay: Click.\nwait: click:Start\ntry:\ngoal: seen click:Go");
    Run mr = new Run(m);
    check(mr.game == null && !mr.stepDone, "module step waits");
    check(mr.signal("click:Start") == LessonRun.Result.REFUSED, "an early signal");
    check(mr.signal("window:Browser") == LessonRun.Result.STEP_DONE, "wait met");
    mr.next();
    check(mr.stepDone, "the early signal counts in the next step");
    mr.next();
    check(mr.inTry() && mr.signal("click:Go") == LessonRun.Result.TRY_SUCCESS, "seen goal");

    // translations: only the lines read change
    String en = "lesson: t2\ntitle: Moving\nstep:\nsay: Move two.\ndo: STEP|2\n";
    String tr = LessonText.lineKey("Moving") + ": Bewegen\n" + LessonText.lineKey("Move two.") + ": Zwei.\n";
    Lesson de = Lesson.parse(LessonText.overlay(en, tr));
    check("Bewegen".equals(de.title) && "Zwei.".equals(de.steps.get(0).say) && de.steps.get(0).lines.get(0).alternatives.get(0).equals("STEP|2"), "overlay");
    Map<String, String> files = new HashMap<>();
    files.put("g/lessons/index.txt", "# c\nt2\n"); files.put("g/lessons/t2.txt", en); files.put("g/lessons/t2_de.txt", tr);
    LessonText lt = new LessonText("g/lessons", files::get);
    check(lt.library().size() == 1 && "Moving".equals(lt.library().get(0).title), "library English");
    lt.language = "de";
    check("Bewegen".equals(lt.library().get(0).title), "library German");
    lt.override = n -> n.endsWith("t2.txt") ? "lesson: wrong" : null;
    check("Bewegen".equals(lt.lesson("t2").title), "an override that is not the lesson falls back");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
