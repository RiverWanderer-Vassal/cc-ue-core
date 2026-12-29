package ccue.ui;

import java.util.*;
import javax.swing.*;

/** The First battle path: suggested step, gold frame, window, hints. Needs a display (xvfb-run). */
public final class StartHereTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    check(StartHere.suggested(false, false, false) == 1 && StartHere.suggested(false, false, true) == 2 && StartHere.suggested(true, false, false) == 2
        && StartHere.suggested(true, true, false) == 3, "step N of 3");
    { StartHere.Host h = new StartHere.Host();
      check(StartHere.steps(h) == 3 && StartHere.suggested(h) == 1, "three steps, rules first");
      h.rulesStep = false; check(StartHere.steps(h) == 2 && StartHere.suggested(h) == 1, "no rules lessons: the module course is step 1");
      h.moduleDone = true; check(StartHere.suggested(h) == 2, "then the battle, step 2");
      h.moduleStep = false; h.moduleDone = false; check(StartHere.steps(h) == 1 && StartHere.suggested(h) == 1, "battle alone");
      h.rulesStep = true; check(StartHere.steps(h) == 2 && StartHere.suggested(h) == 1, "rules then battle");
      h.rulesDone = true; check(StartHere.suggested(h) == 2, "battle after the rules");
    }
    SwingUtilities.invokeAndWait(() -> {   // battle alone: no course buttons
      StartHere.Host h = new StartHere.Host(); h.rulesStep = false; h.moduleStep = false;
      h.starters = List.of(new StartHere.Starter("B002", "<html>x</html>"));
      JDialog d = StartHere.show(null, h);
      check(find(d.getContentPane(), "first.play.B002") != null && StartHere.findButton(d.getContentPane(), "ui.first.startRules") == null
          && StartHere.findButton(d.getContentPane(), "ui.first.startModule") == null, "battle step alone");
      d.dispose(); StartHere.open = null;
    });
    SwingUtilities.invokeAndWait(() -> {
      JPanel page = new JPanel(), row = new JPanel(); page.add(row); JButton sh = new JButton("Start here"); row.add(sh);
      StartHere.goldFrame(page, "Start here"); StartHere.goldFrame(page, "Start here");
      check("first.gold".equals(sh.getParent().getName()) && row.getComponentCount() == 1, "gold frame once");
      JFrame owner = new JFrame("game"); owner.setSize(800, 600); owner.setVisible(true);
      StartHere.Host h = new StartHere.Host(); List<String> played = new ArrayList<>();
      h.starters = List.of(new StartHere.Starter("B001", "<html>Rolica</html>")); h.play = played::add; h.rulesDone = true;
      JDialog d = StartHere.show(owner, h);
      check(d.isShowing() && StartHere.show(owner, h) == d, "one window at a time");
      JButton b = find(d.getContentPane(), "first.play.B001");
      check(b != null, "starter button"); b.doClick();
      check(played.equals(List.of("B001")) && !d.isDisplayable(), "play closes the window first");
      String[] txt = { "Play a card" }; boolean[] over = { false }, told = { false }, closed = { false };
      StartHere.Hints hs = new StartHere.Hints(owner, (k, x) -> k, () -> txt[0], () -> over[0], () -> told[0] = true, () -> { }, null, () -> closed[0] = true);
      hs.start();
      check(hs.win.isShowing(), "hints shown");
      over[0] = true; hs.follow(); check(told[0], "game over told");
      txt[0] = null; hs.follow(); check(!hs.win.isDisplayable() && closed[0], "closes when the game goes");
      owner.dispose();
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails > 0 ? 1 : 0);
  }
  static JButton find(java.awt.Container c, String name) {
    for (java.awt.Component k : c.getComponents()) { if (k instanceof JButton && name.equals(k.getName())) return (JButton) k; if (k instanceof java.awt.Container) { JButton f = find((java.awt.Container) k, name); if (f != null) return f; } }
    return null;
  }
}
