package ccue.ui;

import ccue.setup.Profile;
import ccue.setup.QuickSetupGame;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;

/**
 * The Quick setup window (needs a display: xvfb-run): every page in turn, an answer chosen in tour blue, the other names
 * behind their button, the summary listing only what changes, Apply handing the profile to the game, Skip changing
 * nothing, the Guest's pages, and the window inside the 1440x875 benchmark at a steady size.
 * Run: xvfb-run -a java -cp <out> ccue.ui.QuickSetupTest [screenshot-prefix] (prints ALL OK).
 */
public class QuickSetupTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }
  static void idle() throws Exception { for (int i = 0; i < 4; i++) SwingUtilities.invokeAndWait(() -> { }); }
  static void click(QuickSetup q, String name) throws Exception {
    SwingUtilities.invokeAndWait(() -> { Component c = QuickSetup.named(q, name); check(c != null, "found " + name); if (c instanceof AbstractButton) ((AbstractButton) c).doClick(); });
  }
  static class Game implements QuickSetupGame {
    Profile now = new Profile(), applied; int applies; boolean guest, labels = true;
    public Profile current() { return now; }
    public void apply(Profile p) { applied = p.copy(); applies++; check(SwingUtilities.isEventDispatchThread(), "apply on the event thread"); }
    public boolean offers(Profile.Units u) { return labels || u != Profile.Units.LABELS; }
    public boolean offersOpponent() { return !guest; }
    public boolean offersKeyMoments() { return true; }
    public boolean offers(Profile.SoloMode m) { return !guest; }
    public boolean offersScreen() { return !guest; }
    boolean earlier;
    public String earlierModule(Profile.Earlier e) { return !earlier ? null : e == Profile.Earlier.RULES_FREE ? "the v4 module" : "the v5 module"; }
  }

  public static void main(String[] a) throws Exception {
    String shots = a.length > 0 ? a[0] : null;
    Strings s = (k, x) -> k;   // no game text: English
    Game g = new Game(); Profile[] got = { null }; boolean[] called = { false };
    JDialog[] d = new JDialog[1];
    BufferedImage pic = new BufferedImage(900, 506, BufferedImage.TYPE_INT_RGB);
    { Graphics2D pg = pic.createGraphics(); pg.setPaint(new GradientPaint(0, 0, new Color(90, 70, 40), 900, 506, new Color(30, 50, 90))); pg.fillRect(0, 0, 900, 506); pg.setColor(new Color(0xe8c870)); pg.setFont(pg.getFont().deriveFont(Font.BOLD, 40f)); pg.drawString("Commands & Colors", 260, 270); pg.dispose(); }
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, g, s, null, pic, p -> { called[0] = true; got[0] = p; }));
    idle();
    QuickSetup q = (QuickSetup) d[0].getContentPane();
    Dimension size = d[0].getSize();
    check(size.width <= 720 && size.height <= 875 && size.height > 400, "inside the popup width and the benchmark: " + size);
    check(q.pageName().equals("welcome"), "opens on the welcome page");
    if (shots != null) shot(d[0], shots + "-welcome.png");
    // Unavailable buttons readable (Mark, 1 Dec 2026): Back on the first page is dimmed, never setEnabled(false), and does nothing
    check(q.back.isEnabled() && FrontDoor.suppressed(q.back) && FrontDoor.SUPPRESSED_TEXT.equals(q.back.getForeground()), "Back readable but unavailable on the first page");
    click(q, "setup.back"); idle();
    check(q.pageName().equals("welcome"), "a click on the unavailable Back does nothing");
    List<String> seen = new ArrayList<>();
    click(q, "setup.next"); idle(); seen.add(q.pageName());
    check(!FrontDoor.suppressed(q.back) && q.back.isFocusable() && !FrontDoor.SUPPRESSED_TEXT.equals(q.back.getForeground()), "Back available again on the second page");
    check(q.pageName().equals("me"), "then who are you");
    click(q, "setup.back"); idle(); check(q.pageName().equals("welcome"), "Back works once available"); click(q, "setup.next"); idle();
    check(FrontDoor.suppressed(q.back) == false, "Back stays available after a round trip");
    check(QuickSetup.named(q, "setup.field.bgg") == null, "other names hidden until asked");
    click(q, "setup.me.more"); idle();
    check(QuickSetup.named(q, "setup.field.bgg") != null, "other names shown");
    check(QuickSetup.named(q, "setup.field.discord") == null, "no Discord name field: sign-in knows it (v0.90.0)");
    check(((JTextField) QuickSetup.named(q, "setup.field.displayName")).isEditable(), "name editable when not signed in");
    SwingUtilities.invokeAndWait(() -> { ((JTextField) QuickSetup.named(q, "setup.field.bgg")).setText("river"); ((JTextField) QuickSetup.named(q, "setup.field.displayName")).setText("Mark B"); });
    if (shots != null) shot(d[0], shots + "-me.png");
    click(q, "setup.next"); idle();
    check(q.pageName().equals("experience"), "experience: " + q.pageName());
    click(q, "setup.next"); idle();
    check(q.pageName().equals("style"), "play style: " + q.pageName());
    click(q, "setup.next"); idle();
    check(q.pageName().equals("automation"), "automation");
    check(QuickSetup.named(q, "setup.automation.MANUAL") == null, "no Manual answer");
    check(QuickSetup.chosen((JButton) QuickSetup.named(q, "setup.automation.STANDARD")), "Standard chosen at first");
    click(q, "setup.automation.FULL"); idle();
    check(QuickSetup.chosen((JButton) QuickSetup.named(q, "setup.automation.FULL")) && !QuickSetup.chosen((JButton) QuickSetup.named(q, "setup.automation.STANDARD")), "one answer chosen");
    check(((JButton) QuickSetup.named(q, "setup.automation.FULL")).getBackground().equals(QuickSetup.CHOSEN), "chosen drawn in blue");
    if (shots != null) shot(d[0], shots + "-automation.png");
    click(q, "setup.next"); idle(); click(q, "setup.next"); idle();
    check(q.pageName().equals("show"), "show");
    click(q, "setup.sound.KEY_MOMENTS"); idle();
    while (!q.pageName().equals("screen")) { click(q, "setup.next"); idle(); }
    check(QuickSetup.chosen((JButton) QuickSetup.named(q, "setup.screen.LAPTOP")), "laptop chosen at first");
    click(q, "setup.screen.DESKTOP"); idle();
    if (shots != null) shot(d[0], shots + "-screen.png");
    check(d[0].getSize().equals(size), "the window keeps its size on the screen page: " + d[0].getSize());
    while (!q.pageName().equals("opponent")) { click(q, "setup.next"); idle(); }
    check(!QuickSetup.named(q, "setup.solo").isVisible(), "solo systems hidden until Myself is chosen");
    click(q, "setup.opponent.SOLO"); idle();
    check(QuickSetup.named(q, "setup.solo").isVisible() && ((JRadioButton) QuickSetup.named(q, "setup.solo.NORMAL")).isSelected(), "solo systems shown, Normal chosen");
    click(q, "setup.solo.CDG"); idle();
    if (shots != null) shot(d[0], shots + "-solo.png");
    check(d[0].getSize().equals(size), "the window keeps its size with the solo row: " + d[0].getSize());
    while (!q.pageName().equals("summary")) { click(q, "setup.next"); idle(); }
    check(d[0].getSize().equals(size), "the window keeps its size: " + d[0].getSize());
    check(QuickSetup.named(q, "setup.summary.automation") != null && QuickSetup.named(q, "setup.summary.help") == null, "summary lists only what changes");
    if (shots != null) shot(d[0], shots + "-summary.png");
    click(q, "setup.next"); idle();
    check(g.applies == 1 && g.applied.automation == Profile.Automation.FULL && g.applied.sound == Profile.Sound.KEY_MOMENTS && g.applied.bgg.equals("river") && g.applied.soloMode == Profile.SoloMode.CDG && g.applied.opponent == Profile.Opponent.SOLO && g.applied.displayName.equals("Mark B"), "Apply gives the game the answers: " + g.applied);
    check(called[0] && got[0] != null && !d[0].isDisplayable(), "done told, window closed");
    check(got[0].screen == Profile.Screen.DESKTOP, "desktop answered");

    // Signed in with Discord (Mark, 8 Dec 2026): the name shown is the account's, greyed; the player's own is kept
    Game gd = new Game() { public String accountName() { return "Mark B."; } }; gd.now.displayName = "Own name"; Profile[] gotD = { null };
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, gd, s, null, p -> gotD[0] = p));
    idle();
    QuickSetup qd = (QuickSetup) d[0].getContentPane();
    click(qd, "setup.next"); idle();
    JTextField nf = (JTextField) QuickSetup.named(qd, "setup.field.displayName");
    check(nf != null && nf.getText().equals("Mark B.") && !nf.isEditable() && nf.isEnabled(), "signed in: Discord name shown, locked");
    if (shots != null) shot(d[0], shots + "-me-discord.png");
    while (!qd.pageName().equals("summary")) { click(qd, "setup.next"); idle(); }
    check(QuickSetup.named(qd, "setup.summary.displayName") == null, "the locked name is no change");
    click(qd, "setup.next"); idle();
    check(gotD[0] != null && gotD[0].displayName.equals("Own name"), "the player's own name is kept for when they sign out: " + (gotD[0] == null ? null : gotD[0].displayName));

    // Skip: nothing applied, done gets null
    Game g2 = new Game(); g2.guest = true; g2.labels = false; Profile[] got2 = { new Profile() };
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, g2, s, null, p -> got2[0] = p));
    idle();
    QuickSetup q2 = (QuickSetup) d[0].getContentPane();
    check(!q2.pages.contains("opponent"), "the Guest has no opponent page");
    check(!q2.pages.contains("screen"), "no screen page where the game does not offer it");
    while (!q2.pageName().equals("units")) { click(q2, "setup.next"); idle(); }
    check(QuickSetup.named(q2, "setup.units.LABELS") == null, "Labels only where the game has it");
    click(q2, "setup.skip"); idle();
    check(g2.applies == 0 && got2[0] == null, "Skip changes nothing");

    // Play style (Mark, 24 Nov 2026): admin or the board game's pace, rules checked either way
    Game g3 = new Game(); g3.earlier = true; Profile[] got3 = { null };
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, g3, s, null, pic, p -> got3[0] = p));
    idle();
    QuickSetup q3 = (QuickSetup) d[0].getContentPane();
    Dimension size3 = d[0].getSize();
    check(size3.width <= 720 && size3.height <= 875, "inside the benchmark: " + size3);
    while (!q3.pageName().equals("experience")) { click(q3, "setup.next"); idle(); }
    check(QuickSetup.named(q3, "setup.experience.VASSAL") != null && QuickSetup.named(q3, "setup.experience.RULES_FREE") == null, "experience: three answers again");
    click(q3, "setup.next"); idle();
    check(q3.pageName().equals("style"), "then play style: " + q3.pageName());
    check(QuickSetup.chosen((JButton) QuickSetup.named(q3, "setup.style.ADMIN")), "admin chosen at first");
    check(((JButton) QuickSetup.named(q3, "setup.style.TABLE")).getText().contains("Closest to the v4 module"), "closest module named");
    int n = q3.questions();
    click(q3, "setup.style.TABLE"); idle();
    if (shots != null) shot(d[0], shots + "-style.png");
    check(q3.p.automation == Profile.Automation.HANDS_ON && q3.questions() == n - 1 && !q3.pages.contains("automation"), "board game pace: hands on, no levels page");
    click(q3, "setup.next"); idle();
    check(q3.pageName().equals("help"), "straight to board help: " + q3.pageName());
    click(q3, "setup.back"); idle(); click(q3, "setup.style.ADMIN"); idle();
    check(q3.p.automation == Profile.Automation.STANDARD && q3.pages.contains("automation"), "admin puts the level and its page back");
    click(q3, "setup.next"); idle(); click(q3, "setup.automation.FULL"); idle(); click(q3, "setup.back"); idle();
    click(q3, "setup.style.TABLE"); idle();
    check(q3.p.automation == Profile.Automation.FULL, "a level chosen by hand is kept");
    while (!q3.pageName().equals("summary")) { click(q3, "setup.next"); idle(); }
    check(d[0].getSize().equals(size3), "steady size");
    JLabel st = (JLabel) QuickSetup.named(q3, "setup.summary.style");
    check(st != null && st.getText().equals("At the board game's pace"), "summary shows the style");
    click(q3, "setup.next"); idle();
    check(got3[0] != null && got3[0].style == Profile.Style.TABLE, "Apply gives the style");

    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
  static void shot(JDialog d, String file) throws Exception {
    BufferedImage im = new BufferedImage(d.getWidth(), d.getHeight(), BufferedImage.TYPE_INT_RGB);
    SwingUtilities.invokeAndWait(() -> { Graphics2D g = im.createGraphics(); d.getContentPane().printAll(g); g.dispose(); });
    javax.imageio.ImageIO.write(im, "png", new java.io.File(file));
  }
}
