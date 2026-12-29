package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;

/** Core MapButtons and PiecesList: the map switches (order, hit test, greyed buttons not pressed) and the Game pieces
 *  list (layout, zoom, fit, text). Headless. Run: java ccue.ui.MapButtonsTest (ALL OK). */
public final class MapButtonsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    java.util.List<MapButtons.Kind> pressed = new ArrayList<>();
    MapButtons.Host h = new MapButtons.Host() {
      public void press(MapButtons.Kind k) { pressed.add(k); }
      public boolean enabled(MapButtons.Kind k) { return k != MapButtons.Kind.SAVE_LIST; }
      public String tip(MapButtons.Kind k) { return k.name(); }
    };
    MapButtons b = new MapButtons(h, MapButtons.Kind.SWAP, MapButtons.Kind.VIEW, MapButtons.Kind.LIST, MapButtons.Kind.SAVE_LIST);
    check(b.height() == 3 * MapButtons.STEP + MapButtons.H + 2, "height");
    check(b.at(new Point(10, 10)) == MapButtons.Kind.SWAP && b.at(new Point(10, MapButtons.STEP + 5)) == MapButtons.Kind.VIEW, "hit test");
    check(b.at(new Point(10, MapButtons.H + 1)) == null && b.at(new Point(MapButtons.W + 2, 5)) == null, "gaps hit nothing");
    BufferedImage im = new BufferedImage(40, b.height(), BufferedImage.TYPE_INT_ARGB);
    b.setSize(40, b.height()); Graphics2D g = im.createGraphics(); b.paint(g); g.dispose();
    check((im.getRGB(14, 14) >>> 24) != 0, "drawn");
    for (MapButtons.Kind k : new MapButtons.Kind[] { MapButtons.Kind.LIST, MapButtons.Kind.SAVE_LIST }) {
      int y = Arrays.asList(b.kinds()).indexOf(k) * MapButtons.STEP + 10;
      java.awt.event.MouseEvent e = new java.awt.event.MouseEvent(b, java.awt.event.MouseEvent.MOUSE_PRESSED, 0, java.awt.event.InputEvent.BUTTON1_DOWN_MASK, 10, y, 1, false, java.awt.event.MouseEvent.BUTTON1);
      for (java.awt.event.MouseListener l : b.getMouseListeners()) l.mousePressed(e);
    }
    check(pressed.equals(Collections.singletonList(MapButtons.Kind.LIST)), "a greyed button is not pressed: " + pressed);

    PiecesList p = new PiecesList();
    PiecesList.Group side = new PiecesList.Group("French", Color.BLUE, true), row = new PiecesList.Group("Line", Color.BLACK, false);
    BufferedImage pic = new BufferedImage(60, 122, BufferedImage.TYPE_INT_RGB);
    for (int i = 0; i < 30; i++) row.entries.add(new PiecesList.Entry(pic, null, i + 1, "tip").asBlock().named("Unit " + i));
    PiecesList.Entry ld = new PiecesList.Entry(null, "Leader", 2, "Leaders"); ld.names = Arrays.asList("Ney", "Murat"); row.entries.add(ld.named("Leader"));
    p.groups.add(side); p.groups.add(row);
    Graphics2D m = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics();
    int narrow = p.layout(m, 300, null), wide = p.layout(m, 1200, null);
    check(narrow > wide, "rows wrap in a narrow pane: " + narrow + " vs " + wide);
    String t = p.text(Arrays.asList("Pieces", "X01 Test"), (title, n) -> n + " Leaders of " + title);
    check(t.contains("  3 \u00d7 Unit 2") && t.contains("2 Leaders of Line:") && t.contains("Murat"), "text list:\n" + t);
    double z = PiecesList.zoom; p.zoomBy(100); check(PiecesList.zoom == PiecesList.MAX && !p.canZoomIn(), "zoom capped");
    p.zoomBy(0.0001); check(PiecesList.zoom == PiecesList.MIN && !p.canZoomOut(), "zoom floor"); PiecesList.zoom = z;
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
