package ccue.ui;

import ccue.seat.BotSteps;
import ccue.seat.SeatPlayers;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.*;

/** The bot's step bar (Pause, Next move, Auto, speed) and the Click to Roll preview: words, button states, pace, answers
 *  once. Run: xvfb-run -a java [-Dshots=dir] -cp <out> ccue.ui.BotStepBarTest (prints ALL OK). */
public class BotStepBarTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  public static void main(String[] a) throws Exception {
    SwingUtilities.invokeAndWait(BotStepBarTest::bar);
    SwingUtilities.invokeAndWait(BotStepBarTest::preview);
    if (bad == 0) System.out.println("ALL OK"); else { System.out.println(bad + " FAILED"); System.exit(1); }
  }

  static void bar() {
    BotSteps steps = new BotSteps();
    boolean[] toPlay = { true }, holding = { false }, thinking = { false }; int[] pace = { -1 };
    BotStepBar bar = new BotStepBar(steps, new BotStepBar.Host() {
      public String botName() { return "VarRobot"; }
      public boolean botToPlay() { return toPlay[0]; }
      public boolean thinking() { return thinking[0]; }
      public boolean holding() { return holding[0]; }
      public void setPace(int i) { pace[0] = i; SeatPlayers.paceMs = SeatPlayers.PACE_MS[i]; }
    });
    check(bar.isVisible() && bar.words().equals("VarRobot is playing."), "playing: " + bar.words());
    check(bar.pauseButton().isEnabled() && !bar.autoButton().isEnabled() && bar.nextButton().isEnabled(), "Auto: Pause and Next on, Auto greyed");
    check(bar.pauseButton() instanceof ReadableButton, "ReadableButton");
    bar.pauseButton().doClick(0);
    check(steps.paused() && !bar.pauseButton().isEnabled() && bar.autoButton().isEnabled(), "Pause: paused, Auto on");
    check(bar.words().startsWith("VarRobot is paused"), "paused words: " + bar.words());
    holding[0] = true; bar.refresh();
    check(bar.words().contains("Next move"), "held words: " + bar.words());
    bar.nextButton().doClick(0);
    check(steps.granted(), "Next granted");
    holding[0] = false; steps.stepped(); bar.refresh();
    check(steps.paused() && !steps.granted(), "after the step: paused again");
    bar.autoButton().doClick(0);
    check(!steps.paused(), "Auto");
    SeatPlayers.paceMs = SeatPlayers.PACE_MS[1]; bar.refresh();
    check(bar.paceButton(1).isSelected() && !bar.paceButton(0).isSelected(), "Normal ticked");
    bar.paceButton(2).doClick(0);
    check(pace[0] == 2 && bar.paceButton(2).isSelected() && SeatPlayers.paceMs == SeatPlayers.PACE_MS[2], "Fast chosen");
    int upH = bar.getPreferredSize().height;
    toPlay[0] = false; bar.refresh();
    check(!bar.shown() && bar.isVisible(), "hidden when the computer has nothing to do, its room kept");
    check(bar.getPreferredSize().height == upH, "same height hidden: " + upH + " -> " + bar.getPreferredSize().height);
    bar.setKeepRoom(false);
    check(!bar.isVisible(), "setKeepRoom(false): hidden altogether");
    bar.setKeepRoom(true);
    check(bar.isVisible() && !bar.shown(), "setKeepRoom(true): room again");
    toPlay[0] = true; thinking[0] = true; bar.refresh();
    check(bar.isVisible() && bar.shown() && bar.words().contains("thinking"), "thinking: " + bar.words());
    check(bar.getPreferredSize().height == upH, "same height shown again");
    // words wrap: a narrow bar grows taller, never cut
    JPanel host = new JPanel(new BorderLayout()); host.add(bar);
    bar.setSize(new Dimension(380, 200)); bar.doLayout();
    check(bar.getPreferredSize().height > 0, "laid out");
    shot(bar, 900, "bot-step-bar.png");
    bar.dispose();
  }

  static void preview() {
    Icon face = new Icon() {
      public int getIconWidth() { return 18; } public int getIconHeight() { return 18; }
      public void paintIcon(Component c, Graphics g, int x, int y) { g.setColor(new Color(0x3a64b8)); g.fillRect(x, y, 18, 18); }
    };
    RollPreview.Spec s = new RollPreview.Spec("Medium Infantry attacks Light Cavalry", 4).hit(face, "Light").hit(face, "Sword").why("4 blocks").why("Leader attached: swords hit").flags("Flags: 1 hex back each");
    int[] rolled = { 0 }, cancelled = { 0 };
    RollPreview p = new RollPreview(s, null, () -> rolled[0]++, () -> cancelled[0]++);
    check(PromptKit.text(p.rollButton()).equals("Roll 4 dice"), "Roll 4 dice: " + PromptKit.text(p.rollButton()));
    check(PromptKit.role(p.rollButton()) == PromptKit.Role.GO, "Roll is Go");
    p.pressRoll(); p.pressRoll(); p.pressCancel();
    check(rolled[0] == 1 && cancelled[0] == 0, "answers once");
    RollPreview one = new RollPreview(new RollPreview.Spec("x", 1), (k, ar) -> k.equals("ui.rollPreview.roll") ? "Würfeln" : null, null, null);
    check(PromptKit.text(one.rollButton()).equals("Würfeln"), "the game's words");
    check(PromptKit.text(new RollPreview(new RollPreview.Spec("x", 1), null, null, null).rollButton()).equals("Roll 1 die"), "Roll 1 die");
    shot(new RollPreview(s, null, null, null), 0, "roll-preview.png");
    // shown in its own window, cancelled when another comes or on hide
    JFrame f = new JFrame(); f.setSize(600, 400); f.setLocation(100, 100); f.setVisible(true);
    int[] c2 = { 0 };
    RollPreview.show(f.getContentPane(), new Point(200, 150), s, null, () -> { }, () -> c2[0]++);
    check(RollPreview.up(), "up");
    RollPreview.show(f.getContentPane(), new Point(250, 150), s, null, () -> { }, () -> { });
    check(c2[0] == 1, "a new preview cancels the old");
    RollPreview.close();
    check(!RollPreview.up(), "hidden");
    f.dispose();
  }

  static void shot(JComponent c, int w, String name) {
    String dir = System.getProperty("shots"); if (dir == null) return;
    Dimension d = c.getPreferredSize(); if (w > 0) d = new Dimension(w, d.height);
    c.setSize(d); layout(c);
    BufferedImage im = new BufferedImage(d.width, d.height, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = im.createGraphics(); g.setColor(new Color(0xe9e4d4)); g.fillRect(0, 0, d.width, d.height); c.printAll(g); g.dispose();
    try { javax.imageio.ImageIO.write(im, "png", new File(dir, name)); } catch (Exception e) { check(false, "shot " + e); }
  }
  static void layout(Component c) { c.doLayout(); if (c instanceof Container) for (Component k : ((Container) c).getComponents()) layout(k); }
}
