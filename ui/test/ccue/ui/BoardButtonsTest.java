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
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static Point center(int w, int i) { Rectangle r = BoardButtons.at(w, i); return new Point(r.x + r.width / 2, r.y + r.height / 2); }
}
