package ccue.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Set;

/** CardLanding: a command card lands and waits for a click; auto cards go in turn; marker cards stay on their piece till the roll. Headless. */
public class CardLandingTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static class L extends CardLanding<String, CardLanding.Play<String>> {
    int rolls = 0; boolean anim = true;
    @Override protected double boardW() { return 1000; }
    @Override protected double boardH() { return 600; }
    @Override protected double hexR() { return 50; }
    @Override protected boolean down(String s) { return s.equals("BOTTOM"); }
    @Override protected Color sideColor(String s) { return Color.RED; }
    @Override protected double placeX(CardLanding.Play<String> p, Set<Long> used) { return 300; }
    @Override protected Point2D pieceCentre(CardLanding.Play<String> p) { return new Point2D.Double(700, 300); }
    @Override protected int rolls() { return rolls; }
    @Override protected boolean animate() { return anim; }
    @Override protected String acknowledgeText() { return "Click to put it away"; }
    @Override protected void repaint() { }
  }
  static void paint(L l) { BufferedImage im = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics(); l.paint(g); g.dispose(); }

  public static void main(String[] a) {
    BufferedImage card = new BufferedImage(62, 87, BufferedImage.TYPE_INT_ARGB);
    L l = new L(); long t = 1_000_000; CardLanding.clock = t;
    CardLanding.Play<String> p = new CardLanding.Play<>(card, "BOTTOM", true); p.t0 = t; l.plays.add(p);
    paint(l);
    Rectangle2D r0 = l.rects.get(p);
    check(r0 != null && r0.getCenterY() > 300, "on its way in from the bottom edge: " + r0);
    CardLanding.clock = t + CardLanding.FLY_MS + 10; paint(l);
    Rectangle2D r = l.rects.get(p);
    check(r != null && Math.abs(r.getCenterX() - 300) < 1 && Math.abs(r.getCenterY() - 300) < 1, "landed at its place: " + r);
    check(p.landed != null, "landed noted");
    CardLanding.clock = t + 60_000; l.tick();
    check(l.plays.contains(p), "a command card waits for its click");
    Point at = new Point((int) r.getCenterX(), (int) r.getCenterY());
    check(l.grab(r.getCenterX(), r.getCenterY(), at), "a press picks it up");
    l.release(at);
    check(p.offAt > 0, "a click sends it off");
    CardLanding.clock = t + 60_000 + CardLanding.OFF_MS + 5; l.tick();
    check(!l.plays.contains(p), "gone once off");

    // auto cards go by themselves, one after another
    long t2 = t + 100_000; CardLanding.clock = t2;
    CardLanding.Play<String> a1 = new CardLanding.Play<>(card, "TOP", true), a2 = new CardLanding.Play<>(card, "TOP", true);
    a1.auto = a2.auto = true; a1.t0 = t2; a2.t0 = t2; l.plays.add(a1); l.plays.add(a2);
    l.release(t2);
    check(a1.autoOffAt >= t2 + CardLanding.FLY_MS + CardLanding.HOLD_MS, "held to be read: " + (a1.autoOffAt - t2));
    check(a2.autoOffAt >= a1.autoOffAt + CardLanding.OFF_MS, "the second goes after the first");
    CardLanding.clock = a1.autoOffAt + 1; l.tick();
    check(a1.offAt > 0 && a2.offAt == 0, "first off, second still waiting");

    // a marker card on a unit in combat stays till the roll
    l.plays.clear(); long t3 = t2 + 100_000; CardLanding.clock = t3;
    CardLanding.Play<String> m = new CardLanding.Play<>(card, "TOP", false); m.t0 = t3; m.pieceId = 4; m.shrink = true; m.rollsAt = 0; l.plays.add(m);
    CardLanding.clock = t3 + 10_000; l.tick(); paint(l);
    check(l.plays.contains(m) && l.rects.get(m) != null && l.rects.get(m).getWidth() < 30, "on its unit, small, until the roll");
    l.rolls = 1; l.tick();
    check(!l.plays.contains(m), "gone after the roll");
    // held beside its piece: the line to it and the outline round it are drawn through the board's plane (v0.249.2), the card is not
    int[] ring = { 0, 0 };
    L f = new L() {
      @Override protected Shape pieceRing(Point2D c) { return new Ellipse2D.Double(c.getX() - 46, c.getY() - 46, 92, 92); }
      @Override protected Graphics2D onBoardPlane(Graphics2D g) { ring[0]++; Graphics2D b = (Graphics2D) g.create(); b.translate(0, 200); return b; }
    };
    CardLanding.Play<String> k = new CardLanding.Play<>(card, "TOP", false); k.t0 = t3; k.pieceId = 4; k.shrink = true; f.plays.add(k);
    CardLanding.clock = t3 + CardLanding.FLY_MS + 10;
    BufferedImage pic = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_ARGB); Graphics2D pg = pic.createGraphics(); f.paint(pg); pg.dispose();
    check(ring[0] == 1, "the outline asks for the board's plane once: " + ring[0]);
    check(pic.getRGB(746, 500) != 0 && pic.getRGB(746, 300) == 0, "the outline is drawn where that plane puts it, not upright");
    CardLanding.clock = t3;
    // a marker card on no piece goes off again
    CardLanding.Play<String> n = new CardLanding.Play<>(card, "TOP", false); n.t0 = t3; l.plays.add(n);
    CardLanding.clock = t3 + CardLanding.FLY_MS + CardLanding.HOLD_MS + CardLanding.OFF_MS + 5; l.tick();
    check(!l.plays.contains(n), "played on no piece: off again");
    // a new turn sends waiting cards off; animation off: nothing moves
    l.anim = false; CardLanding.Play<String> w = new CardLanding.Play<>(card, "TOP", true); w.t0 = CardLanding.clock; l.plays.add(w);
    l.sendOffAll(); check(!l.plays.contains(w), "animation off: a new turn puts it away at once");
    // the turn's end clears every card, the other player's waiting one and a seen marker card too (Mark, 31 Dec 2026)
    L o = new L() { @Override protected boolean theirs(String s) { return s.equals("TOP"); } };
    o.anim = false; long t4 = CardLanding.clock;
    CardLanding.Play<String> mine = new CardLanding.Play<>(card, "BOTTOM", true), their = new CardLanding.Play<>(card, "TOP", true), mk = new CardLanding.Play<>(card, "TOP", false), set = new CardLanding.Play<>(card, "BOTTOM", false);
    mine.t0 = their.t0 = mk.t0 = set.t0 = t4; mk.ack = true; mk.pieceId = 2; mk.shrink = true; set.localOpt = "TAC:X"; set.pieceId = 3;
    o.plays.add(mine); o.plays.add(their); o.plays.add(mk); o.plays.add(set);
    check(o.showing(s -> s.equals("TOP")) && o.showing(s -> true), "the other player's card is showing");
    o.sendOffAll();
    check(!o.plays.contains(mine) && !o.plays.contains(their) && !o.plays.contains(mk), "a turn's end clears every card played: " + o.plays.size());
    check(o.plays.contains(set), "a card set on a unit and not yet played stays");
    check(!o.showing(s -> true), "nothing showing after the turn's end");
    // auto cards count as showing until they have gone
    o.anim = true; CardLanding.Play<String> au = new CardLanding.Play<>(card, "TOP", true); au.auto = true; au.t0 = t4; o.plays.add(au); o.release(t4);
    check(au.autoOffAt > 0 && o.showing(s -> s.equals("TOP")), "an auto card held is still showing");
    CardLanding.clock = au.autoOffAt + 1; o.tick();
    check(!o.showing(s -> s.equals("TOP")), "gone by itself: no longer showing");
    CardLanding.clock = t4;
    // the caption never covers its card, below or above, and keeps to the board
    Rectangle2D cr = new Rectangle2D.Double(400, 100, 200, 280);
    Rectangle2D cb = CardLanding.captionRect(cr, 300, 24, true, 600), ca = CardLanding.captionRect(cr, 300, 24, false, 600);
    check(!cb.intersects(cr) && cb.getY() >= cr.getMaxY(), "caption below, clear of the card: " + cb);
    check(!ca.intersects(cr) && ca.getMaxY() <= cr.getY(), "caption above, clear of the card: " + ca);
    Rectangle2D low = new Rectangle2D.Double(400, 300, 200, 290);
    check(!CardLanding.captionRect(low, 300, 24, true, 600).intersects(low) && CardLanding.captionRect(low, 300, 24, true, 600).getMaxY() <= low.getY(), "no room below: above instead");
    // the put-away hint: on hover, and for the first few cards ever seen (Mark, 31 Dec 2026)
    {
      L h = new L(); CardLanding.hint = CardLanding.Hint.HOVER; int[] seen = { 0 };
      CardLanding.hintSeen = () -> seen[0]; CardLanding.hintSeenSet = v -> seen[0] = v;
      long th = CardLanding.clock;
      java.util.List<CardLanding.Play<String>> four = new java.util.ArrayList<>();
      for (int i = 0; i < 4; i++) { CardLanding.Play<String> q = new CardLanding.Play<>(card, "BOTTOM", true); q.t0 = th - 10_000; four.add(q); }
      boolean[] shown = new boolean[4]; for (int i = 0; i < 4; i++) shown[i] = h.hintNow(four.get(i));
      check(shown[0] && shown[1] && shown[2] && !shown[3] && seen[0] == 3, "the first three cards show the hint, the fourth does not");
      check(h.hintNow(four.get(0)) && seen[0] == 3, "a first card keeps its hint; counted once");
      h.plays.add(four.get(3)); paint(h);
      Rectangle2D r4 = h.rects.get(four.get(3));
      h.pointer(new Point((int) r4.getCenterX(), (int) r4.getCenterY()));
      check(h.hovered() == four.get(3) && h.hintNow(four.get(3)), "pointed at: the hint shows");
      h.pointer(null); check(!h.hintNow(four.get(3)), "pointer gone: hidden again");
      CardLanding.hint = CardLanding.Hint.ALWAYS; check(h.hintNow(four.get(3)), "Always");
      CardLanding.hint = CardLanding.Hint.OFF; check(!h.hintNow(four.get(0)), "Off, even a first card");
      check(CardLanding.fromOldTick(false) == CardLanding.Hint.OFF && CardLanding.fromOldTick(true) == CardLanding.Hint.HOVER && CardLanding.fromOldTick(null) == CardLanding.Hint.HOVER, "the old tick carried over");
      check(CardLanding.parseHint("always") == CardLanding.Hint.ALWAYS && CardLanding.parseHint("?") == CardLanding.Hint.HOVER, "parse");
      CardLanding.hint = CardLanding.Hint.HOVER;
    }
    check(CardLanding.miniRect(new Point2D.Double(0, 0), 75).getWidth() == 27, "mini card size");
    CardLanding.clock = 0;
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
