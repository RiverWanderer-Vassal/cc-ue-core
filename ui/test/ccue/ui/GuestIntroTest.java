package ccue.ui;

import ccue.setup.Profile;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

/**
 * GuestIntro (needs a display: xvfb-run): the pages are welcome, look, window, tips; Skip closes on any page and runs
 * after once; a look's click chooses it and goes on; the window fits the 1440x875 benchmark; every English key the
 * pages use exists. With -Dshots=<dir> it saves each page as a picture (art from -Dart=<dir>, optional).
 */
public class GuestIntroTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static Image img(String dir, String name) {
    if (dir == null) return null;
    try { return ImageIO.read(new File(dir, name)); } catch (Exception e) { return null; }
  }

  static GuestIntro.Spec spec(int[] afters, Profile.Units[] chosen) {
    String art = System.getProperty("art");
    GuestIntro.Spec s = new GuestIntro.Spec();
    s.game = "Commands & Colors: Napoleonics"; s.version = "0.1.315";
    s.picture = img(art, "about.png");
    s.looks.add(new GuestIntro.Look(Profile.Units.BLOCKS, s.t("intro.look.blocks"), s.t("intro.look.blocksLine"), img(art, "mini_fre_LN.png")));
    s.looks.add(new GuestIntro.Look(Profile.Units.FIGURES, s.t("intro.look.figures"), s.t("intro.look.figuresLine"), img(art, "fig_fre_LN.png")));
    s.looks.add(new GuestIntro.Look(Profile.Units.LABELS, s.t("intro.look.labels"), s.t("intro.look.labelsLine"), img(art, "label_fre_LN.png")));
    s.parts.addAll(GuestIntro.standardWindow(s, "Undo and Redo, Turn rules off… (Manual, for putting something right by hand), Display… (how the battlefield looks) and More… (player aids, options, the comment window)"));
    s.tips.addAll(GuestIntro.standardTips(s, true));
    s.choose = u -> chosen[0] = u;
    s.after = () -> afters[0]++;
    s.privacy = k -> k.equals("ui.privacy.link") ? "Privacy" : k;
    return s;
  }

  public static void main(String[] a) throws Exception {
    String shots = System.getProperty("shots");
    int[] afters = { 0 }; Profile.Units[] chosen = { null };
    SwingUtilities.invokeAndWait(() -> {
      GuestIntro.Spec s = spec(afters, chosen);
      JDialog d = GuestIntro.build(null, s);
      check(d.getWidth() <= 1440 && d.getHeight() <= 875, "fits the benchmark");
      GuestIntro.Pages p = (GuestIntro.Pages) d.getContentPane();
      check(p.names.equals(java.util.Arrays.asList("welcome", "look", "window", "tips")), "four pages: " + p.names);
      d.setVisible(false);
    });
    // screenshots of each page
    for (int i = 0; i < 4; i++) {
      int page = i;
      SwingUtilities.invokeAndWait(() -> {
        GuestIntro.Spec s = spec(afters, chosen);
        JDialog d = GuestIntro.build(null, s);
        d.setModalityType(Dialog.ModalityType.MODELESS);
        GuestIntro.Pages p = (GuestIntro.Pages) d.getContentPane();
        p.go(page);
        d.setVisible(true);
        d.validate();
        if (page == 2) { GuestIntro.Sketch sk = find(p, GuestIntro.Sketch.class); if (sk != null) sk.lit = 3; }
        if (shots != null) {
          BufferedImage im = new BufferedImage(d.getContentPane().getWidth() * 2, d.getContentPane().getHeight() * 2, BufferedImage.TYPE_INT_RGB);
          Graphics2D g = im.createGraphics(); g.scale(2, 2); d.getContentPane().printAll(g); g.dispose();
          try { new File(shots).mkdirs(); ImageIO.write(im, "png", new File(shots, "intro-" + (page + 1) + "-" + p.page() + ".png")); } catch (Exception e) { throw new RuntimeException(e); }
        }
        d.dispose();
      });
    }
    flush();
    check(afters[0] == 4, "after runs once per close: " + afters[0]);
    // a look's click chooses it and moves on; Skip closes from any page
    SwingUtilities.invokeAndWait(() -> {
      GuestIntro.Spec s = spec(afters, chosen);
      JDialog d = GuestIntro.build(null, s); d.setModalityType(Dialog.ModalityType.MODELESS); d.setVisible(true);
      GuestIntro.Pages p = (GuestIntro.Pages) d.getContentPane();
      p.go(1);
      GuestIntro.LookButton fig = null;
      for (GuestIntro.LookButton b : all(p, GuestIntro.LookButton.class)) if (b.look.units == Profile.Units.FIGURES) fig = b;
      check(fig != null, "a Figures button");
      fig.pick.run();
      check(chosen[0] == Profile.Units.FIGURES && s.current == Profile.Units.FIGURES, "Figures chosen");
      check(p.page().equals("window"), "went on to the window page");
      p.skip.doClick();
      check(!d.isDisplayable(), "Skip closed it");
    });
    flush();
    check(afters[0] == 5, "after ran on Skip");
    // the window page's parts: eight, numbered, inside the window
    GuestIntro.Spec s = spec(afters, chosen);
    check(s.parts.size() == 8, "eight parts");
    for (GuestIntro.Part pt : s.parts) check(pt.x >= 0 && pt.y >= 0 && pt.x + pt.w <= 1.0001 && pt.y + pt.h <= 1.0001, "part inside: " + pt.title);
    for (String k : new String[] { "intro.skip", "intro.next", "intro.done", "intro.data.text", "intro.look.where", "intro.tip.comment" })
      check(GuestIntro.EN.containsKey(k), "English for " + k);
    check(GuestIntro.t(null, "intro.welcome.sub", "X", "1").contains("v1"), "formats args");
    check(GuestIntro.t((k, x) -> k.equals("intro.skip") ? "Passer" : null, "intro.skip").equals("Passer"), "game's words win");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }

  static void flush() throws Exception { for (int i = 0; i < 5; i++) { Thread.sleep(100); SwingUtilities.invokeAndWait(() -> { }); } }
  static <T> T find(Container c, Class<T> k) { java.util.List<T> l = all(c, k); return l.isEmpty() ? null : l.get(0); }
  static <T> java.util.List<T> all(Container c, Class<T> k) {
    java.util.List<T> out = new java.util.ArrayList<>();
    for (Component x : c.getComponents()) { if (k.isInstance(x)) out.add(k.cast(x)); if (x instanceof Container) out.addAll(all((Container) x, k)); }
    return out;
  }
}
