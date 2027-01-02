package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** Core BannerTrack: slot kinds, order, the line before held banners, empty slots, hover text. Headless (paints to an image). */
public final class BannerTrackTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static BufferedImage img(Color c) { BufferedImage b = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB); Graphics2D g = b.createGraphics(); g.setColor(c); g.fillRect(0, 0, 20, 20); g.dispose(); return b; }

  public static void main(String[] a) {
    BufferedImage block = img(Color.RED), tile = img(Color.GREEN), flag = img(Color.YELLOW);
    List<BannerTrack.Slot> won = new ArrayList<>(Arrays.asList(
        BannerTrack.Slot.unit(block, null, "3", "Turn 2", "French Line Infantry (3 blocks)"),
        BannerTrack.Slot.unit(block, Color.BLUE, null, "Turn 3", "Leader Wellington"),
        BannerTrack.Slot.objective(tile, "Turn 4", "Objective: Hougoumont"),
        BannerTrack.Slot.banner("Turn 5", "A unit exited the far edge")));
    List<BannerTrack.Slot> held = Collections.singletonList(BannerTrack.Slot.held(tile, "La Haye Sainte", "Held now: La Haye Sainte"));
    BannerTrack.Host h = new BannerTrack.Host() {
      @Override public String title() { return "British Victory Banners"; }
      @Override public Color sideColor() { return new Color(180, 40, 40); }
      @Override public int needed() { return 8; }
      @Override public List<BannerTrack.Slot> won() { return won; }
      @Override public List<BannerTrack.Slot> held() { return held; }
      @Override public BufferedImage banner() { return flag; }
    };
    BannerTrack t = new BannerTrack(h);
    t.setSize(t.preferredWidth(), 168);
    check(t.preferredWidth() == 24 + 9 * 62, "width from needed: " + t.preferredWidth());
    BufferedImage out = new BufferedImage(t.getWidth(), 168, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = out.createGraphics(); t.paint(g); g.dispose();
    check(t.at.size() == 5, "a hover slot per banner won or held: " + t.at.size());
    check(t.tips.get(0).contains("Line Infantry") && t.tips.get(4).contains("La Haye Sainte"), "tips in order");
    int[] lay = BannerTrack.layout(t.getWidth(), 168, 8, 14);
    check(t.at.get(4).x - t.at.get(3).x == lay[0] + 6 + 14, "the line before held banners: " + (t.at.get(4).x - t.at.get(3).x));
    Rectangle c0 = t.at.get(0), c3 = t.at.get(3);
    check(out.getRGB(c0.x + c0.width / 2, c0.y + c0.height / 2) == Color.RED.getRGB(), "unit block drawn");
    check(out.getRGB(c3.x + c3.width / 2, c3.y + c3.height / 2) == Color.YELLOW.getRGB(), "banner slot shows the side's banner");
    Rectangle c2 = t.at.get(2);
    check(out.getRGB(c2.x + c2.width / 4 + 2, c2.y + c2.height / 4 + 2) == Color.GREEN.getRGB(), "objective tile drawn");
    check(out.getRGB(c2.x + c2.width * 3 / 4, c2.y + c2.height * 3 / 4) == Color.YELLOW.getRGB(), "objective carries the banner in its corner");
    // a unit with no art draws nothing (not the banner)
    won.set(0, BannerTrack.Slot.unit(null, null, null, null, "x"));
    out = new BufferedImage(t.getWidth(), 168, BufferedImage.TYPE_INT_ARGB); g = out.createGraphics(); t.paint(g); g.dispose();
    check(out.getRGB(c0.x + c0.width / 2, c0.y + c0.height / 2) != Color.YELLOW.getRGB(), "a unit without art never shows the banner");
    // headless: toggle does nothing; with a display: the window opens, and a second toggle closes it
    BannerTrack.toggle(null, null, ccue.engine.Side.TOP, h);
    if (GraphicsEnvironment.isHeadless()) check(!BannerTrack.isOpen(ccue.engine.Side.TOP), "headless: no window");
    else {
      check(BannerTrack.isOpen(ccue.engine.Side.TOP), "a display: the window opens");
      BannerTrack.toggle(null, null, ccue.engine.Side.TOP, h);
      check(!BannerTrack.isOpen(ccue.engine.Side.TOP), "a second toggle closes it");
      BannerTrack.closeAll();
    }
    {   // a block lying on the track shows its bottom edge: thickness below the face and on its right, nothing above (Medieval issue 231)
      java.awt.image.BufferedImage art = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_ARGB);
      java.awt.Graphics2D ag = art.createGraphics(); ag.setColor(new java.awt.Color(200, 60, 60)); ag.fillRect(0, 0, 100, 100); ag.setColor(new java.awt.Color(40, 90, 200)); ag.fillRect(0, 12, 88, 88); ag.dispose();
      java.awt.image.BufferedImage lf = new java.awt.image.BufferedImage(120, 120, java.awt.image.BufferedImage.TYPE_INT_ARGB);
      java.awt.Graphics2D o = lf.createGraphics(); BannerTrack.drawLaidFlat(o, art, new java.awt.Rectangle(0, 0, 120, 120), 0.12, 0.16); o.dispose();
      int topY = -1, faceBottom = -1, lowest = -1;
      for (int y = 0; y < 120; y++) { int c = lf.getRGB(60, y); if ((c >>> 24) == 0) continue; if (topY < 0) topY = y; lowest = y; if ((c & 0xff) > 150) faceBottom = y; }
      check(topY >= 0 && (lf.getRGB(60, topY) & 0xff) > 150, "laid flat: the face is the topmost thing drawn (no top edge above it)");
      check(lowest > faceBottom + 3, "laid flat: the thickness shows below the face");
    }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);   // never left running on a window (review, 1 Jan 2027)
  }
}
