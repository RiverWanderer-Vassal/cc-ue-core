package ccue.vassal;
// The 12 Days window does not hold the module up (Mark, 24 Dec 2026): show() returns at once, the window is modeless,
// a second show() brings the same window forward, a window opened after it (About) is in front of it and usable, and
// AlphaAccess.closeDays() closes it. Needs a display (xvfb-run). Prints ALL OK.
import javax.swing.*; import java.awt.*; import java.io.File; import java.nio.file.Files;
public class AlphaDaysModelessTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  static java.util.List<JDialog> days() {
    java.util.List<JDialog> l = new java.util.ArrayList<>();
    for (Window w : Window.getWindows()) if (w.isShowing() && w instanceof JDialog && ((JDialog) w).getTitle() != null && ((JDialog) w).getTitle().contains("12")) l.add((JDialog) w);
    return l;
  }
  public static void main(String[] a) throws Exception {
    File dir = Files.createTempDirectory("adm").toFile();
    java.util.Map<String,String> prefs = new java.util.HashMap<>();
    AlphaDays d = new AlphaDays("CCNue", dir, new AlphaContent(prefs::get, prefs::put));
    AlphaAccess.DaysHost h = new AlphaAccess.DaysHost() {
      public String title() { return "12 Days of C&C Napoleonics on Vassal"; } public Image banner() { return null; }
      public String scenarioName(String c) { return c; } public void openCourse() {} public void play(String c) {} };
    JFrame[] f = new JFrame[1]; boolean[] returned = new boolean[1];
    SwingUtilities.invokeAndWait(() -> {
      f[0] = new JFrame("Player window"); JMenuBar mb = new JMenuBar(); mb.add(new JMenu("Help")); f[0].setJMenuBar(mb);
      f[0].setSize(1200, 900); f[0].setVisible(true);
      new AlphaDaysWindow("CCNue", f[0], null, d, h, null).show(); returned[0] = true;
    });
    check(returned[0], "show() returns while the window shows (not modal)");
    Thread.sleep(500);
    java.util.List<JDialog> w = days();
    check(w.size() == 1, "one 12 Days window showing (" + w.size() + ")");
    check(w.size() == 1 && w.get(0).getModalityType() == Dialog.ModalityType.MODELESS, "the window is modeless");
    SwingUtilities.invokeAndWait(() -> new AlphaDaysWindow("CCNue", f[0], null, d, h, null).show());
    Thread.sleep(300);
    check(days().size() == 1, "the menu again: still one window");
    // About, as the menu opens it: modal, owned by the player window; with the 12 Days window modeless it is not blocked
    JDialog[] about = new JDialog[1];
    SwingUtilities.invokeLater(() -> { about[0] = new JDialog(f[0], "About", Dialog.ModalityType.APPLICATION_MODAL); JButton ok = new JButton("OK"); ok.addActionListener(e -> about[0].dispose()); about[0].add(ok); about[0].setSize(300, 200); about[0].setLocationRelativeTo(f[0]); about[0].setVisible(true); });
    Thread.sleep(800);
    check(about[0] != null && about[0].isShowing(), "About opens while the 12 Days window shows");
    check(about[0] != null && about[0].isFocused(), "About has the focus (in front, buttons usable)");
    SwingUtilities.invokeAndWait(() -> ((JButton) about[0].getContentPane().getComponent(0)).doClick());
    Thread.sleep(300);
    check(!about[0].isShowing(), "About's button closes it");
    check(days().size() == 1, "the 12 Days window is still there after About");
    SwingUtilities.invokeAndWait(AlphaAccess::closeDays);
    Thread.sleep(300);
    check(days().isEmpty(), "closeDays() closes it (a battle comes on screen)");
    SwingUtilities.invokeAndWait(() -> new AlphaDaysWindow("CCNue", f[0], null, d, h, null).show());
    Thread.sleep(300);
    check(days().size() == 1, "it opens again after being closed");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
