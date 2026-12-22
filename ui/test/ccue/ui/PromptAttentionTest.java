// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.awt.image.BufferedImage;
import javax.swing.*;

/** The prompt strip's gold edge: pulses on a new question (three in the first games, one after), steady while it waits,
 *  gone once answered; the same question again starts nothing; Never paints nothing; the strip never changes size. */
public class PromptAttentionTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } else System.out.println("ok   " + what); }
  static long now = 1_000_000;

  public static void main(String[] a) throws Exception {
    PromptAttention.prefs = java.util.prefs.Preferences.userRoot().node("ccue/promptAttentionTest/" + System.nanoTime());
    PromptAttention.clock = () -> now;
    SwingUtilities.invokeAndWait(PromptAttentionTest::run);
    PromptAttention.prefs.removeNode();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
  static int goldAt(JPanel p) {   // the edge's colour at the strip's left middle
    BufferedImage im = new BufferedImage(p.getWidth(), p.getHeight(), BufferedImage.TYPE_INT_RGB);
    java.awt.Graphics2D g = im.createGraphics(); p.paint(g); g.dispose();
    return im.getRGB(1, p.getHeight() / 2) & 0xffffff;
  }
  static void run() {
    final PromptAttention[] at = new PromptAttention[1];
    JPanel strip = new JPanel() { @Override public void paint(java.awt.Graphics g) { super.paint(g); at[0].paint(g); } };
    strip.setBackground(new java.awt.Color(0xfbf5e3)); strip.setSize(800, 90);
    at[0] = new PromptAttention(strip, "TEST");
    PromptAttention att = at[0];
    int plain = goldAt(strip);

    check(PromptAttention.pulses("TEST") == 3, "a first game: three pulses");
    for (int i = 0; i < PromptAttention.FIRST_GAMES_COUNT; i++) PromptAttention.gameStarted("TEST", "g" + i);
    PromptAttention.gameStarted("TEST", "g" + (PromptAttention.FIRST_GAMES_COUNT - 1));
    check(PromptAttention.games("TEST") == PromptAttention.FIRST_GAMES_COUNT, "the same game opened again is not counted twice");
    check(PromptAttention.pulses("TEST") == 3, "still three in game " + PromptAttention.FIRST_GAMES_COUNT);

    att.waiting(7);
    check(att.shown() && att.animating(), "a question: the edge shows and pulses");
    check(goldAt(strip) != plain, "the edge is painted");
    now += 3 * PromptAttention.PULSE_MS + 10;
    check(att.shown() && !att.animating() && Math.abs(att.glow() - 0.35) < 1e-9, "after three pulses: steady");
    long t = now; att.waiting(7);
    check(!att.animating(), "the same question again starts nothing");
    att.waiting(null);
    check(!att.shown() && goldAt(strip) == plain, "answered: the edge is gone");

    PromptAttention.gameStarted("TEST", "g-next");
    check(PromptAttention.pulses("TEST") == 1, "after the first games: one pulse");
    att.waiting(8); now += PromptAttention.PULSE_MS + 1;
    check(att.shown() && !att.animating(), "one pulse, then steady");

    PromptAttention.setMode(PromptAttention.Mode.ALWAYS);
    check(PromptAttention.pulses("TEST") == 3, "Always: three");
    PromptAttention.setMode(PromptAttention.Mode.NEVER);
    att.waiting(9);
    check(!att.shown() && goldAt(strip) == plain, "Never: nothing painted");
    PromptAttention.setMode(PromptAttention.Mode.FIRST_GAMES);

    GraphicsPower.setMode(GraphicsPower.Mode.LIGHT);
    check(PromptAttention.pulses("TEST") == 0, "light graphics: the edge without pulses");
    att.waiting(10);
    check(att.shown() && !att.animating(), "light graphics: steady at once");
    GraphicsPower.setMode(GraphicsPower.Mode.AUTO);

    java.awt.Dimension d0 = strip.getPreferredSize(); att.waiting(11); att.waiting(null);
    check(strip.getPreferredSize().equals(d0), "the strip's size never changes");
  }
}
