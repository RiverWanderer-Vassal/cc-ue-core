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
    boolean earlier; Profile suggested;
    public Profile suggested() { return suggested; }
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
    check(q.pageName().equals("look"), "how would you like to play: " + q.pageName());
    check(QuickSetup.chosen((JButton) QuickSetup.named(q, "setup.look.UE")) && QuickSetup.named(q, "setup.look.V4") == null, "Ultimate Edition chosen, no v4 answer without a v4 module");
    check(!q.pages.contains("style") && !q.pages.contains("units"), "the five look pages hidden until Customise");
    int few = q.questions();
    if (shots != null) shot(d[0], shots + "-look.png");
    click(q, "setup.look.CUSTOM"); idle();
    check(q.p.look == Profile.Look.CUSTOM && q.questions() == few + 5 && q.pages.indexOf("style") == q.pages.indexOf("look") + 1, "Customise opens the five pages after it");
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
    while (!q2.pageName().equals("look")) { click(q2, "setup.next"); idle(); }
    click(q2, "setup.look.CUSTOM"); idle();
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
    check(q3.pageName().equals("look"), "then how to play: " + q3.pageName());
    JButton v4 = (JButton) QuickSetup.named(q3, "setup.look.V4");
    check(v4 != null && v4.getText().contains("the v4 module") && QuickSetup.chosen((JButton) QuickSetup.named(q3, "setup.look.UE")), "v4 answer offered, Ultimate Edition still chosen");
    check(((JButton) QuickSetup.named(q3, "setup.look.UE")).getText().contains("★") && !v4.getText().contains("★"), "the star stays on Ultimate Edition");
    click(q3, "setup.look.CUSTOM"); idle(); click(q3, "setup.next"); idle();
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

    // Like the v4 module (Mark, 19 Dec 2026): preselected when a v4 module is found and no v5; star stays on Ultimate Edition
    Game g4 = new Game() { public boolean prefersV4Look() { return true; } }; g4.earlier = true; Profile[] got4 = { null };
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, g4, s, null, pic, p -> got4[0] = p));
    idle();
    QuickSetup q4 = (QuickSetup) d[0].getContentPane();
    while (!q4.pageName().equals("look")) { click(q4, "setup.next"); idle(); }
    check(QuickSetup.chosen((JButton) QuickSetup.named(q4, "setup.look.V4")) && !q4.pages.contains("units"), "v4 module found: Like the v4 module chosen, pages folded");
    if (shots != null) shot(d[0], shots + "-look-v4.png");
    while (!q4.pageName().equals("summary")) { click(q4, "setup.next"); idle(); }
    if (shots != null) shot(d[0], shots + "-summary-v4.png");
    click(q4, "setup.next"); idle();
    check(got4[0] != null && got4[0].style == Profile.Style.TABLE && got4[0].automation == Profile.Automation.HANDS_ON && got4[0].units == Profile.Units.LABELS && got4[0].help == Profile.BoardHelp.CLEAN && got4[0].show == Profile.Show.BRISK, "Apply gives the v4 look: " + got4[0]);
    // Asked again: a look chosen before is kept, not preselected over
    Game g5 = new Game() { public boolean prefersV4Look() { return true; } }; g5.earlier = true; g5.now.look = Profile.Look.UE; g5.now.lookStored = true;
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, g5, s, null, pic, p -> { }));
    idle();
    QuickSetup q5 = (QuickSetup) d[0].getContentPane();
    while (!q5.pageName().equals("look")) { click(q5, "setup.next"); idle(); }
    check(QuickSetup.chosen((JButton) QuickSetup.named(q5, "setup.look.UE")), "a stored choice wins over the v4 preselect");
    click(q5, "setup.skip"); idle();

    // Slow computer (Mark, 19 Dec 2026): heavy answers greyed with the reason, Brisk starred and chosen
    GraphicsPower.setMode(GraphicsPower.Mode.LIGHT);
    Game g6 = new Game(); Profile[] got6 = { null };
    SwingUtilities.invokeAndWait(() -> d[0] = QuickSetup.dialog(null, null, g6, s, null, pic, p -> got6[0] = p));
    idle();
    QuickSetup q6 = (QuickSetup) d[0].getContentPane();
    while (!q6.pageName().equals("look")) { click(q6, "setup.next"); idle(); }
    check(q6.p.look == Profile.Look.UE && ((JButton) QuickSetup.named(q6, "setup.look.UE")).getText().length() > 0, "slow: Ultimate Edition still the answer");
    if (shots != null) shot(d[0], shots + "-look-slow.png");
    click(q6, "setup.look.CUSTOM"); idle();
    while (!q6.pageName().equals("show")) { click(q6, "setup.next"); idle(); }
    JButton cin = (JButton) QuickSetup.named(q6, "setup.show.CINEMATIC"), br = (JButton) QuickSetup.named(q6, "setup.show.BRISK");
    check(FrontDoor.suppressed(cin) && cin.getToolTipText() != null && !cin.getToolTipText().isEmpty(), "slow: Cinematic greyed with a reason: " + cin.getToolTipText());
    check(QuickSetup.chosen(br) && br.getText().contains("★"), "slow: Brisk chosen and starred");
    click(q6, "setup.show.CINEMATIC"); idle();
    check(q6.p.show == Profile.Show.BRISK, "a greyed answer can't be chosen");
    if (shots != null) shot(d[0], shots + "-show-slow.png");
    click(q6, "setup.next"); idle();
    check(FrontDoor.suppressed((JButton) QuickSetup.named(q6, "setup.units.FIGURES")), "slow: Figures greyed");
    click(q6, "setup.skip"); idle();
    GraphicsPower.setMode(GraphicsPower.Mode.AUTO);

    // the boxes the player owns (Mark, 24 Dec 2026): a page after Experience where the game names its boxes
    {
      Game bg = new Game() { public java.util.List<String> boxes() { return Arrays.asList("Base Game", "Expansion #1", "Expansion #5"); } };
      Profile[] bgot = { null }; JDialog[] bd = new JDialog[1];
      SwingUtilities.invokeAndWait(() -> bd[0] = QuickSetup.dialog(null, null, bg, s, null, null, p -> bgot[0] = p));
      idle(); QuickSetup bq = (QuickSetup) bd[0].getContentPane();
      check(bq.pages.indexOf("boxes") == bq.pages.indexOf("experience") + 1, "boxes after Experience: " + bq.pages);
      check(!q.pages.contains("boxes"), "no boxes page for a game that names none");
      SwingUtilities.invokeAndWait(() -> bq.go(bq.pages.indexOf("boxes"))); idle();
      check(QuickSetup.named(bq, "setup.boxes.0") instanceof JCheckBox && QuickSetup.named(bq, "setup.boxes.2") instanceof JCheckBox && QuickSetup.named(bq, "setup.boxes.3") == null, "a tick for each box");
      check(!((JCheckBox) QuickSetup.named(bq, "setup.boxes.0")).isSelected(), "nothing ticked at first");
      if (shots != null) shot(bd[0], shots + "-boxes.png");
      click(bq, "setup.boxes.0"); click(bq, "setup.boxes.2"); idle();
      SwingUtilities.invokeAndWait(() -> bq.go(bq.pages.size() - 1)); idle();
      check(QuickSetup.named(bq, "setup.summary.owned") != null && QuickSetup.named(bq, "setup.summary.ownedAsked") == null, "summary lists the boxes, not the asked flag");
      click(bq, "setup.next"); idle();
      check(bgot[0] != null && bgot[0].owned.toString().equals("[0, 2]") && bgot[0].ownedAsked, "boxes applied: " + (bgot[0] == null ? null : bgot[0].owned));
      // the question on its own, for a player who answered the Quick setup before it was asked
      Profile[] one = { null }; JDialog[] od = new JDialog[1];
      SwingUtilities.invokeAndWait(() -> od[0] = QuickSetup.boxesDialog(null, bg, s, p -> one[0] = p));
      idle(); QuickSetup oq = (QuickSetup) od[0].getContentPane();
      check(oq.pages.equals(Collections.singletonList("boxes")) && !oq.skip.isVisible() && !oq.back.isVisible() && "Save".equals(oq.next.getText()), "one page, Save only: " + oq.pages + " " + oq.next.getText());
      check(od[0].getHeight() <= 875 && od[0].getWidth() <= 720, "inside the benchmark: " + od[0].getSize());
      if (shots != null) shot(od[0], shots + "-boxes-alone.png");
      int before = bg.applies;
      click(oq, "setup.boxes.1"); click(oq, "setup.next"); idle();
      check(one[0] != null && one[0].owned.toString().equals("[1]") && one[0].ownedAsked && bg.applies == before, "saved, nothing applied to the game");
      Profile[] closed = { new Profile() };
      SwingUtilities.invokeAndWait(() -> od[0] = QuickSetup.boxesDialog(null, bg, s, p -> closed[0] = p)); idle();
      SwingUtilities.invokeAndWait(() -> od[0].dispose()); idle();
      check(closed[0] == null, "closed: null");
    }
    // Another UE module's answers (Mark, 29 Dec 2026): a module with none of its own starts from them
    {
      Profile other = new Profile(); other.lookPreset(Profile.Look.CUSTOM, false, u -> true);
      other.style = Profile.Style.ADMIN; other.automation = Profile.Automation.FULL; other.help = Profile.BoardHelp.LIGHT; other.sound = Profile.Sound.KEY_MOMENTS;
      other.units = Profile.Units.LABELS; other.opponent = Profile.Opponent.EMAIL; other.displayName = "Mark B"; other.bgg = "river";
      other.experience = Profile.Experience.VASSAL; other.owned.add(3); other.ownedAsked = true; other.lookStored = true;
      other.sharedFrom = "Commands & Colors: Napoleonics"; other.startFrom = true;
      Game og = new Game(); og.labels = false; og.suggested = other; Profile[] ogot = { null }; JDialog[] odl = new JDialog[1];
      SwingUtilities.invokeAndWait(() -> odl[0] = QuickSetup.dialog(null, null, og, s, null, null, p -> ogot[0] = p)); idle();
      QuickSetup oq = (QuickSetup) odl[0].getContentPane();
      check(QuickSetup.named(oq, "setup.welcome.shared") != null && QuickSetup.named(oq, "setup.welcome.useShared") == null, "welcome says the answers are filled in");
      if (shots != null) shot(odl[0], shots + "-shared.png");
      check(oq.p.automation == Profile.Automation.FULL && oq.p.help == Profile.BoardHelp.LIGHT && oq.p.sound == Profile.Sound.KEY_MOMENTS && oq.p.opponent == Profile.Opponent.EMAIL, "equivalent answers taken");
      check(oq.p.units == Profile.Units.BLOCKS, "units this game lacks stay Blocks: " + oq.p.units);
      check(oq.p.experience == Profile.Experience.BOARD_GAME && oq.p.owned.isEmpty() && !oq.p.ownedAsked, "experience and boxes are the other game's, not taken");
      check("Mark B".equals(oq.p.displayName) && "river".equals(oq.p.bgg), "names taken");
      check(oq.p.look == Profile.Look.CUSTOM && oq.pages.contains("automation"), "a customised look shows its pages: " + oq.p.look);
      SwingUtilities.invokeAndWait(() -> oq.go(oq.pages.size() - 1)); idle();
      check(QuickSetup.named(oq, "setup.summary.automation") != null, "summary lists what will change");
      click(oq, "setup.next"); idle();
      check(ogot[0] != null && og.applied != null && og.applied.automation == Profile.Automation.FULL, "applied");
      // a module that has its own answers only offers them, by a button on the Welcome page
      Profile other2 = other.copy(); other2.sharedFrom = other.sharedFrom; other2.lookStored = true; other2.startFrom = false;
      Game ag = new Game(); ag.suggested = other2; JDialog[] adl = new JDialog[1];
      SwingUtilities.invokeAndWait(() -> adl[0] = QuickSetup.dialog(null, null, ag, s, null, null, p -> { })); idle();
      QuickSetup aq = (QuickSetup) adl[0].getContentPane();
      check(aq.p.automation == Profile.Automation.STANDARD && QuickSetup.named(aq, "setup.welcome.useShared") != null, "own answers kept, button offered");
      int q0 = aq.questions();
      click(aq, "setup.welcome.useShared"); idle();
      check(aq.p.automation == Profile.Automation.FULL && aq.p.units == Profile.Units.LABELS && aq.questions() == q0 + 5 && QuickSetup.named(aq, "setup.welcome.shared") != null, "button fills them in: " + aq.questions());
      SwingUtilities.invokeAndWait(() -> { odl[0].dispose(); adl[0].dispose(); });
    }
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
  static void shot(JDialog d, String file) throws Exception {
    BufferedImage im = new BufferedImage(d.getWidth(), d.getHeight(), BufferedImage.TYPE_INT_RGB);
    SwingUtilities.invokeAndWait(() -> { Graphics2D g = im.createGraphics(); d.getContentPane().printAll(g); g.dispose(); });
    javax.imageio.ImageIO.write(im, "png", new java.io.File(file));
  }
}
