package ccue.film;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/** The film's running order with a made-up game: java -cp out ccue.film.FilmRunTest (prints ALL OK; needs ffmpeg on
 *  the PATH, else says SKIPPED). Three steps, a stretch left out as an interlude, titles, the result and the credits. */
public final class FilmRunTest {
  static int fails;
  static void ok(boolean b, String what) { if (!b) { fails++; System.out.println("FAIL " + what); } }

  /** A game of coloured squares: each step moves one along; its animation runs 400 ms. */
  static final class Toy implements FilmRun.Host {
    long clock = 1_000_000L, animTo; int x; final List<Object[]> heard = new ArrayList<>(); final List<String> calls = new ArrayList<>(), cards = new ArrayList<>(); int game;
    @Override public int width() { return 320; } @Override public int height() { return 180; } @Override public double u() { return 180 / 1080.0; }
    @Override public int boardTop() { return 0; } @Override public int stripY() { return 140; }
    @Override public long t0() { return 1_000_000L; } @Override public long now() { return clock; } @Override public void advance(long ms) { clock += ms; }
    @Override public boolean tick() { return clock < animTo; } @Override public boolean pending() { return false; }
    @Override public boolean drawingOn() { return false; } @Override public void held() { } @Override public boolean reading() { return false; }
    @Override public BufferedImage frame(List<String> caption, boolean first) {
      BufferedImage im = new BufferedImage(320, 180, BufferedImage.TYPE_3BYTE_BGR); Graphics2D g = im.createGraphics();
      g.setColor(new Color(60, 90, 50)); g.fillRect(0, 0, 320, 140); g.setColor(Color.RED); g.fillRect(10 + x * 20, 60, 16, 16); g.dispose(); return im;
    }
    @Override public BufferedImage openingFrame() { return frame(Collections.emptyList(), true); }
    @Override public BufferedImage endFrame() { return frame(Collections.emptyList(), false); }
    @Override public void battleBegins() { calls.add("begins"); }
    @Override public FilmRun.Tour tour() { return null; }
    @Override public int size() { return 6; } @Override public int opening() { return 1; }
    @Override public List<int[]> stretches() { return Arrays.asList(new int[] { 1, 3 }, new int[] { 5, 6 }); }
    @Override public FilmRun.Interlude skip(int at, int to) { x += to - at; calls.add("skip " + at + "-" + to); heard.add(new Object[] { clock, "skipped march", 0f }); heard.add(new Object[] { clock + 300, "skipped volley", 0f }); return new FilmRun.Interlude(Arrays.asList("Turns 2 to 3 in brief"), Arrays.asList("The red square marched on.")); }
    @Override public void beginInterlude(FilmRun.Interlude i, long ms) { calls.add("interlude " + ms); heard.add(new Object[] { clock, "board jumps", 0f }); }
    @Override public void endInterlude() { calls.add("end interlude"); }
    @Override public FilmRun.Step play(int at) { x++; calls.add("play " + at); return new FilmRun.Step(at + 1, Arrays.asList("Step " + at)); }
    @Override public void begin(FilmRun.Step s) { animTo = clock + 400; heard.add(new Object[] { clock, "step " + (s.next - 1), 0f }); }
    @Override public void settle(FilmRun.Step s) { calls.add("settle " + s.next); }
    @Override public double hold(FilmRun.Step s, double played) { return 0.5; }
    @Override public List<String[]> headingLines() { cards.add("heading"); return Collections.singletonList(new String[] { "T", "Game " + game }); }
    @Override public List<String[]> matchLines() { cards.add("match"); return Arrays.asList(new String[] { "T", "The match" }, new String[] { "R", "Red wins the match" }); }
    @Override public List<String[]> openingLines() { cards.add("titles"); return Arrays.asList(new String[] { "T", "The Toy Battle" }, new String[] { "B", "played " + "today", FilmCards.LATE }); }
    @Override public List<String[]> resultLines() { cards.add("result"); return Arrays.asList(new String[] { "T", "The Toy Battle" }, new String[] { "R", "Red wins" }, new String[] { "H", "The battle in figures" }, new String[] { "B", "Squares moved: 5" }); }
    @Override public List<String[]> creditLines() { cards.add("credits"); return Arrays.asList(new String[] { "H", "Software" }, new String[] { "B", "cc-ue-core" }); }
    String music; @Override public String music(String kind, String not) { return music; }
    @Override public float musicDb() { return -14f; }
    @Override public List<Object[]> heard() { return heard; }
    @Override public float[] decode(String name, int rate) { return null; }
    @Override public void mark(BufferedImage im, double alpha, double scale) { }
    @Override public String title() { return "Toy"; }
    Rectangle clear; @Override public Rectangle titleClear() { return clear; }
  }

