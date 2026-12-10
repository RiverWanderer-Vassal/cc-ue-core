/**
 * Opens a legacy-module log in VASSAL and steps every entry, as a player stepping through it would (ccue.vlog's check;
 * docs/legacy-logs.md). It loads the module, opens the log, steps it to the end, then prints the steps, any errors, each
 * map's piece count and screenshots (<shots>-mid.png at step <mid>, <shots>-end.png); look in the VASSAL home's errorLog
 * for ERROR (none expected). Dialogs are logged and dismissed; the only one expected is "End of Logfile".
 *
 * Needs VASSAL 3.8 and a display (xvfb-run). In a fresh VASSAL home, set the module's preferences first so no wizard
 * waits for input: in prefs/V_Global welcomeWizard=false; in the module's prefs file SecretName=<any> (a password).
 *   javac -cp "$V/*" -d out tools/vlog/StepCheck.java
 *   HOME=<home> xvfb-run -a -s "-screen 0 1600x1000x24" java -Duser.home=<home> -cp "out:$V/*" StepCheck <module .vmod> <log .vlog> <mid> <shots>
 */
import java.awt.*; import java.io.File; import java.lang.reflect.*; import javax.swing.*; import VASSAL.build.GameModule; import VASSAL.build.module.*; import VASSAL.counters.*;
public class StepCheck {
  static JButton button(Container c, String t) { for (Component x : c.getComponents()) { if (x instanceof JButton && t.equals(((JButton) x).getText())) return (JButton) x; if (x instanceof Container) { JButton b = button((Container) x, t); if (b != null) return b; } } return null; }
  static void shot(String f) throws Exception { Runtime.getRuntime().exec(new String[] { "import", "-window", "root", f }).waitFor(); }
  static void closeDialogs() throws Exception { SwingUtilities.invokeLater(() -> { for (Window w : Window.getWindows()) if (w.isVisible() && w instanceof JDialog) { JDialog d = (JDialog) w; System.out.println("dialog: " + d.getTitle()); if (d.getTitle() != null && d.getTitle().contains("Welcome")) { d.setVisible(false); continue; } for (String t : new String[] { "Finish", "OK", "Close", "No", "Cancel" }) { JButton c = button(d.getContentPane(), t); if (c != null) { c.doClick(); break; } } } }); }
  static void collect(Container c, StringBuilder sb) { for (Component x : c.getComponents()) { if (x instanceof JLabel) sb.append(((JLabel) x).getText()).append(' '); if (x instanceof javax.swing.text.JTextComponent) sb.append(((javax.swing.text.JTextComponent) x).getText()).append(' '); if (x instanceof Container) collect((Container) x, sb); } }
  public static void main(String[] a) throws Exception {
    new Thread(() -> { try { VASSAL.launch.Player.main(new String[] { "--standalone", "--load", a[0] }); } catch (Throwable e) { e.printStackTrace(); } }).start();
    for (int i = 0; i < 240 && GameModule.getGameModule() == null; i++) Thread.sleep(500);
    for (int i = 0; i < 12; i++) { Thread.sleep(1000); closeDialogs(); }
    System.out.flush(); System.out.println("module loaded: " + GameModule.getGameModule().getGameName() + " " + GameModule.getGameModule().getGameVersion());
    SwingUtilities.invokeLater(() -> GameModule.getGameModule().getGameState().loadGameInForeground(new File(a[1])));
    for (int i = 0; i < 20; i++) { Thread.sleep(1000); closeDialogs(); }
    Thread watcher = new Thread(() -> { int k = 0; while (true) { try { Thread.sleep(4000);
        for (Window w : Window.getWindows()) if (w.isVisible() && w instanceof JDialog && ((JDialog) w).isModal()) {
          StringBuilder txt = new StringBuilder(); collect(((JDialog) w).getContentPane(), txt);
          System.out.println("MODAL " + ((JDialog) w).getTitle() + " :: " + txt.toString().replace('\n', ' ').substring(0, Math.min(400, txt.length()))); System.out.flush();
          shot(a[3] + "-modal" + (k++) + ".png");
          closeDialogs(); } } catch (Exception e) { } } });
    watcher.setDaemon(true); watcher.start();
    BasicLogger lg = GameModule.getGameModule().getBasicLogger();
    Method step = BasicLogger.class.getDeclaredMethod("step"); step.setAccessible(true);
    Field ni = BasicLogger.class.getDeclaredField("nextInput"); ni.setAccessible(true); Field li = BasicLogger.class.getDeclaredField("logInput"); li.setAccessible(true);
    System.out.println("log entries to step: " + ((java.util.List<?>) li.get(lg)).size());
    int n = 0, errs = 0, stopAt = Integer.parseInt(a[2]);
    while (lg.hasMoreCommands()) {
      final int k = n; final Throwable[] t = { null };
      SwingUtilities.invokeAndWait(() -> { try { step.invoke(lg); } catch (Throwable e) { t[0] = e; } });
      if (t[0] != null) { errs++; if (errs < 10) { System.out.println("step " + k + ": " + t[0]); (t[0].getCause() != null ? t[0].getCause() : t[0]).printStackTrace(System.out); } }
      n++; if (n == stopAt) { Thread.sleep(3000); closeDialogs(); shot(a[3] + "-mid.png"); }
      if (n % 50 == 0) { System.out.println("progress " + n); System.out.flush(); }
    }
    Thread.sleep(3000); closeDialogs();
    System.out.println("stepped " + n + ", errors " + errs + "; Draw Deck_numPieces " + GameModule.getGameModule().getProperty("Draw Deck_numPieces") + ", Discard Pile_numPieces " + GameModule.getGameModule().getProperty("Discard Pile_numPieces"));
    for (VASSAL.build.module.Map m : VASSAL.build.module.Map.getMapList()) { int c = 0; for (GamePiece p : m.getAllPieces()) c += p instanceof Stack ? ((Stack) p).getPieceCount() : 1; System.out.println("  map " + m.getMapName() + ": " + c + " pieces"); }
    shot(a[3] + "-end.png");
    System.exit(0);
  }
}
