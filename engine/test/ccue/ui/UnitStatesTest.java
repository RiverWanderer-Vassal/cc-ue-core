package ccue.ui;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/** Core UnitStates: colours, widths, dashes, the done rule, the outline drawn grey for a unit that is done. */
public final class UnitStatesTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(UnitStates.colour(UnitStates.State.DONE).equals(UnitStates.DONE_GREY), "done is grey");
    check(UnitStates.colour(UnitStates.State.CAN_BATTLE).equals(UnitStates.ORDER_BLUE), "blue until it attacks");
    check(UnitStates.colour(UnitStates.State.ATTACKING).equals(UnitStates.ATTACK_YELLOW), "attacking yellow");
    check(UnitStates.width(UnitStates.State.DONE, false) < UnitStates.width(UnitStates.State.ORDERED, false), "done thinner");
    check(UnitStates.dash(UnitStates.State.TARGET, false) != null && UnitStates.dash(UnitStates.State.ORDERED, false) == null && UnitStates.dash(UnitStates.State.ORDERED, true) != null, "dashes");
    check(UnitStates.done(true, true, false), "ordered and spent: done");
    check(!UnitStates.done(true, false, false), "ordered with an action left: not done");
    check(!UnitStates.done(false, true, false), "never ordered: never done");
    check(!UnitStates.done(true, true, true), "a Leader with a unit that can still act goes with it");
    BufferedImage im = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); UnitStates.paint(g, new Ellipse2D.Double(10, 10, 80, 80), UnitStates.State.DONE, false, false, 40); g.dispose();
    int p = im.getRGB(12, 50); int r = (p >> 16) & 0xff, gg = (p >> 8) & 0xff, b = p & 0xff;
    check(((p >>> 24) > 0) && Math.abs(r - gg) < 20 && Math.abs(gg - b) < 20, "the done outline is grey: " + Integer.toHexString(p));
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