  public static void main(String[] a) throws Exception {
    System.setProperty("java.awt.headless", "true");
    // cards: the late line keeps its place but is not drawn until asked
    BufferedImage im = new BufferedImage(320, 180, BufferedImage.TYPE_3BYTE_BGR); Graphics2D g = im.createGraphics();
    List<String[]> lines = Arrays.asList(new String[] { "T", "A very long battle name that must shrink to fit on its one line" }, new String[] { "B", "late", FilmCards.LATE });
    Font t = FilmCards.cardFont(g, lines.get(0), 1, 320);
    ok(g.getFontMetrics(t).stringWidth(lines.get(0)[1]) <= 256 || t.getSize() <= 16, "title shrinks to one line");
    ok(FilmCards.linesHeight(g, lines, 1, 320) > 0, "lines height");
    // the game and scenario details are up from the opening's first moment (Mark, 6 Dec 2026): the title card leaves
    // them as they are, and its lines are centred clear of them
    {
      Toy d = new Toy(); d.clear = new Rectangle(0, 20, 60, 100);
      FilmRun dr = new FilmRun(d, FilmStyle.ccn(), null);
      BufferedImage back = d.openingFrame(), card = dr.titleCard(back, Arrays.asList(new String[] { "T", "A battle with a long name" }, new String[] { "B", "a line under it" }), false);
      ok(card.getRGB(30, 70) == back.getRGB(30, 70) && card.getRGB(5, 25) == back.getRGB(5, 25), "the details are left as they are");
      ok(card.getRGB(30, 10) != back.getRGB(30, 10) && card.getRGB(300, 130) != back.getRGB(300, 130), "the rest is darkened");
      int[] band = FilmRun.textBand(320, d.clear);
      ok(band[0] == 60 && band[1] == 200, "the lines centred clear of them " + Arrays.toString(band));
      boolean inside = false;
      for (int y = 20; y < 120; y++) for (int x = 0; x < 60; x++) if (card.getRGB(x, y) != back.getRGB(x, y)) inside = true;
      ok(!inside, "no title text over the details");
      ok(Arrays.equals(FilmRun.textBand(320, null), new int[] { 0, 320 }) && Arrays.equals(FilmRun.textBand(320, new Rectangle(260, 0, 60, 50)), new int[] { 60, 200 }), "bands");
    }
    String ff = new Ffmpeg("ccue/filmtest", "ccue.ffmpeg").path();
    if (ff == null) { System.out.println("SKIPPED (no ffmpeg); " + (fails == 0 ? "ALL OK" : fails + " FAILED")); return; }
    Toy toy = new Toy();
    FilmRun run = new FilmRun(toy, FilmStyle.ccn(), ff);
    run.titleS = 1; run.titleFadeS = 0.4; run.titleLateS = 0.5; run.resultS = 0.5; run.endHoldS = 0.2; run.segueMinMs = 600; run.segueMaxMs = 800;
    Path dir = Files.createTempDirectory("filmrun");
    double len = run.run(new File(dir.toFile(), "toy"));
    File mp4 = new File(dir.toFile(), "toy.mp4");
    ok(mp4.length() > 1000, "video made " + mp4.length());
    ok(toy.calls.equals(Arrays.asList("begins", "play 1", "settle 2", "play 2", "settle 3", "skip 3-5", "interlude 800", "end interlude", "play 5", "settle 6")), "order " + toy.calls);
    ok(len > 3 && len < 60, "length " + len);
    ok(run.subs.size() == 4, "subtitles " + run.subs.size());
    // a stretch left out is heard as its music only (core "A film is heard as it is seen"): the skipped steps' sounds and
    // the board's as it jumps are gone; the steps shown keep theirs
    List<String> names = new ArrayList<>(); for (Object[] e : toy.heard) names.add((String) e[1]);
    ok(names.equals(Arrays.asList("step 1", "step 2", "step 5")), "heard " + names);
    Files.deleteIfExists(mp4.toPath());
    ok(toy.cards.equals(Arrays.asList("titles", "result", "credits")), "a game's cards " + toy.cards);
    // a match is one film (core standard): the first game has the titles and its heading, no credits; the return game
    // its heading, no titles, its result, the match summary, then the credits
    for (int m = 1; m <= 2; m++) {
      Toy t2 = new Toy(); t2.game = m; t2.music = "tune";
      FilmRun mr = new FilmRun(t2, FilmStyle.ccn(), ff); mr.match = m;
      mr.titleS = 1; mr.titleFadeS = 0.4; mr.titleLateS = 0.5; mr.resultS = 0.5; mr.endHoldS = 0.2; mr.segueMinMs = 600; mr.segueMaxMs = 800; mr.headingS = 0.5;
      double ml = mr.run(new File(dir.toFile(), "game" + m));
      ok(new File(dir.toFile(), "game" + m + ".mp4").length() > 1000 && ml > 2, "match game " + m + " made, " + ml + " s");
      ok(t2.cards.equals(m == 1 ? Arrays.asList("titles", "heading", "result") : Arrays.asList("heading", "result", "match", "credits")), "match game " + m + " cards " + t2.cards);
      Files.deleteIfExists(new File(dir.toFile(), "game" + m + ".mp4").toPath());
      List<String> heard2 = new ArrayList<>(); for (Object[] e : t2.heard) heard2.add((String) e[1]);
      ok(!heard2.contains("skipped march") && !heard2.contains("board jumps") && heard2.contains("step 5") && Collections.frequency(heard2, "tune") >= 2, "match game " + m + " heard " + heard2);
    }
    Files.deleteIfExists(dir);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
