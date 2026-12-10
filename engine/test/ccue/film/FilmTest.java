package ccue.film;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;

/** The shared film maker's parts: java -cp out ccue.film.FilmTest (prints ALL OK). Headless. */
public final class FilmTest {
  static int fails;
  static void ok(boolean b, String what) { if (!b) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    System.setProperty("java.awt.headless", "true");
    BufferedImage im = new BufferedImage(400, 300, BufferedImage.TYPE_3BYTE_BGR); Graphics2D g = im.createGraphics();
    FontMetrics fm = g.getFontMetrics(new Font(Font.SERIF, Font.PLAIN, 20));
    // wrap: never cut, "\n" honoured
    List<String> w = FilmText.wrap("The three building hexes are Victory Banner objective hexes\nfor the French player.", fm, 200);
    ok(w.size() >= 3 && String.join(" ", w).replace("  ", " ").contains("objective hexes for"), "wrap " + w);
    for (String l : w) ok(fm.stringWidth(l) <= 200 || !l.contains(" "), "wrap width " + l);
    ok(FilmText.ellipsize("A very long name indeed", fm, 60).endsWith("…"), "ellipsize");
    // luck: CCN's French volley, 4 of 4 hits at 1 in 3 is 1 in 81; 3 of 3 at 1 in 2 (hits and flags) is 1 in 8, not called
    ok(Math.round(1 / Luck.atLeast(4, 4, 1 / 3.0)) == 81, "4 of 4");
    ok(Luck.lucky(4, 4, 1 / 3.0) && !Luck.lucky(3, 3, 0.5) && !Luck.lucky(5, 1, 0.1), "lucky calls");
    ok(Math.abs(Luck.atLeast(5, 0, 0.3) - 1) < 1e-9 && Math.abs(Luck.atMost(5, 5, 0.3) - 1) < 1e-9, "tails sum");
    // clear spot: the intended spot when nothing is kept; elsewhere when it covers something kept
    Rectangle area = new Rectangle(0, 0, 1000, 600);
    int[] s = Callout.clearSpot(area, 10, 200, 80, 400, 100, Collections.emptyList(), null);
    ok(s[0] == 400 && s[1] == 100, "intended spot");
    s = Callout.clearSpot(area, 10, 200, 80, 400, 100, Arrays.asList(new Rectangle(420, 120, 50, 50)), null);
    ok(!new Rectangle(s[0], s[1], 200, 80).intersects(new Rectangle(420, 120, 50, 50)), "moved clear " + Arrays.toString(s));
    // callout: sized, wrapped, painted in both looks
    Callout c = new Callout("A lucky roll!", "French: every one of the 4 dice hits, a 1 in 81 chance.", Callout.Tone.GOLD, "lucky", true, "bugle", 2200);
    Font hf = new Font(Font.SERIF, Font.BOLD, 28), bf = new Font(Font.SERIF, Font.PLAIN, 20);
    for (Callout.Look look : Callout.Look.values()) {
      int[] sz = c.size(g, hf, bf, 1, 300, look); ok(sz[0] <= 300 && sz[1] > 60, "callout size " + look);
      c.paint(g, hf, bf, 1, 10, 10, sz[0], sz[1], look, 1, 1);
    }
    // rising panel: a long rule carries on up; a short one does not
    RisingPanel rp = new RisingPanel(bf.deriveFont(Font.BOLD), bf, Color.ORANGE, Color.BLACK, new Color(0xf1e8d0), 20, 10);
    List<String[]> pl = rp.lines(g, "Victory Banner objectives", String.join(" ", Collections.nCopies(40, "words")), 400);
    ok("H".equals(pl.get(0)[0]) && pl.size() > 3, "panel lines");
    ok(rp.rise(g, pl, 80)[1] > 0 && rp.rise(g, pl.subList(0, 2), 200)[1] == 0, "panel rise");
    rp.paint(g, pl, 0, 200, 400, 100, 50);
    // frames: n frames of the picture's bytes; the ending's figures and credits
    ByteArrayOutputStream bo = new ByteArrayOutputStream();
    Frames out = new Frames(bo, 25, (pic, alpha, scale) -> { });
    out.put(im, 3); ok(out.count() == 3 && bo.size() == 3 * 400 * 300 * 3, "frames bytes");
    BufferedImage rolled = new BufferedImage(400, 120, BufferedImage.TYPE_INT_ARGB);
    Ending.scrollFigures(out, im, rolled, 120, 60, 240, 70); ok(out.count() > 3 + 25, "figures scroll " + out.count());
    int before = out.count(); Ending.rollCredits(out, im, rolled, 240, 30); ok(out.count() - before > 25 * 5, "credits roll");
    // sound: a second's tone mixed at 0.5 s into a 2 s track
    SoundMix mix = new SoundMix(8000, 0.5f); float[] tone = new float[8000]; for (int i = 0; i < tone.length; i++) tone[i] = (float) Math.sin(i / 5.0) * 0.5f;
    mix.add(0.5, tone, -6f); File wav = File.createTempFile("filmtest", ".wav"); wav.deleteOnExit(); mix.write(2, wav);
    ok(wav.length() == 44 + 2 * 8000 * 2, "wav length " + wav.length());
    float[] back = SoundMix.decode(java.nio.file.Files.readAllBytes(wav.toPath()), 8000);
    ok(back != null && back.length == 16000 && Math.abs(back[100]) < 1e-4 && Math.abs(back[4000 + 400]) > 0.01, "wav decode");
    ok(SoundMix.cut(tone, 500, 8000).length == 4000, "cut");
    // styles: CCA keeps its look
    FilmStyle ca = FilmStyle.cca(), cn = FilmStyle.ccn();
    ok(ca.callout == Callout.Look.CARD && ca.tour == FilmStyle.Tour.BOX && !ca.plainProse && cn.tour == FilmStyle.Tour.PANEL && cn.plainProse, "styles");
    System.setProperty("film.tour", "box"); ok(FilmStyle.ccn().withProperties().tour == FilmStyle.Tour.BOX, "override"); System.clearProperty("film.tour");
    g.dispose();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
