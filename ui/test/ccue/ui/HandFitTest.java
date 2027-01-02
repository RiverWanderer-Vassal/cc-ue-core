// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.prefs.Preferences;
import javax.swing.*;

/** The hand in its own window by default, sized "just right" for the hand (Mark, 2 Jan 2027; core v0.248.0). The window
 *  part needs a display (xvfb-run). Prints ALL OK. */
public final class HandFitTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static void ui(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }

  public static void main(String[] a) throws Exception {
    check(HandWin.DEFAULT_OUT, "the window is the default");
    // sized for the hand: six cards one card and its gap wider than five
    Dimension five = HandStrip.windowSize(5, 0, 400, 560, null), six = HandStrip.windowSize(6, 0, 400, 560, null);
    int cw = HandStrip.HAND_CH * 400 / 560;
    check(six.width - five.width == cw + HandStrip.HAND_GX && six.height == five.height, "six cards: one card and a gap wider (" + five + " " + six + ")");
    check(five.width == 5 * cw + 4 * HandStrip.HAND_GX + 2 * HandStrip.HAND_MX, "five cards side by side, margins round: " + five);
    Dimension withTac = HandStrip.windowSize(5, 1, 400, 560, null);
    check(withTac.width == five.width && withTac.height > five.height + HandStrip.HAND_CH, "other cards: a row of their own under the Command cards");
    // a small screen: cards shrink, not below the least size; a huge hand: no wider than the screen allows
    Rectangle small = new Rectangle(0, 0, 1024, 700);
    Dimension s6 = HandStrip.windowSize(6, 0, 400, 560, small);
    check(s6.width <= 1024 * HandStrip.HAND_MAX_W && s6.height <= 700 * HandStrip.HAND_MAX_H + 1, "fits a 1024x700 screen: " + s6);
    Dimension big = HandStrip.windowSize(12, 0, 400, 560, new Rectangle(0, 0, 1440, 875));
    check(big.width <= 1440 * HandStrip.HAND_MAX_W, "twelve cards: no wider than the screen allows: " + big);

    // the layout: Command cards across the full width, all inside, others in their own row
    for (int hs = 1; hs <= 8; hs++) for (int n = 0; n <= hs + 3; n++) for (int t = 0; t <= 3; t++) {
      Dimension room = HandStrip.windowSize(hs, HandStrip.otherRows(Arrays.asList(n, t), hs), 400, 560, null);
      HandStrip.Spec sp = new HandStrip.Spec(HandStrip.Kind.WINDOW, room.width, room.height); sp.handSize = hs; sp.groups(n, t);
      HandStrip.Layout L = HandStrip.layout(sp);
      check(L.problems().isEmpty(), hs + " hand size, " + n + "+" + t + " cards: " + L.problems());
      check(L.cards.size() == n + t, "every card placed");
      if (n == hs && n > 0) { Rectangle first = L.cards.get(0), last = L.cards.get(n - 1); check(first.x == HandStrip.HAND_MX && room.width - (last.x + last.width) == HandStrip.HAND_MX, hs + " cards take the full width"); check(L.ch == HandStrip.HAND_CH || Math.abs(L.ch - HandStrip.HAND_CH) <= 2, "the standard size: " + L.ch); }
      if (t > 0 && n > 0) check(L.cards.get(n).y > L.cards.get(0).y + L.ch, "the other cards under the Command cards");
    }
    // a window the player made smaller: every card still inside
    HandStrip.Spec sp = new HandStrip.Spec(HandStrip.Kind.WINDOW, 500, 160); sp.handSize = 6; sp.groups(8, 2);
    check(HandStrip.layout(sp).problems().isEmpty(), "a small window the player set: every card inside");

    // first place: the fewest own pieces covered, else top middle
    Rectangle board = new Rectangle(0, 0, 1200, 800);
    Point top = HandWin.bestPlace(new Dimension(800, 260), board, Collections.singletonList(new Rectangle(0, 0, 1, 1)));
    check(top.y == 8 && top.x > 100, "nothing under it: the top middle " + top);
    List<Rectangle> mine = Arrays.asList(new Rectangle(100, 40, 900, 120));
    Point p = HandWin.bestPlace(new Dimension(800, 260), board, mine);
    check(!new Rectangle(p, new Dimension(800, 260)).intersects(mine.get(0)), "own pieces along the top: the window goes where it hides none " + p);

    if (GraphicsEnvironment.isHeadless()) { System.out.println("  (no display: the window part skipped)"); end(); return; }
    Preferences pr = Preferences.userRoot().node("ccue/test/handFit"); pr.clear();
    int[] hs = { 5 };
    JFrame[] main = new JFrame[1]; JPanel[] game = new JPanel[1]; HandWin[] hw = new HandWin[1]; JComponent[] cards = new JComponent[1];
    List<Rectangle> pieces = new ArrayList<>();
    ui(() -> {
      game[0] = new JPanel(); main[0] = new JFrame("main"); main[0].setContentPane(game[0]); main[0].setBounds(0, 0, 1400, 860); main[0].setVisible(true);
      hw[0] = new HandWin(pr, "hand", new HandWin.Host() {
        public Window owner() { return main[0]; }
        public JComponent game() { return game[0]; }
        public JComponent content() { JPanel c = new JPanel(new BorderLayout()); c.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3)); cards[0] = new JPanel(); c.add(cards[0]); return c; }
        public Strings words() { return null; }
        public String army() { return "Carthaginian"; }
        public Color colour() { return Color.RED; }
        public void docked(String l) { }
        public void placed() { }
        public Object[] need() { return new Object[] { cards[0], new Dimension(300, 100) }; }
        public int handSize() { return hs[0]; }
        public List<Rectangle> ownPieces() { return pieces; }
      });
    });
    Thread.sleep(300);
    ui(() -> { Point o = game[0].getLocationOnScreen(); pieces.add(new Rectangle(o.x + 50, o.y + 20, 1300, 200)); check(hw[0].out(HandWin.DEFAULT_OUT) && !hw[0].isOpen(), "before the deal: laid out as out, no window yet"); hw[0].open(); });
    Thread.sleep(900);
    int[] w5 = new int[1];
    ui(() -> {
      Window w = hw[0].window();
      Dimension want = HandStrip.windowSize(5, 0, 400, 560, hw[0].screen());
      check(cards[0].getWidth() == want.width && cards[0].getHeight() == want.height, "the cards' room just right for five: " + cards[0].getSize() + " want " + want);
      check(!w.getBounds().intersects(pieces.get(0)), "opened where it hides none of the player's pieces: " + w.getBounds());
      check(!pr.getBoolean("hand.sized", false) && pr.getInt("hand.x", Integer.MIN_VALUE) == Integer.MIN_VALUE, "the module's size and place are not kept as the player's");
      w5[0] = cards[0].getWidth();
      hs[0] = 6; hw[0].refresh();
    });
    Thread.sleep(900);
    ui(() -> {
      Window w = hw[0].window();
      int cw6 = HandStrip.windowSize(6, 0, 400, 560, hw[0].screen()).width - HandStrip.windowSize(5, 0, 400, 560, hw[0].screen()).width;
      check(cards[0].getWidth() - w5[0] == cw6 && cw6 == HandStrip.HAND_CH * 400 / 560 + HandStrip.HAND_GX, "hand size six: the cards' room one card and a gap wider (" + w5[0] + " to " + cards[0].getWidth() + ")");
      w.setBounds(w.getX() + 40, w.getY() + 30, 600, 220);   // the player moves and sizes it
    });
    Thread.sleep(500);
    check(pr.getBoolean("hand.sized", false) && pr.getInt("hand.w", 0) == 600 && pr.getInt("hand.x", Integer.MIN_VALUE) != Integer.MIN_VALUE, "the player's place and size are kept");
    ui(() -> { hw[0].close(); hs[0] = 7; hw[0].open(); });
    Thread.sleep(900);
    ui(() -> { Window w = hw[0].window(); check(w.getWidth() == 600 && w.getHeight() == 220, "the player's size wins over the fit: " + w.getSize()); hw[0].close(); });
    // a place kept for a screen no longer connected: placed afresh
    pr.putInt("hand.x", 90000); pr.putInt("hand.y", 90000);
    ui(() -> hw[0].open());
    Thread.sleep(700);
    ui(() -> { Window w = hw[0].window(); check(w.getX() < 5000 && w.getY() < 5000, "a place on a screen that's gone: placed afresh " + w.getLocation()); hw[0].close(); main[0].dispose(); });
    pr.removeNode();
    end();
  }
  static void end() { System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); System.exit(fails == 0 ? 0 : 1); }
}
