package ccue.ui;

import ccue.table.*;
import ccue.table.TableMsg.Kind;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;

/**
 * The Table window over three computers in one room (needs a display: xvfb-run): the host's quick layout, the
 * players' Ready ticks, Start lit only when everyone is ready, a player's ask, and the window inside the 1440x875
 * benchmark. Run: xvfb-run -a java -cp <out> ccue.ui.TableWindowTest [screenshot.png] (prints ALL OK).
 */
public class TableWindowTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }
  static final TableGame GAME = new TableGame() {
    final List<Army> armies = Arrays.asList(army("TOP", "Macedonian"), army("BOTTOM", "Persian"));
    Army army(String id, String n) { return new Army(id, n, Arrays.asList(new Command("CARDS", n + " command cards", true), new Command("L", n + " Left", false), new Command("C", n + " Centre", false), new Command("R", n + " Right", false))); }
    public List<Army> armies() { return armies; }
    public String vassalSide(String army, Set<String> c) { return army; }
  };
  static final List<TableHost> room = new ArrayList<>();
  static final Deque<Object[]> q = new ArrayDeque<>();
  static void run() { while (!q.isEmpty()) { Object[] e = q.poll(); for (TableHost h : room) if (h != e[0]) h.receive(TableMsg.decode((String) e[1])); } }
  static TableHost add(String n) { TableHost[] h = new TableHost[1]; h[0] = new TableHost(GAME, Identity.fresh(), n, "1.0", System::currentTimeMillis, m -> q.add(new Object[] { h[0], m.encode() })); room.add(h[0]); return h[0]; }
  static void idle() throws Exception { for (int i = 0; i < 4; i++) SwingUtilities.invokeAndWait(() -> { }); }
  static <T extends Component> T find(Container c, String name, Class<T> type) {
    for (Component k : c.getComponents()) { if (name.equals(k.getName()) && type.isInstance(k)) return type.cast(k); if (k instanceof Container) { T t = find((Container) k, name, type); if (t != null) return t; } }
    return null;
  }

  public static void main(String[] a) throws Exception {
    Strings s = (k, x) -> k;   // no game text: the window falls back to the English
    TableHost mark = add("Mark"), alex = add("Alex"), bea = add("Bea");
    mark.hostNew(); alex.join(); bea.join(); run();
    TableWindow[] w = new TableWindow[3];
    SwingUtilities.invokeAndWait(() -> { w[0] = new TableWindow(null, mark, GAME, s); w[1] = new TableWindow(null, alex, GAME, s); w[2] = new TableWindow(null, bea, GAME, s); for (TableWindow x : w) x.setVisible(true); });
    idle();
    check(w[0].getWidth() <= 1440 && w[0].getHeight() <= 875, "inside the benchmark: " + w[0].getSize());
    check(find(w[0], "table.start", JButton.class).isVisible() && FrontDoor.suppressed(find(w[0], "table.start", JButton.class)), "Start shown, not lit");
    check(!find(w[1], "table.start", JButton.class).isVisible(), "a player has no Start");
    check(find(w[1], "table.layout.2", JButton.class) == null, "a player has no layouts");
    // Bea asks for the Persian command cards by clicking them
    SwingUtilities.invokeAndWait(() -> find(w[2], "table.cmd.BOTTOM:CARDS", JButton.class).doClick()); run(); idle();
    check(mark.record().row(bea.myTag()).asked.equals("BOTTOM:CARDS"), "an ask by clicking a command");
    // the host's 2-a-side layout (he plays): 3 players fill Mark+Alex / Bea
    SwingUtilities.invokeAndWait(() -> find(w[0], "table.layout.2", JButton.class).doClick()); run(); idle();
    check(mark.record().holder("BOTTOM", "CARDS").tag.equals(bea.myTag()), "the asker's command");
    int seated = 0; for (SeatRecord.Row r : mark.record().rows) if (r.seated()) seated++;
    check(seated == 3, "three seated: " + mark.record());
    // the host drags Alex onto the Persian Left too? No: Alex plays the other army; seat him on the Macedonian Right instead
    SwingUtilities.invokeAndWait(() -> w[0].seatOn(alex.myTag(), GAME.armies().get(0), GAME.armies().get(0).command("R"))); run(); idle();
    check(mark.record().holder("TOP", "R").tag.equals(alex.myTag()), "seated by the host");
    // Ready ticks, then Start lights
    for (int i = 0; i < 3; i++) { JCheckBox r = find(w[i], "table.ready", JCheckBox.class); final JCheckBox rr = r; if (r != null && r.isVisible()) SwingUtilities.invokeAndWait(rr::doClick); run(); }
    idle();
    SwingUtilities.invokeAndWait(() -> { for (TableWindow x : w) x.refresh(); });
    check(!FrontDoor.suppressed(find(w[0], "table.start", JButton.class)), "Start lit: " + mark.startBlockers());
    if (a.length > 0) {
      BufferedImage img = new BufferedImage(w[0].getWidth(), w[0].getHeight(), BufferedImage.TYPE_INT_RGB);
      SwingUtilities.invokeAndWait(() -> w[0].getContentPane().paint(img.getGraphics()));
      javax.imageio.ImageIO.write(img, "png", new java.io.File(a[0]));
    }
    SwingUtilities.invokeAndWait(() -> find(w[0], "table.start", JButton.class).doClick()); run(); idle();
    check(alex.record().started && bea.record().started, "started");
    SwingUtilities.invokeAndWait(() -> { for (TableWindow x : w) x.refresh(); });
    check(!find(w[0], "table.start", JButton.class).isVisible(), "no Start once started");
    SwingUtilities.invokeAndWait(() -> { for (TableWindow x : w) x.dispose(); });
    System.out.println(bad == 0 ? "ALL OK" : "FAILED " + bad);
    System.exit(bad > 0 ? 1 : 0);
  }
}
