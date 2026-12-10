package ccue.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** CloseUpCamera's two modes (core v0.34.0): the zoom sets the view and gives it back; the vignette leaves the view
 *  alone, grows in beside the battle away from the crowd, holds and fades out. Prints ALL OK. */
public class CloseUpTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  static long now = 1000;
  static double[] view = { 1.5, -40, 10 };
  static int repaints;
  static final CloseUpCamera.View V = new CloseUpCamera.View() {
    public double zoom() { return view[0]; } public double panX() { return view[1]; } public double panY() { return view[2]; }
    public void set(double z, double x, double y) { view = new double[] { z, x, y }; }
    public int width() { return 1200; } public int height() { return 800; }
    public double boardW() { return 1300; } public double boardH() { return 900; } public double hexR() { return 50; }
    public void repaint() { repaints++; }
  };
  public static void main(String[] a) {
    CloseUpCamera.clock = () -> now;
    CloseUpCamera cam = new CloseUpCamera(V, null);
    cam.timer().stop();
    Point2D u = new Point2D.Double(600, 450), t = new Point2D.Double(690, 450);

    // the zoom, as before
    cam.start(u, t, 500); cam.timer().stop();
    now += CloseUpCamera.IN_MS; cam.tick();
    check(view[0] > 1.5 && cam.active(), "zoom: the map is zoomed in (" + String.format("%.2f", view[0]) + ")");
    now += 500 + CloseUpCamera.HOLD_MS + 1; cam.tick(); now += CloseUpCamera.OUT_MS + 1; cam.tick();
    check(!cam.active() && Math.abs(view[0] - 1.5) < 1e-9 && Math.abs(view[1] + 40) < 1e-9, "zoom: the player's view comes back");

    // the vignette
    cam.mode = CloseUpCamera.Mode.VIGNETTE;
    cam.start(u, t, 500); cam.timer().stop();
    check(cam.active() && cam.vignetteShown() == 0, "vignette: starts at nothing");
    now += CloseUpCamera.IN_MS / 2; cam.tick();
    double half = cam.vignetteShown();
    check(half > 0.2 && half < 0.8, "vignette: grows in (" + String.format("%.2f", half) + ")");
    now += CloseUpCamera.IN_MS; cam.tick();
    check(cam.vignetteShown() == 1 && cam.closing(), "vignette: fully shown, holding");
    check(view[0] == 1.5 && view[1] == -40 && view[2] == 10, "vignette: the map stays at the player's view");
    cam.cancel();
    check(cam.active(), "vignette: a wheel or drag does not end it (the map is the player's)");
    // paint: the scene is asked for the close-up's view, inside a circle beside the battle
    BufferedImage img = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = img.createGraphics();
    double[] asked = new double[4];
    cam.paintVignette(g, (gg, z, px, py, w, h) -> { asked[0] = z; asked[1] = w; gg.setColor(Color.RED); gg.fillRect(0, 0, w, h); });
    g.dispose();
    // sized by the circle: about vignetteHexes hexes across, whatever the map's shape (an Epic board twice as wide)
    double[] wide = CloseUpCamera.inset(u, t, 300, 2600, 900, 50, 3.5);
    double scWide = Math.min(300 / 2600.0, 300 / 900.0) * wide[0];
    check(Math.abs(300 / scWide - 350) < 1, "vignette: 3.5 hexes across on a wide board (" + Math.round(300 / scWide) + " board units)");
    double[] far = CloseUpCamera.inset(new Point2D.Double(100, 100), new Point2D.Double(500, 100), 300, 1300, 900, 50, 3.5);
    check(Math.abs(300 / (Math.min(300 / 1300.0, 300 / 900.0) * far[0]) - 600) < 1, "vignette: wider when the units are further apart");
    check(asked[0] > 1.5 && asked[1] >= 140, "vignette: the scene is painted at a close zoom (" + String.format("%.2f", asked[0]) + ", " + (int) asked[1] + " px)");
    Point2D su = cam.toScreen(u), st = cam.toScreen(t);
    int red = 0; for (int y = 0; y < 800; y += 4) for (int x = 0; x < 1200; x += 4) if ((img.getRGB(x, y) & 0xffffff) == 0xff0000) red++;
    check(red > 500, "vignette: drawn (" + red + " red samples)");
    check((img.getRGB((int) ((su.getX() + st.getX()) / 2), (int) su.getY()) & 0xffffff) != 0xff0000, "vignette: the battle itself stays in view");
    // placement: away from a crowded side, inside the map
    Ellipse2D free = CloseUpCamera.placeVignette(su, st, 40, 1200, 800, 1 / 3.0, null);
    Ellipse2D away = CloseUpCamera.placeVignette(su, st, 40, 1200, 800, 1 / 3.0, s -> s.getBounds2D().getCenterX() > su.getX() ? 5 : 0);
    check(away.getCenterX() < su.getX(), "vignette: placed on the side with fewer pieces");
    check(free.getX() >= 0 && free.getMaxX() <= 1200 && free.getY() >= 0 && free.getMaxY() <= 800, "vignette: kept inside the map");
    Ellipse2D corner = CloseUpCamera.placeVignette(new Point2D.Double(20, 20), new Point2D.Double(60, 20), 40, 1200, 800, 1 / 3.0, null);
    check(corner.getMinX() >= 0 && corner.getMinY() >= 0 && !corner.contains(20, 20), "vignette: a battle in the corner, still inside and not covered");
    // the hold, then the fade
    now += 500 + CloseUpCamera.HOLD_MS + 1; cam.tick();
    check(cam.returning(), "vignette: fades after the fire and the hold");
    now += CloseUpCamera.OUT_MS + 1; cam.tick();
    check(!cam.active() && cam.vignetteShown() == 0, "vignette: gone");
    check(view[0] == 1.5 && view[1] == -40, "vignette: the view never moved");
    // a retreat starts the fade
    cam.start(u, t, 500); cam.timer().stop(); now += CloseUpCamera.IN_MS + 1; cam.tick();
    cam.retreat(now); now += 1; cam.tick();
    check(cam.returning(), "vignette: a retreat fades it as the unit moves");
    // the duel panel: two halves, each painted with its own unit in the middle, beside the battle, never over a hex
    now += 5000; cam.tick(); cam.tick();
    cam.mode = CloseUpCamera.Mode.DUEL;
    java.util.List<Boolean> named = new java.util.ArrayList<>();
    cam.duelName = att -> { named.add(att); return att ? "Attacker unit" : "Defender unit"; };
    cam.duelCaption = () -> "Ranged fire, range 3";
    Point2D far2 = new Point2D.Double(870, 450);
    cam.start(u, far2, 500); cam.timer().stop(); now += CloseUpCamera.IN_MS + 1; cam.tick();
    check(view[0] == 1.5 && view[1] == -40, "duel: the map stays at the player's view");
    BufferedImage im2 = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = im2.createGraphics();
    java.util.List<double[]> halves = new java.util.ArrayList<>();
    cam.paintVignette(g2, (gg, z, px, py, w, h) -> halves.add(new double[] { z, px, py, w, h }));
    g2.dispose();
    check(halves.size() == 2, "duel: the scene is painted twice, one half each (" + halves.size() + ")");
    if (halves.size() == 2) {
      double[] h0 = halves.get(0), h1 = halves.get(1);
      double fit = Math.min(h0[3] / 1300, h0[4] / 900), sc = fit * h0[0];
      double cx0 = (h0[3] - 1300 * sc) / 2 + h0[1], cx1 = (h1[3] - 1300 * sc) / 2 + h1[1];
      check(Math.abs(cx0 + u.getX() * sc - h0[3] / 2) < 1 && Math.abs(cx1 + far2.getX() * sc - h1[3] / 2) < 1, "duel: attacker centred on the left, defender on the right");
      check(Math.abs(h0[3] / h0[4] * 2 - 1.9) < 0.05, "duel: the panel is 1.9 times as wide as it is tall");
      check(900 * 0 + 2 * 50 * sc > h0[4] * 0.7, "duel: the hex fills most of its half");
    }
    check(named.contains(true) && named.contains(false), "duel: the game's names asked for both halves");
    Point2D sa = cam.toScreen(u), sb = cam.toScreen(far2);
    double hexPx = 50 * Math.min(1200 / 1300.0, 800 / 900.0) * 1.5;
    Rectangle2D pr = CloseUpCamera.placeDuel(sa, sb, hexPx, 1200, 800, 0.5, 1.9, null);
    check(!pr.contains(sa) && !pr.contains(sb) && pr.getMinX() >= 0 && pr.getMaxX() <= 1200 && pr.getMaxY() <= 800, "duel: beside the battle, inside the map, over neither hex");
    Rectangle2D up = CloseUpCamera.placeDuel(sa, sb, hexPx, 1200, 800, 0.5, 1.9, sh -> sh.getBounds2D().getCenterY() > sa.getY() ? 9 : 0);
    check(up.getMaxY() < sa.getY(), "duel: on the emptier side");
    now += 500 + CloseUpCamera.HOLD_MS + 1; cam.tick(); now += CloseUpCamera.OUT_MS + 1; cam.tick();
    check(!cam.active(), "duel: grows, holds and goes like the vignette");
    // the duel close to a fight in a corner (CCA 0.1.141, Issus: the panel went to the top edge, far from a fight in the
    // lower right), off the game's dice, and steady once placed
    Point2D ia = new Point2D.Double(950, 640), ib = new Point2D.Double(1040, 640);
    Rectangle2D dd = new Rectangle2D.Double(880, 690, 200, 80);
    java.util.function.ToDoubleFunction<Shape> busyLeft = sh -> sh.getBounds2D().getCenterX() < 500 ? 3 : 0;
    Rectangle2D near = CloseUpCamera.placeDuel(ia, ib, hexPx, 1200, 800, 0.5, 1.9, busyLeft, java.util.Collections.singletonList(dd));
    double gapY = Math.max(0, (640 - hexPx * 1.1) - near.getMaxY()), gapX = Math.max(0, near.getMinX() - (1040 + hexPx * 1.1));
    check(Math.hypot(gapX, gapY) < hexPx * 1.5 && !near.intersects(dd), "duel: snug beside a fight in a corner, off the dice (" + near + ")");
    check(CloseUpCamera.placeDuel(ia, ib, hexPx, 1200, 800, 0.5, 1.9, null).intersects(ia.getX() - hexPx, ia.getY() - hexPx, hexPx * 2, hexPx * 2) == false, "duel: still over neither hex");
    cam.mode = CloseUpCamera.Mode.DUEL; cam.start(u, far2, 500); cam.timer().stop();
    java.util.List<Shape> dl = new java.util.ArrayList<>();
    Rectangle2D d1 = cam.steadyDuel(sa, sb, hexPx, 1200, 800, dl);
    dl.add(new Rectangle2D.Double(d1.getMaxX() - 10, d1.getMinY() - 30, 60, 40));   // dice at its corner
    check(cam.steadyDuel(sa, sb, hexPx, 1200, 800, dl).equals(d1), "duel: stays put when the dice arrive at its edge");
    dl.add(new Rectangle2D.Double(d1.getCenterX() - 20, d1.getCenterY() - 20, 40, 40));
    check(!cam.steadyDuel(sa, sb, hexPx, 1200, 800, dl).equals(d1), "duel: moves when a shape covers its middle");
    now += 500 + CloseUpCamera.IN_MS + CloseUpCamera.HOLD_MS + CloseUpCamera.OUT_MS + 10; cam.tick(); cam.tick();
    // the span (Mark, 22 Nov 2026: "Make them a single image!!!"): one view of the ground between the two, never mirrored
    {
      Point2D att = new Point2D.Double(690, 450), def = new Point2D.Double(600, 450);   // the attacker to the right
      cam.mode = CloseUpCamera.Mode.SPAN; named.clear();
      cam.start(att, def, 500); cam.timer().stop(); now += CloseUpCamera.IN_MS + 1; cam.tick();
      java.util.List<double[]> views = new java.util.ArrayList<>();
      BufferedImage im5 = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g5 = im5.createGraphics(); g5.setColor(new Color(90, 120, 70)); g5.fillRect(0, 0, 1200, 800);
      cam.paintVignette(g5, (gg, z, px, py, w, h) -> { views.add(new double[] { z, px, py, w, h }); gg.setColor(new Color(140, 170, 110)); gg.fillRect(0, 0, w, h);
        double f = Math.min(w / 1300.0, h / 900.0), sc = f * z, ox = (w - 1300 * sc) / 2 + px, oy = (h - 900 * sc) / 2 + py;
        gg.setColor(new Color(170, 40, 40)); gg.fillOval((int) (att.getX() * sc + ox - 30), (int) (att.getY() * sc + oy - 30), 60, 60);
        gg.setColor(new Color(40, 60, 170)); gg.fillOval((int) (def.getX() * sc + ox - 30), (int) (def.getY() * sc + oy - 30), 60, 60); });
      g5.dispose();
      if (a.length > 1) try { javax.imageio.ImageIO.write(im5, "png", new java.io.File(a[1])); } catch (Exception e) { }
      check(views.size() == 1, "span: one picture (" + views.size() + ")");
      check(named.contains(true) && named.contains(false), "span: a name for each");
      double[] sv = views.get(0); double f = Math.min(sv[3] / 1300, sv[4] / 900), sc = f * sv[0];
      double ox = (sv[3] - 1300 * sc) / 2 + sv[1], oy = (sv[4] - 900 * sc) / 2 + sv[2];
      double ax = att.getX() * sc + ox, dx = def.getX() * sc + ox, ay = att.getY() * sc + oy;
      check(ax > dx, "span: the attacker on the right, as on the map");
      check(Math.abs((ax + dx) / 2 - sv[3] / 2) < 1 && Math.abs(ay - sv[4] / 2) < 1, "span: centred between the two");
      check(sv[3] / sv[4] > 1.4, "span: wide for neighbours side by side (" + String.format("%.2f", sv[3] / sv[4]) + ")");
      check(ax - dx > sv[3] * 0.3 && ax + 50 * sc < sv[3] && dx - 50 * sc > 0, "span: both hexes fill it, with ground round them");
      double diag = CloseUpCamera.spanAspect(new Point2D.Double(600, 450), new Point2D.Double(645, 528), 50, 1.9);
      check(diag < 1.3, "span: nearer square for diagonal neighbours (" + String.format("%.2f", diag) + ")");
      now += 500 + CloseUpCamera.HOLD_MS + 1; cam.tick(); now += CloseUpCamera.OUT_MS + 1; cam.tick();
      check(!cam.active(), "span: grows, holds and goes like the others");
    }
    // the pair: two panels, each beside its own hex, over neither hex nor each other nor the game's dice
    cam.mode = CloseUpCamera.Mode.PAIR; named.clear();
    Rectangle2D dice = new Rectangle2D.Double(sa.getX() - 40, sa.getY() + hexPx * 1.2, 220, 90);
    cam.avoid = () -> java.util.Collections.singletonList(dice);
    cam.start(u, far2, 500); cam.timer().stop(); now += CloseUpCamera.IN_MS + 1; cam.tick();
    BufferedImage im3 = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g3 = im3.createGraphics(); g3.setColor(new Color(90, 120, 70)); g3.fillRect(0, 0, 1200, 800);
    g3.setColor(new Color(200, 60, 40, 160)); g3.fill(dice);
    java.util.List<double[]> pics = new java.util.ArrayList<>();
    cam.paintVignette(g3, (gg, z, px, py, w, h) -> { pics.add(new double[] { z, px, py, w, h }); gg.setColor(new Color(140, 170, 110)); gg.fillRect(0, 0, w, h); gg.setColor(Color.DARK_GRAY); gg.fillOval(w / 2 - 30, h / 2 - 30, 60, 60); });
    g3.dispose();
    if (a.length > 0) try { javax.imageio.ImageIO.write(im3, "png", new java.io.File(a[0])); } catch (Exception e) { }
    check(pics.size() == 2, "pair: one picture per combatant (" + pics.size() + ")");
    check(named.contains(true) && named.contains(false), "pair: a name over each");
    double ph = 800 * 0.34, pw = ph * 1.15, tag = 24;
    Rectangle2D[] two = CloseUpCamera.placePair(sa, sb, hexPx, 1200, 800, pw, ph, tag, null, java.util.Collections.singletonList(dice));
    double rr = hexPx * 1.1;
    boolean clear = true; for (Rectangle2D r : two) for (Point2D p : new Point2D[] { sa, sb }) if (r.intersects(p.getX() - rr, p.getY() - rr, rr * 2, rr * 2)) clear = false;
    check(clear, "pair: neither panel over either hex");
    check(!two[0].intersects(two[1]), "pair: the panels are separate");
    check(!two[0].intersects(dice) && !two[1].intersects(dice), "pair: off the dice");
    check(two[0].getCenterX() < two[1].getCenterX() + 1 && two[0].getCenterX() < (sa.getX() + sb.getX()) / 2 + pw, "pair: each near its own hex (attacker " + (int) two[0].getCenterX() + ", defender " + (int) two[1].getCenterX() + ")");
    for (Rectangle2D r : two) check(r.getMinX() >= 0 && r.getMaxX() <= 1200 && r.getMinY() >= 0 && r.getMaxY() <= 800, "pair: inside the map");
    // a defender off the screen to the right: its panel at the right edge, the attacker's still beside his hex
    Point2D off = new Point2D.Double(1500, 300);
    Rectangle2D[] edge = CloseUpCamera.placePair(sa, off, hexPx, 1200, 800, pw, ph, tag, null, null);
    check(edge[1].getMaxX() > 1200 - 10 && Math.abs(edge[1].getCenterY() - 300) < ph, "pair: an off-screen hex's panel at the nearest edge (" + edge[1] + ")");
    check(!edge[0].intersects(edge[1]), "pair: still separate");
    Point2D below = new Point2D.Double(600, 1100);
    Rectangle2D[] edge2 = CloseUpCamera.placePair(sa, below, hexPx, 1200, 800, pw, ph, tag, null, null);
    check(edge2[1].getMaxY() > 800 - 10, "pair: below the screen, at the bottom edge");
    // closer (Mark, 22 Nov 2026: "a little closer to the affected hexes"): each panel's centre within about 2.5 hexes
    // of its own hex, even with dice clipping one side; dice only at a panel's edge cost far less than over its middle
    for (Rectangle2D r : two) { double d = Math.min(r.getCenterX() == 0 ? 1e9 : Math.hypot(r.getCenterX() - sa.getX(), r.getCenterY() - sa.getY()), Math.hypot(r.getCenterX() - sb.getX(), r.getCenterY() - sb.getY()));
      check(d < hexPx * 2.5 + pw / 2, "pair: snug beside its hex (" + (int) d + " px, hex " + (int) hexPx + ")"); }
    Rectangle2D panel = new Rectangle2D.Double(100, 100, 300, 260);
    check(CloseUpCamera.avoidCost(new Rectangle2D.Double(380, 300, 100, 100), panel) < 200 && CloseUpCamera.avoidCost(new Rectangle2D.Double(220, 200, 60, 60), panel) >= 800,
        "pair: dice clipping a corner cost little, over the middle the most");
    // steady ("once a combat is on screen, leave it in place and let it update"): the dice arriving do not move the panels
    java.util.List<Shape> later = new java.util.ArrayList<>();
    cam.avoid = () -> later;
    Rectangle2D[] p1 = cam.steadyPair(sa, sb, hexPx, 1200, 800, pw, ph, tag, later);
    Rectangle2D clip = new Rectangle2D.Double(p1[0].getMaxX() - 10, p1[0].getMaxY() - 10, 60, 40);   // dice at a corner
    later.add(clip);
    Rectangle2D[] p2 = cam.steadyPair(sa, sb, hexPx, 1200, 800, pw, ph, tag, later);
    check(p2[0].equals(p1[0]) && p2[1].equals(p1[1]), "pair: stays put when the dice arrive at its edge");
    later.add(new Rectangle2D.Double(p1[1].getCenterX() - 20, p1[1].getCenterY() - 20, 40, 40));   // a volley over a middle
    Rectangle2D[] p3 = cam.steadyPair(sa, sb, hexPx, 1200, 800, pw, ph, tag, later);
    check(!p3[1].equals(p1[1]), "pair: moves when a shape covers a panel's middle");
    Rectangle2D[] p4 = cam.steadyPair(sa, sb, hexPx, 1000, 800, pw, ph, tag, later);
    check(p4 != p3, "pair: placed again for a new window size");
    // a long name over a panel at the right edge stays inside the window (CCA 0.1.137)
    BufferedImage im4 = new BufferedImage(400, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g4 = im4.createGraphics(); g4.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
    CloseUpCamera.label(g4, "Macedonian Medium Cavalry unit", 390, 40, 1000, false, 400, 100);
    g4.dispose();
    int rightmost = -1, leftmost = 400; for (int x = 0; x < 400; x++) for (int y = 0; y < 100; y++) if ((im4.getRGB(x, y) >>> 24) != 0) { rightmost = Math.max(rightmost, x); leftmost = Math.min(leftmost, x); }
    check(rightmost <= 396 && rightmost > 300 && leftmost >= 4, "pair: a name at the right edge kept inside the window (" + leftmost + ".." + rightmost + ")");
    now += 500 + CloseUpCamera.HOLD_MS + 1; cam.tick(); now += CloseUpCamera.OUT_MS + 1; cam.tick();
    check(!cam.active(), "pair: grows, holds and goes like the others");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
