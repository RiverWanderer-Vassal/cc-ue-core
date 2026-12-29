package ccue.ui;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

/** Coach (headless part): signals reach listeners and stop with the returned Runnable; words, matching and regions.
 *  Prints ALL OK. */
public final class CoachTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    List<String> got = new ArrayList<>();
    Runnable stop = Coach.listen(got::add);
    Coach.signal("map.zoom");
    SwingUtilities.invokeAndWait(() -> Coach.signal("hover"));
    SwingUtilities.invokeAndWait(() -> { });
    check(got.contains("map.zoom") && got.contains("hover"), "signals heard: " + got);
    synchronized (Coach.RECENT) { check(Coach.RECENT.contains("hover"), "recent kept"); }
    stop.run(); got.clear();
    SwingUtilities.invokeAndWait(() -> Coach.signal("after"));
    check(got.isEmpty(), "no signals after stop");
    // words: text without HTML, else tooltip, else a coach name
    JButton b = new JButton("<html><b>New</b> game…</html>");
    check(Coach.words(b).equals("New game…"), "words: " + Coach.words(b));
    JButton i = new JButton(); i.setToolTipText("Zoom in"); check(Coach.words(i).equals("Zoom in"), "tooltip words");
    JButton n = new JButton("x"); n.setName("coach.dice"); check(Coach.words(n).equals("coach.dice"), "coach name");
    check(Coach.norm("✓ Open a game...").equals("open a game"), "norm: " + Coach.norm("✓ Open a game..."));
    check(Coach.fits("scenario browser", "scenario*") && !Coach.fits("scenario", "browser"), "fits");
    // regions supplied by the game
    Coach.region("board.zoom", () -> new Rectangle(10, 20, 30, 40));
    check(new Rectangle(10, 20, 30, 40).equals(Coach.locate("region:board.zoom", x -> x)), "region located");
    check(Coach.usable("region:board.zoom", x -> x) && !Coach.usable("region:none", x -> x), "region usable");
    check(Coach.locate("", x -> x) == null && Coach.locate("bogus", x -> x) == null, "nothing for bad anchors");
    Coach.light("region:board.zoom", x -> x);   // headless: draws nothing, no error
    check(!Coach.glowShowing(), "no glow headless");
    Coach.clear();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
