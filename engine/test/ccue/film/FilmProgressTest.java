package ccue.film;

/** The film progress window's caption and bar (FilmProgress.State), and the window itself under a display. Prints ALL OK. */
public class FilmProgressTest {
  static int bad;
  static void eq(String what, Object want, Object got) { if (!String.valueOf(want).equals(String.valueOf(got))) { bad++; System.out.println("FAIL " + what + ": want [" + want + "] got [" + got + "]"); } }
  public static void main(String[] a) throws Exception {
    FilmProgress.State s = new FilmProgress.State(null);
    eq("start", "Setting up the battlefield…", s.caption()); eq("start bar", true, s.indeterminate());
    s.feed("STAGE titles", 0); eq("titles", "The opening titles and the battlefield tour", s.caption());
    s.feed("STAGE battle", 10_000); s.feed("TURN 1 14", 10_000); s.feed("PROGRESS 0 880", 10_000);
    eq("turn 1", "Turn 1 of 14", s.caption()); eq("bar runs", false, s.indeterminate()); eq("max", 880, s.max());
    s.feed("PROGRESS 30 880", 20_000); eq("too early for a time", "Turn 1 of 14", s.caption());
    // 100 steps in 60 s: 780 left = 468 s + 10% of 880 steps (52.8 s) = 520.8 s = about 9 minutes
    s.feed("TURN 3 14", 70_000); s.feed("PROGRESS 100 880", 70_000);
    eq("time left", "Turn 3 of 14  ·  about 9 minutes left", s.caption()); eq("value", 100, s.value());
    s.feed("PROGRESS 870 880", 70_000 + 462_000); eq("under a minute", "Turn 3 of 14  ·  less than a minute left", s.caption());
    s.feed("STAGE ending", 600_000); eq("ending", "The result and the credits", s.caption()); eq("ending bar", true, s.indeterminate());
    s.feed("STAGE sound", 610_000); eq("sound", "Adding the music and sound…", s.caption());
    eq("other line", false, s.feed("VIDEO x.mp4", 0));
    // a match, and a film maker that names no stages (PROGRESS only)
    FilmProgress.State m = new FilmProgress.State(null); m.game(1, 2);
    m.feed("PROGRESS 0 400", 0); eq("match plain", "Game 1 of 2  ·  Filming the battle", m.caption());
    m.feed("PROGRESS 100 400", 60_000);   // 300 left at 0.6 s = 180 + 24 s this game, + the next 400 x 0.6 x 1.1 = 264 s: 468 s
    eq("match time", "Game 1 of 2  ·  Filming the battle  ·  about 8 minutes left", m.caption());
    m.joining(); eq("joining", "Joining the two games into one film…", m.caption());
    // translations: the game's own words win, English otherwise
    FilmProgress.State tr = new FilmProgress.State((k, x) -> k.equals("film.progress.turn") ? "Tour " + x[0] + " sur " + x[1] : null);
    tr.feed("STAGE battle", 0); tr.feed("TURN 2 9", 0); eq("translated", "Tour 2 sur 9", tr.caption());
    eq("title", "Making Video for Vassal: Waterloo", FilmProgress.t(null, "film.progress.title", "Waterloo"));
    if (!java.awt.GraphicsEnvironment.isHeadless()) {
      boolean[] stopped = { false };
      FilmProgress[] w = new FilmProgress[1];
      javax.swing.SwingUtilities.invokeAndWait(() -> { w[0] = new FilmProgress(null, "Waterloo", null, () -> stopped[0] = true); w[0].show(); });
      eq("window title", "Making Video for Vassal: Waterloo", w[0].window().getTitle());
      w[0].feed("STAGE battle"); w[0].feed("TURN 12 14"); w[0].feed("PROGRESS 700 880");
      javax.swing.SwingUtilities.invokeAndWait(() -> {});
      eq("window caption", "Turn 12 of 14", w[0].caption.getText());
      java.awt.Rectangle cb = javax.swing.SwingUtilities.convertRectangle(w[0].caption.getParent(), w[0].caption.getBounds(), w[0].window().getContentPane());
      java.awt.Rectangle bb = javax.swing.SwingUtilities.convertRectangle(w[0].bar.getParent(), w[0].bar.getBounds(), w[0].window().getContentPane());
      eq("caption above the bar", true, cb.y + cb.height <= bb.y);
      eq("no text on the bar", false, w[0].bar.isStringPainted());
      if (a.length > 0) {   // a picture of the window: FilmProgressTest <png>
        javax.swing.JDialog d = w[0].window(); java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(d.getContentPane().getWidth(), d.getContentPane().getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.swing.SwingUtilities.invokeAndWait(() -> d.getContentPane().paint(im.getGraphics()));
        javax.imageio.ImageIO.write(im, "png", new java.io.File(a[0]));
      }
      w[0].close();
    }
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED"); System.exit(bad == 0 ? 0 : 1);
  }
}
