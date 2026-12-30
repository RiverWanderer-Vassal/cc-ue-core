package ccue.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import ccue.setup.Profile;
import ccue.setup.QuickSetupGame;

/** FirstRun (one window at a time), StartHere.starters (first battles by rule, Start here ends in the battle) and Quick
 *  setup's words for a module without lessons. Prints ALL OK. */
public class FirstRunTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    // one at a time: a step opens only after the one before called next
    List<String> log = new ArrayList<>();
    Runnable[] pending = new Runnable[1];
    CountDownLatch end = new CountDownLatch(1);
    FirstRun fr = new FirstRun()
        .step("look", next -> { log.add("open look"); pending[0] = next; })
        .step("nothing", next -> { log.add("open nothing"); next.run(); next.run(); })   // nothing to show; reports twice
        .step("setup", next -> { log.add("open setup"); pending[0] = next; })
        .step("end", next -> { log.add("open end"); end.countDown(); next.run(); });
    fr.run();
    Thread.sleep(200);
    check(log.equals(Arrays.asList("open look")), "only the first step is open: " + log);
    SwingUtilities.invokeAndWait(() -> pending[0].run());
    Thread.sleep(200);
    check(log.equals(Arrays.asList("open look", "open nothing", "open setup")), "next steps after look closed: " + log);
    SwingUtilities.invokeAndWait(() -> pending[0].run());
    check(end.await(2, TimeUnit.SECONDS), "last step opened");
    Thread.sleep(100);
    check(fr.ran().equals(Arrays.asList("look", "nothing", "setup", "end")) && fr.current() == null, "ran in order, then none: " + fr.ran());

    // first battles by rule
    List<StartHere.Candidate> all = Arrays.asList(
        new StartHere.Candidate("T01", "Tournament round", true, true, true, 10, 0.0),
        new StartHere.Candidate("X01", "Needs the Crusades box", true, false, false, 10, 0.0),
        new StartHere.Candidate("H01", "Two-player only", false, false, true, 10, 0.0),
        new StartHere.Candidate("B03", "Big even", true, false, true, 40, 0.05),
        new StartHere.Candidate("B02", "Small even", true, false, true, 20, 0.02),
        new StartHere.Candidate("B01", "Small lopsided", true, false, true, 18, 0.6),
        new StartHere.Candidate("B04", "Named first", true, false, true, 50, 0.4));
    List<String> codes = new ArrayList<>();
    for (StartHere.Starter s : StartHere.starters(all, Arrays.asList("B04", "T01"), 3)) codes.add(s.code);
    check(codes.equals(Arrays.asList("B04", "B02", "B03")), "named starter first (a tournament round never), then most even, smallest: " + codes);
    codes.clear();
    for (StartHere.Starter s : StartHere.starters(all, null, 10)) codes.add(s.code);
    check(codes.equals(Arrays.asList("B02", "B03", "B04", "B01")), "all allowed, by rule: " + codes);

    // Start here ends in the battle when the game gives start
    StartHere.Host h = new StartHere.Host();
    check(h.start == null, "start unset by default (play is used)");

    // Quick setup: no promise of lessons in a module without them
    QuickSetupGame noLessons = new QuickSetupGame() {
      public Profile current() { return new Profile(); }
      public void apply(Profile p) { }
      public boolean hasLessons() { return false; }
    };
    QuickSetupGame withLessons = new QuickSetupGame() {
      public Profile current() { return new Profile(); }
      public void apply(Profile p) { }
    };
    String[] got = new String[4];
    SwingUtilities.invokeAndWait(() -> {
      QuickSetup q1 = new QuickSetup(noLessons, null, null), q2 = new QuickSetup(withLessons, null, null);
      got[0] = q1.t("setup.experience.NEW.text"); got[1] = q2.t("setup.experience.NEW.text");
      got[2] = q1.t("setup.boxes.note"); got[3] = q2.t("setup.boxes.note");
    });
    check(!got[0].toLowerCase().contains("lesson") && got[0].contains("Start here"), "no lessons: " + got[0]);
    check(got[1].contains("lesson"), "with lessons unchanged: " + got[1]);
    check(!got[2].toLowerCase().contains("lesson") && got[3].contains("Lessons"), "boxes note: " + got[2]);

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
