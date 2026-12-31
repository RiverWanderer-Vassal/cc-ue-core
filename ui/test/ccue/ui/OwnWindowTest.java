// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** A minimised own window comes back when its button is pressed again (Mark, 31 Dec 2026). Needs a display (xvfb-run). */
public final class OwnWindowTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JFrame main = new JFrame("main"); main.setBounds(50, 50, 600, 400); main.setVisible(true);
      // the Mac's dialog with the yellow button: Java keeps no minimised state, the watch does
      Window w = OwnWindow.make(main, "Card manifest", true);
      w.setName("ccue.cardManifest");
      JLabel body = new JLabel("tree"); ((RootPaneContainer) w).getContentPane().add(body);
      int[] closed = {0};
      w.addWindowListener(new WindowAdapter() { @Override public void windowClosed(WindowEvent e) { closed[0]++; } });
      w.setBounds(200, 150, 300, 260); w.setVisible(true);
      check(!OwnWindow.minimised(w), "a fresh window isn't minimised");
      w.dispatchEvent(new WindowEvent(w, WindowEvent.WINDOW_ICONIFIED));
      check(OwnWindow.minimised(w), "the yellow button is noticed on a dialog");
      Window back = OwnWindow.front(w);
      check(back != w && back instanceof JDialog, "a minimised Mac dialog is swapped for a new one");
      check(back.isShowing() && !OwnWindow.minimised(back), "the new one shows, not minimised");
      check(!w.isDisplayable(), "the old one is put away");
      check(body.getParent() != null && SwingUtilities.getWindowAncestor(body) == back, "same contents");
      check("ccue.cardManifest".equals(back.getName()) && "Card manifest".equals(((Dialog) back).getTitle()), "same name and title");
      check(back.getBounds().equals(new Rectangle(200, 150, 300, 260)), "same place and size: " + back.getBounds());
      check(back.getOwner() == main, "same owner");
      check(closed[0] == 0, "the old one's closing isn't heard");
      back.dispatchEvent(new WindowEvent(back, WindowEvent.WINDOW_ICONIFIED));
      check(OwnWindow.minimised(back), "the new one is watched too");
      back.dispatchEvent(new WindowEvent(back, WindowEvent.WINDOW_DEICONIFIED));
      check(!OwnWindow.minimised(back) && OwnWindow.front(back) == back, "a showing one stays as it is");
      back.dispose();
      // elsewhere a frame: restored in place
      Window f = OwnWindow.make(main, "Card manifest", false);
      f.setBounds(220, 160, 300, 260); f.setVisible(true);
      ((Frame) f).setExtendedState(Frame.ICONIFIED);
      f.setVisible(false);
      check(OwnWindow.minimised(f), "a hidden frame counts as away");
      Window fb = OwnWindow.front(f);
      check(fb == f && f.isShowing() && (((Frame) f).getExtendedState() & Frame.ICONIFIED) == 0, "a frame is restored in place");
      f.dispose(); main.dispose();
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
