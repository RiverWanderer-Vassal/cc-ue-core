package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** The full set of map buttons: slots, what is shown, hits and hover keys. Headless. Run: java ccue.ui.BoardButtonsTest. */
public class BoardButtonsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BoardButtons.State s = new BoardButtons.State();
    int w = 800;
    check(BoardButtons.hitAll(w, center(w, BoardButtons.SLOT_COMMENT), s) == -1, "comment hidden without an action");
    s.comment = true; s.los = true; s.photo = BoardButtons.PHOTO_READY;
    check(BoardButtons.hitAll(w, center(w, BoardButtons.SLOT_COMMENT), s) == BoardButtons.SLOT_COMMENT, "comment hit");
    check(BoardButtons.hitAll(w, center(w, BoardButtons.SLOT_LOS), s) == BoardButtons.SLOT_LOS, "los hit");
    check(BoardButtons.hitAll(w, center(w, BoardButtons.SLOT_VIDEO), s) == -1, "video hidden before the end");
    check(BoardButtons.hitAll(w, center(w, BoardButtons.ZOOM_IN), s) == BoardButtons.ZOOM_IN, "zoom in");
    check("ui.mapTip.los".equals(BoardButtons.tipKey(BoardButtons.SLOT_LOS, s)), "los tip");
    s.losOn = true; s.windowOpen = true; s.photo = BoardButtons.PHOTO_TAKEN;
    check("ui.mapTip.losOff".equals(BoardButtons.tipKey(BoardButtons.SLOT_LOS, s)), "los off tip");
    check("ui.mapTip.windowBack".equals(BoardButtons.tipKey(BoardButtons.WINDOW, s)), "window back tip");
    check("ui.mapTip.photoTaken".equals(BoardButtons.tipKey(BoardButtons.SLOT_PHOTO, s)), "photo taken tip");
    s.video = true;
    BufferedImage im = new BufferedImage(w, 400, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); BoardButtons.paintAll(g, w, s); g.dispose();
    Point v = center(w, BoardButtons.SLOT_VIDEO);
    check((im.getRGB(v.x, v.y) >>> 24) > 0, "video painted");
    { BoardButtons.State d = new BoardButtons.State(); Point dp = center(w, BoardButtons.SLOT_DICE);
      check(BoardButtons.hitAll(w, dp, d) == -1, "no dice button by default");
      d.dice = true;
      check(BoardButtons.hitAll(w, dp, d) == BoardButtons.SLOT_DICE, "dice hit");
      check("ui.diceTray.title".equals(BoardButtons.tipKey(BoardButtons.SLOT_DICE, d)), "dice tip");
      check(BoardButtons.at(w, BoardButtons.SLOT_DICE).y > BoardButtons.at(w, BoardButtons.SLOT_VIDEO).y, "dice below video");
      Rectangle r = BoardButtons.at(w, BoardButtons.SLOT_DICE);
      BufferedImage a1 = new BufferedImage(w, 400, BufferedImage.TYPE_INT_ARGB), a2 = new BufferedImage(w, 400, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g1 = a1.createGraphics(); BoardButtons.paintAll(g1, w, d); g1.dispose();
      d.diceOn = true; Graphics2D g2 = a2.createGraphics(); BoardButtons.paintAll(g2, w, d); g2.dispose();
      check((a1.getRGB(r.x + 15, r.y + 2) >>> 24) > 100, "dice painted");
      check(a1.getRGB(r.x + 2, r.y + 15) != a2.getRGB(r.x + 2, r.y + 15), "dice lit while the tray is open");
      java.util.List<java.awt.geom.Rectangle2D> rs = java.util.List.of(new java.awt.geom.Rectangle2D.Double(0, 0, 10, 10), new java.awt.geom.Rectangle2D.Double(5, 5, 10, 10));
      check(EdgeBanners.at(rs, 7, 7) == 1, "edge banner: top of a stack first");
      check(EdgeBanners.at(rs, 2, 2) == 0 && EdgeBanners.at(rs, 30, 30) == -1, "edge banner hit"); }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static Point center(int w, int i) { Rectangle r = BoardButtons.at(w, i); return new Point(r.x + r.width / 2, r.y + r.height / 2); }
}
