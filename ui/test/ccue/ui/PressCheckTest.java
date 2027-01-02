// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.*;

/** PressCheck: a toy board of two hexes in a row, a tall piece in the front hex standing over the one behind; a press
 *  answer that follows what is drawn passes, a fixed-box answer fails; a shadow is never taken for a piece. */
public final class PressCheckTest {
  static int fails, checks;
  static void check(String what, boolean ok) { checks++; if (!ok) { fails++; System.out.println("FAIL " + what); } }
  /** Hexes "back" (y 0..50) and "front" (y 50..100), 100 wide; the front piece is drawn from y 30 to 90 (over the back hex's
   *  lower part), x 30..70, with a shadow to its right; the back piece x 30..70, y 10..40. */
  static final class Toy implements PressCheck.Board<String> {
    final Set<String> hidden = new HashSet<>(); final PieceHit hits = new PieceHit(0); final boolean fixedBox;
    Toy(boolean fixedBox) { this.fixedBox = fixedBox; }
    public BufferedImage paint() {
      BufferedImage im = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB); Graphics2D g = im.createGraphics();
      g.setColor(new Color(120, 160, 90)); g.fillRect(0, 0, 100, 100); hits.clear();
      if (!hidden.contains("back")) { g.setColor(new Color(40, 60, 200)); g.fillRect(30, 10, 40, 30); hits.add(1, PieceHit.Role.UNIT, 30, 10, 40, 30); }
      if (!hidden.contains("front")) {
        g.setColor(new Color(60, 80, 50)); g.fillRect(70, 35, 12, 55);   // its shadow: the grass darkened evenly
        g.setColor(new Color(200, 40, 40)); g.fillRect(30, 30, 40, 60); hits.add(2, PieceHit.Role.UNIT, 30, 30, 40, 60);
      }
      g.dispose(); return im;
    }
    public List<String> occupied() { return Arrays.asList("back", "front"); }   // (the back last: the press must not read a paint with a hex taken away)
    public void hide(String h, boolean on) { if (on) hidden.add(h); else hidden.remove(h); }
    public String ground(int x, int y) { return y < 50 ? "back" : "front"; }
    public String press(int x, int y) {
      if (fixedBox) return y >= 35 && y < 95 && x >= 30 && x < 70 ? "front" : ground(x, y);   // a box, not what is drawn
      return PressCheck.hexAt(hits, id -> id == 1 ? "back" : id == 2 ? "front" : null, (px, py) -> ground((int) (double) px, (int) (double) py), x + 0.5, y + 0.5);
    }
  }
  public static void main(String[] a) {
    Toy t = new Toy(false); t.paint();
    PressCheck.Result r = PressCheck.measure(t);
    check("what is drawn: nothing wrong (" + r + ")", r.onPieceWrong == 0 && r.openWrong == 0 && r.ok());
    check("the front piece counted over the back hex's lower part", r.onPiece == 40L * 60 + 40L * 20);
    check("the shadow is open ground, not a piece", r.open == 100L * 100 - r.onPiece);
    check("two hexes with pieces", r.hexes == 2);
    Toy f = new Toy(true); f.paint();
    PressCheck.Result rf = PressCheck.measure(f);
    check("a fixed box: presses go wrong and the check fails (" + rf + ")", !rf.ok() && rf.onPieceWrong > 0);
    check("the picture is the board's size", PressCheck.picture(t.paint(), rf).getWidth() == 100);
    check("a shadow is not a piece", !PressCheck.piece(new Color(60, 80, 45).getRGB(), new Color(120, 160, 90).getRGB()));
    check("a colour change is a piece", PressCheck.piece(new Color(200, 40, 40).getRGB(), new Color(120, 160, 90).getRGB()));
    System.out.println(fails == 0 ? "ALL OK (" + checks + " checks)" : fails + " FAILED of " + checks);
    System.exit(fails == 0 ? 0 : 1);
  }
}
