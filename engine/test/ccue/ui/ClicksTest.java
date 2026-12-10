package ccue.ui;

import java.awt.event.MouseEvent;
import javax.swing.JLabel;

/** Clicks: a press and release inside fire once even when the pointer moved; a release outside does not. */
public class ClicksTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static void ev(JLabel l, int id, int x, int y) {
    l.dispatchEvent(new MouseEvent(l, id, System.currentTimeMillis(), MouseEvent.BUTTON1_DOWN_MASK, x, y, 1, false, MouseEvent.BUTTON1));
  }
  public static void main(String[] a) throws Exception {
    JLabel l = new JLabel("x"); l.setSize(100, 40);
    int[] n = { 0 }; Clicks.on(l, () -> n[0]++);
    ev(l, MouseEvent.MOUSE_PRESSED, 10, 10); ev(l, MouseEvent.MOUSE_RELEASED, 10, 10); check(n[0] == 1, "still click");
    ev(l, MouseEvent.MOUSE_PRESSED, 10, 10); ev(l, MouseEvent.MOUSE_RELEASED, 14, 12); check(n[0] == 2, "click with a small move (Swing's mouseClicked drops it)");
    ev(l, MouseEvent.MOUSE_PRESSED, 10, 10); ev(l, MouseEvent.MOUSE_RELEASED, 150, 12); check(n[0] == 2, "released outside: no click");
    ev(l, MouseEvent.MOUSE_RELEASED, 10, 10); check(n[0] == 2, "release without a press: no click");
    // Busy: the control is held against a second click while its work runs, then given back on the event thread
    javax.swing.JButton b = new javax.swing.JButton("Go");
    java.util.concurrent.CountDownLatch go = new java.util.concurrent.CountDownLatch(1), back = new java.util.concurrent.CountDownLatch(1);
    boolean[] onEdt = { false };
    javax.swing.SwingUtilities.invokeAndWait(() -> Busy.run(b, () -> { go.await(); return 7; }, v -> { onEdt[0] = javax.swing.SwingUtilities.isEventDispatchThread() && v == 7; back.countDown(); }, null));
    check(!b.isEnabled(), "Busy: held while working");
    go.countDown(); back.await(5, java.util.concurrent.TimeUnit.SECONDS);
    javax.swing.SwingUtilities.invokeAndWait(() -> { });
    check(b.isEnabled() && onEdt[0], "Busy: given back, result on the event thread");
    Busy.Guard g = new Busy.Guard();
    check(g.take() && !g.take(), "Busy.Guard refuses a second take"); g.done(); check(g.take(), "Busy.Guard after done");
    // ClickLatency: a click whose handler takes 300 ms is measured as slow; a quick one is not
    javax.swing.JButton slowB = new javax.swing.JButton("slow"); slowB.setName("slowButton");
    javax.swing.JButton quickB = new javax.swing.JButton("quick"); quickB.setName("quickButton");
    slowB.addMouseListener(new java.awt.event.MouseAdapter() { @Override public void mouseReleased(MouseEvent e) { try { Thread.sleep(300); } catch (InterruptedException x) { } } });
    java.util.List<String> slowLines = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
    ClickLatency.onSlow = slowLines::add; ClickLatency.install();
    for (javax.swing.JButton bt : new javax.swing.JButton[] { slowB, quickB }) {
      javax.swing.SwingUtilities.invokeAndWait(() -> { bt.setSize(80, 30);
        java.awt.Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(new MouseEvent(bt, MouseEvent.MOUSE_RELEASED, System.currentTimeMillis(), 0, 5, 5, 1, false, MouseEvent.BUTTON1)); });
    }
    Thread.sleep(800); javax.swing.SwingUtilities.invokeAndWait(() -> { });
    check(ClickLatency.worst("click slowButton") >= 290, "ClickLatency measures a slow click (" + ClickLatency.worst("click slowButton") + " ms)");
    check(ClickLatency.worst("click quickButton") >= 0 && ClickLatency.worst("click quickButton") < 150, "ClickLatency: a quick click is quick (" + ClickLatency.worst("click quickButton") + " ms)");
    check(slowLines.size() == 1 && slowLines.get(0).startsWith("click slowButton"), "ClickLatency reports only the slow one (" + slowLines + ")");
    check(ClickLatency.report().split("\n")[1].startsWith("click slowButton"), "ClickLatency report: slowest first");
    ClickLatency.uninstall();
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
