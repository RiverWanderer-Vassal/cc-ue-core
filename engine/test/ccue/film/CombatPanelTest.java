package ccue.film;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

/** The contained combat panel (film style): its layout fits its dice and lines, it is placed clear of the fight and
 *  inside the view, it grows in and fades out, and it draws (-Dshots=&lt;dir&gt; saves a picture). */
public class CombatPanelTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    double u = 1.25;
    CombatPanel.Layout l = CombatPanel.layout(100, 80, u, 5, 2);
    check(l.diceAt.size() == 5, "a place for each die");
    check(l.dice.getMinX() >= l.box.getMinX() && l.dice.getMaxX() <= l.box.getMaxX(), "the dice row inside the panel");
    check(l.lineY + 2 * 24 * u <= l.box.getMaxY() + 1, "the lines inside the panel");
    CombatPanel.Layout many = CombatPanel.layout(0, 0, u, 12, 1);
    check(many.dice.getMaxX() <= many.box.getMaxX() - 10 && many.die < l.die, "twelve dice shrink to fit the row");

    Rectangle2D view = new Rectangle2D.Double(0, 0, 1920, 1080);
    Rectangle2D fightA = new Rectangle2D.Double(900, 480, 90, 80), fightB = new Rectangle2D.Double(990, 520, 90, 80);
    Point2D at = CombatPanel.place(l.box.getWidth(), l.box.getHeight(), view, Arrays.asList(fightA, fightB), new Point2D.Double(990, 540));
    Rectangle2D r = new Rectangle2D.Double(at.getX(), at.getY(), l.box.getWidth(), l.box.getHeight());
    check(!r.intersects(fightA) && !r.intersects(fightB), "placed clear of the fight");
    check(view.contains(r), "placed inside the view");
    Point2D edge = CombatPanel.place(l.box.getWidth(), l.box.getHeight(), view, List.of(new Rectangle2D.Double(1800, 20, 100, 100)), new Point2D.Double(1850, 70));
    check(view.contains(new Rectangle2D.Double(edge.getX(), edge.getY(), l.box.getWidth(), l.box.getHeight())), "a fight at the edge: still inside the view");

    check(CombatPanel.openness(100, 200, -1) == 0, "not open before it begins");
    check(CombatPanel.openness(1000, 200, -1) == 1, "open");
    check(CombatPanel.openness(2000, 200, 1500) == 0, "faded after it closes");
    check(CombatPanel.openness(1600, 200, 1500) > 0 && CombatPanel.openness(1600, 200, 1500) < 1, "fading");

    // a drawing
    BufferedImage im = new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = im.createGraphics(); g.setColor(new Color(0x9cc060)); g.fillRect(0, 0, 1920, 1080);
    l = CombatPanel.layout(at.getX(), at.getY(), u, 5, 1);
    CombatPanel.Content c = new CombatPanel.Content();
    c.title = "Melee attack"; c.roller = "Mark B rolls"; c.nameA = "Austrian Line Infantry [5]"; c.nameB = "French Light Cavalry [4]";
    c.colA = new Color(0xe84040); c.colB = new Color(0x5a8cff); c.lines.add("3 hits"); c.stamp = "Eliminated";
    Graphics2D q = CombatPanel.open(g, l, 1);
    CombatPanel.frame(q, l, c);
    Point2D pa = new Point2D.Double(0, 0), pb = new Point2D.Double(52, 30);
    java.awt.geom.AffineTransform tv = CombatPanel.bodyView(l, pa, pb, 40, 10);
    Point2D sa = tv.transform(pa, null), sb = tv.transform(pb, null);
    check(l.body.contains(sa) && l.body.contains(sb), "both hexes in the body");
    double hr = 34 * tv.getScaleX();
    CombatPanel.hex(q, hexAt(sa, hr), CombatPanel.GOLD, u); CombatPanel.hex(q, hexAt(sb, hr), CombatPanel.RED, u);
    CombatPanel.arrow(q, sa, sb, 14 * u, CombatPanel.GOLD, 1);
    for (Point2D d : l.diceAt) { q.setColor(Color.WHITE); q.fill(new Rectangle2D.Double(d.getX(), d.getY(), l.die, l.die)); }
    CombatPanel.lines(q, l, c);
    CombatPanel.stamp(q, c.stamp, c.stampColour, sb.getX(), sb.getY(), u, 1);
    q.dispose(); g.dispose();
    int dark = 0; for (int y = (int) l.box.getY() + 70; y < l.box.getMaxY() - 10; y += 7) for (int x = (int) l.box.getX() + 10; x < l.box.getMaxX() - 10; x += 7) if ((im.getRGB(x, y) & 0xffffff) == (CombatPanel.BG.getRGB() & 0xffffff)) dark++;
    check(dark > 200, "the panel is drawn dark");
    String shots = System.getProperty("shots");
    if (shots != null) javax.imageio.ImageIO.write(im, "png", new java.io.File(shots, "combat-panel.png"));
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static Path2D hexAt(Point2D c, double r) {
    Path2D p = new Path2D.Double();
    for (int i = 0; i < 6; i++) { double a = Math.PI / 6 + i * Math.PI / 3 - Math.PI / 2; double x = c.getX() + r * Math.cos(a), y = c.getY() + r * Math.sin(a); if (i == 0) p.moveTo(x, y); else p.lineTo(x, y); }
    p.closePath(); return p;
  }
}
