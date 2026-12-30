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
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
