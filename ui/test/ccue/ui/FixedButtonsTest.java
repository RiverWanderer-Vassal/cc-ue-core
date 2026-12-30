package ccue.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;

public class FixedButtonsTest {
  static int fails;
  static void check(boolean ok, String what) { if (ok) System.out.println("ok   " + what); else { fails++; System.out.println("FAIL " + what); } }
  static JButton b(String t, PromptKit.Role r) { return PromptKit.button(t, r, null, () -> { }); }

  /** A tour of n pages, as the games' tours: Back from page 2, Next to the last but one, Start game / End tour throughout. */
  static List<Runnable> tour(FixedButtons fb, int n, boolean left) {
    List<Runnable> steps = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      final int step = i;
      steps.add(() -> {
        fb.begin("tour", left).place("back", "‹ Back").place("next", "Next ›").place("end", "Start game", "End tour");
        if (step > 0) fb.put("back", b("‹ Back", PromptKit.Role.DECLINE));
        if (step < n - 1) fb.put("next", b("Next ›", PromptKit.Role.GO));
        fb.put("end", b(step == n - 1 ? "Start game" : "End tour", step == n - 1 ? PromptKit.Role.GO : PromptKit.Role.DECLINE));
        fb.done();
      });
    }
    return steps;
  }

  public static void main(String[] a) {
    FixedButtons fb = new FixedButtons();
    List<String> m = FixedButtons.moved(fb, 900, tour(fb, 5, false));
    check(m.isEmpty(), "a five-page tour: no button moves " + m);
    check(fb.places().size() == 3, "three places on the last page (Next greyed, not gone)");
    JButton next = null; for (java.awt.Component c : fb.getComponents()) if (c.getName() != null && c.getName().equals("fixed:next")) next = (JButton) c;
    check(next != null && !next.isEnabled() && "Next ›".equals(next.getText()), "Next stays in place, greyed, on the last page");
    FixedButtons lf = new FixedButtons();
    check(FixedButtons.moved(lf, 900, tour(lf, 4, true)).isEmpty(), "left-handed: no button moves");
    // the old way (each step's buttons in a row from the right end): Back slid into Next's place on the last page
    javax.swing.JPanel flow = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
    flow.setSize(900, 40);
    flow.add(b("‹ Back", PromptKit.Role.DECLINE)); flow.add(b("Next ›", PromptKit.Role.GO)); flow.add(b("End tour", PromptKit.Role.DECLINE)); flow.doLayout();
    int nextX = flow.getComponent(1).getX();
    flow.removeAll(); flow.add(b("‹ Back", PromptKit.Role.DECLINE)); flow.add(b("Start game", PromptKit.Role.GO)); flow.doLayout();
    check(Math.abs(flow.getComponent(0).getX() - nextX) < 40, "(the fault it mends: a flowing row puts Back where Next was)");
    // a new dialogue lays out afresh; a label wider than any named still keeps its place for the rest of the dialogue
    fb.begin("retreat", false).place("stay", "Stay").place("go", "Retreat").put("go", b("Retreat", PromptKit.Role.GO)).done();
    check(fb.places().keySet().toString().equals("[stay, go]"), "a new dialogue has its own places");
    // a run of questions whose labels change (Neptune 0.0.68: "Ignore 2 flags" -> "Ignore 1 flag")
    FixedButtons q = new FixedButtons(); FixedButtons.clearDrift();
    List<Runnable> run = new java.util.ArrayList<>();
    String[][] stepsQ = { { "Ignore 2 flags", "Ignore 1 flag", "Retreat" }, { "Ignore 1 flag", "Retreat" }, { "Retreat" } };
    for (String[] st : stepsQ) run.add(() -> {
      List<JButton> bs = new java.util.ArrayList<>();
      for (String l : st) bs.add(b(l, l.startsWith("Ignore") ? PromptKit.Role.OPTIONAL : PromptKit.Role.GO));
      q.begin("IGNORE_FLAGS", false); q.reserve("OPTIONAL 1", "Ignore 1 flag", "Ignore 2 flags", "Ignore 3 flags"); q.reserve("OPTIONAL 2", "Ignore 1 flag", "Ignore 2 flags", "Ignore 3 flags");
      q.answers("IGNORE_FLAGS", false, bs, FixedButtons.byRole()).done();
    });
    List<String> mq = FixedButtons.moved(q, 900, run);
    check(mq.isEmpty(), "a run of flag questions, counts 2 -> 1 -> 0: no button moves " + mq);
    check(FixedButtons.drift().isEmpty(), "the watch saw no move " + FixedButtons.drift());
    check(q.places().keySet().toString().equals("[OPTIONAL 2, OPTIONAL 1, GO 1]"), "in the order the game gave " + q.places().keySet());
    // without labels named ahead, the old fault shows: a key made of the labels starts a new dialogue each step
    FixedButtons old = new FixedButtons(); List<Runnable> oldRun = new java.util.ArrayList<>();
    String[][] stepsO = { { "Ignore 2 flags", "Retreat" }, { "Ignore 1 flag", "Retreat" }, { "Ignore 2 flags", "Ignore 1 flag", "Retreat" } };
    for (String[] st : stepsO) oldRun.add(() -> { old.begin(String.join("|", st), false); for (int i = 0; i < st.length; i++) old.place("a" + i, st[i]); for (int i = 0; i < st.length; i++) old.put("a" + i, b(st[i], PromptKit.Role.GO)); old.done(); });
    check(!FixedButtons.moved(old, 900, oldRun).isEmpty(), "(the fault it mends: a dialogue named by its labels moves its buttons)");
    // a place first met part way through joins at the far side; nothing else moves
    FixedButtons j = new FixedButtons(); FixedButtons.clearDrift(); List<Runnable> jr = new java.util.ArrayList<>();
    jr.add(() -> j.answers("RESPOND", false, java.util.Arrays.asList(b("Not now", PromptKit.Role.DECLINE), b("Battle back", PromptKit.Role.GO))).done());
    jr.add(() -> j.answers("RESPOND", false, java.util.Arrays.asList(b("Play card", PromptKit.Role.OPTIONAL), b("Not now", PromptKit.Role.DECLINE), b("Battle back", PromptKit.Role.GO))).done());
    List<String> mj = FixedButtons.moved(j, 900, jr);
    check(mj.size() == 1 && mj.get(0).contains("Play card appeared"), "a new answer appears at the far side only " + mj);
    check(FixedButtons.drift().isEmpty(), "and the others did not move " + FixedButtons.drift());
    // a label wider than its place grows it: the watch reports the far neighbour moving
    FixedButtons g = new FixedButtons(); FixedButtons.clearDrift();
    g.answers("ADV", false, java.util.Arrays.asList(b("No", PromptKit.Role.DECLINE), b("Go", PromptKit.Role.GO)), FixedButtons.byRole()).done();
    g.answers("ADV", false, java.util.Arrays.asList(b("No", PromptKit.Role.DECLINE), b("Take the ground and more", PromptKit.Role.GO)), FixedButtons.byRole()).done();
    check(FixedButtons.drift().size() >= 1, "a place that grows is caught by the watch " + FixedButtons.drift());
    // Ancients' way (default): places by the label without counts; "Ignore (2)" -> "Ignore (1)" keeps its place
    FixedButtons c = new FixedButtons(); FixedButtons.clearDrift(); List<Runnable> cr = new java.util.ArrayList<>();
    String[][] stepsC = { { "Ignore 2", "Hold", "Retreat" }, { "Ignore 1", "Retreat" }, { "Ignore 12", "Hold", "Retreat" } };
    for (String[] st : stepsC) cr.add(() -> { List<JButton> bs = new java.util.ArrayList<>(); for (String l : st) bs.add(b(l, PromptKit.Role.GO)); c.answers("FLAGS", false, bs).done(); });
    List<String> mc = FixedButtons.moved(c, 900, cr);
    check(mc.isEmpty() && FixedButtons.drift().isEmpty(), "countless places: counts change, two figures fit, Hold greyed then back: nothing moves " + mc + FixedButtons.drift());
    check(c.places().keySet().toString().equals("[Ignore #, Hold, Retreat]"), "keyed without counts " + c.places().keySet());
    // Neptune 0.0.68: Finish movement turns from Costly ("!") to Go with a tick; its place must not grow
    FixedButtons f = new FixedButtons(); FixedButtons.clearDrift();
    JButton fin = b("Finish movement (3 can still move)", PromptKit.Role.COSTLY);
    f.answers("MOVE", false, java.util.Arrays.asList(b("Back", PromptKit.Role.DECLINE), fin)).done();
    JButton fin2 = b("Finish movement", PromptKit.Role.GO); PromptKit.setRole(fin2, PromptKit.Role.GO, true);
    f.answers("MOVE", false, java.util.Arrays.asList(b("Back", PromptKit.Role.DECLINE), fin2), x -> PromptKit.text(x).startsWith("Finish") ? "finish" : "back").done();
    // same run, explicit ids from the start
    FixedButtons f2 = new FixedButtons(); FixedButtons.clearDrift();
    java.util.function.Function<JButton, String> ids = x -> PromptKit.text(x).startsWith("Finish") ? "finish" : "back";
    f2.answers("MOVE", false, java.util.Arrays.asList(b("Back", PromptKit.Role.DECLINE), b("Finish movement (3 can still move)", PromptKit.Role.COSTLY)), ids).done();
    JButton g2 = b("Finish movement", PromptKit.Role.GO); PromptKit.setRole(g2, PromptKit.Role.GO, true);
    f2.answers("MOVE", false, java.util.Arrays.asList(b("Back", PromptKit.Role.DECLINE), g2), ids).done();
    JButton g3 = b("Finish movement (1 can still move)", PromptKit.Role.COSTLY);
    f2.answers("MOVE", false, java.util.Arrays.asList(b("Back", PromptKit.Role.DECLINE), g3), ids).done();
    check(FixedButtons.drift().isEmpty(), "Finish movement Costly -> Go with a tick -> Costly: nothing moves " + FixedButtons.drift());
    // the bubble beside the unit keeps its side and size for the run
    ChoiceBubble.Held held = new ChoiceBubble.Held();
    java.awt.Rectangle r1 = held.place(new java.awt.Dimension(200, 40), 600, 300, 30, java.util.Collections.emptyList(), 1000, 700);
    java.awt.Rectangle r2 = held.place(new java.awt.Dimension(150, 40), 600, 300, 30, java.util.Collections.emptyList(), 1000, 700);
    check(r1.equals(r2), "the bubble keeps its place and size while the run lasts " + r1 + " " + r2);
    java.awt.Rectangle r3 = held.place(new java.awt.Dimension(200, 40), 600, 300, 30, java.util.Collections.singletonList(new java.awt.geom.Point2D.Double(660, 300)), 1000, 700);
    check(r3.x == r1.x, "even when the right side becomes crowded (it keeps the side)");
    held.end();
    java.awt.Rectangle r4 = held.place(new java.awt.Dimension(200, 40), 600, 300, 30, java.util.Collections.singletonList(new java.awt.geom.Point2D.Double(660, 300)), 1000, 700);
    check(r4.x < 600, "a new run chooses afresh (left, clear of the unit)");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
