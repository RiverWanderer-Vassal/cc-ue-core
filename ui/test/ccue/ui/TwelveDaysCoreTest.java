package ccue.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;

/** Core v0.206.0, from CCN's 12 Days work (Mark, 31 Dec 2026: "all these 8 should be core"): F8 holds the clocks and
 *  Ctrl/Cmd+J (or Shift+F8) comments (UndoRedo.keys); a hover card that fits its window is drawn in the window's popup
 *  layer, and the report's hover line counts it (Magnifier). Needs a display: xvfb-run -a java ... ccue.ui.TwelveDaysCoreTest */
public final class TwelveDaysCoreTest {
  static int fails, checks;
  static void check(boolean ok, String what) { checks++; if (!ok) fails++; System.out.println((ok ? "ok   " : "FAIL ") + what); }

  public static void main(String[] a) throws Exception {
    AtomicInteger hold = new AtomicInteger(), comment = new AtomicInteger();
    JFrame[] f = new JFrame[1]; JPanel[] p = new JPanel[1]; KeyEventDispatcher[] k = new KeyEventDispatcher[2];
    SwingUtilities.invokeAndWait(() -> {
      f[0] = new JFrame("t"); p[0] = new JPanel(); f[0].add(p[0]); f[0].setSize(900, 700); f[0].setVisible(true);
      UndoRedo.Host h = new UndoRedo.Host() {
        public boolean canUndo() { return false; } public String undoWhyNot() { return null; } public void requestUndo() { }
        public boolean canRedo() { return false; } public int redoSteps() { return 0; } public void requestRedo() { } };
      UndoRedo ur = new UndoRedo(h, (key, args) -> key);
      k[0] = ur.keys(p[0], () -> false, w -> true, comment::incrementAndGet, hold::incrementAndGet);
      k[1] = ur.keys(p[0], () -> false, w -> true, comment::incrementAndGet);
    });
    Thread.sleep(400);
    int menu = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    SwingUtilities.invokeAndWait(() -> {
      k[0].dispatchKeyEvent(new KeyEvent(p[0], KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_F8, KeyEvent.CHAR_UNDEFINED));
      k[0].dispatchKeyEvent(new KeyEvent(p[0], KeyEvent.KEY_PRESSED, 0, menu, KeyEvent.VK_J, 'j'));
      k[0].dispatchKeyEvent(new KeyEvent(p[0], KeyEvent.KEY_PRESSED, 0, InputEvent.SHIFT_DOWN_MASK, KeyEvent.VK_F8, KeyEvent.CHAR_UNDEFINED));
      k[1].dispatchKeyEvent(new KeyEvent(p[0], KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_F8, KeyEvent.CHAR_UNDEFINED));
    });
    SwingUtilities.invokeAndWait(() -> { });
    boolean focused = f[0].isFocused();
    if (focused) {
      check(hold.get() == 1, "F8 holds the clocks (" + hold.get() + ")");
      check(comment.get() == 2, "Ctrl/Cmd+J and Shift+F8 open the comment, a bare F8 never does (" + comment.get() + ")");
    } else System.out.println("skip keys: the test window has no focus here");
    SwingUtilities.invokeAndWait(() -> {
      BufferedImage im = new BufferedImage(200, 280, BufferedImage.TYPE_INT_RGB);
      JComponent card = Magnifier.card(im, 200);
      Point o = p[0].getLocationOnScreen();
      Magnifier.show(p[0], "c1", card, new Point(o.x + 100, o.y + 100));
      Container par = card.getParent(); while (par != null && !(par instanceof JLayeredPane)) par = par.getParent();
      check(par == f[0].getLayeredPane(), "a card that fits is drawn in the window's own layered pane");
      check(SwingUtilities.getWindowAncestor(card) == f[0], "and belongs to the window itself");
    });
    Thread.sleep(300);
    SwingUtilities.invokeAndWait(() -> { f[0].getRootPane().paintImmediately(0, 0, 900, 700); });
    String line = Magnifier.debugLine();
    check(line.startsWith("Hover cards: 1 shown"), "the report line counts it: " + line.split("\n")[0]);
    check(line.contains("in the window"), "and says it was drawn in the window");
    SwingUtilities.invokeAndWait(() -> {
      Magnifier.hide();
      JComponent big = Magnifier.card(new BufferedImage(1600, 1600, BufferedImage.TYPE_INT_RGB), 1600);
      Point o = p[0].getLocationOnScreen();
      Magnifier.show(p[0], "c2", big, new Point(o.x + 10, o.y + 10));
      check(SwingUtilities.getWindowAncestor(big) != f[0], "a card too big for its window gets a window of its own");
      Magnifier.hide(); f[0].dispose();
    });
    System.out.println(fails == 0 ? "ALL OK (" + checks + " checks)" : fails + " FAILED of " + checks);
    System.exit(fails == 0 ? 0 : 1);
  }
}
