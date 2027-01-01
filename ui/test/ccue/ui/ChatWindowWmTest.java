package ccue.ui;

import java.awt.*;
import java.io.*;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

/**
 * The chat's own window under a real window manager (its system minimise button; in front of the main window without
 * taking the keys; away and back with it). Needs a display, openbox, xdotool and wmctrl:
 * xvfb-run -a -s "-screen 0 1440x900x24" sh -c 'openbox & sleep 2; java -cp <out> ccue.ui.ChatWindowWmTest [folder]' (prints ALL OK).
 */
public final class ChatWindowWmTest {
  static int bad;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) bad++; }
  static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); Thread.sleep(700); }
  static String sh(String... c) throws Exception {
    Process p = new ProcessBuilder(c).redirectErrorStream(true).start();
    String s = new String(p.getInputStream().readAllBytes()).trim(); p.waitFor(5, TimeUnit.SECONDS); Thread.sleep(600); return s;
  }
  static void click(int x, int y) throws Exception { sh("xdotool", "mousemove", "" + x, "" + y, "click", "1"); }
  static Color at(int x, int y) throws Exception { return new Robot().getPixelColor(x, y); }

  public static void main(String[] a) throws Exception {
    for (String tool : new String[] { "xdotool", "wmctrl" }) {   // without them the test used to throw and hang (review, 1 Jan 2027)
      boolean found = false;
      for (String d : System.getenv().getOrDefault("PATH", "").split(java.io.File.pathSeparator)) if (new java.io.File(d, tool).canExecute()) found = true;
      if (!found) { System.out.println("SKIPPED (no " + tool + " on this machine); ALL OK"); System.exit(0); }
    }
    ChatPlace.prefsNode = "ccue-test/chatWm";
    java.util.prefs.Preferences.userRoot().node(ChatPlace.prefsNode).removeNode();
    JFrame[] f = new JFrame[1]; JTextField[] in = new JTextField[1];
    edt(() -> {
      f[0] = new JFrame("Main"); f[0].setBounds(0, 0, 1300, 800);
      JPanel game = new JPanel(); game.setBackground(new Color(0x6f8a4e)); game.setMinimumSize(new Dimension(300, 200));
      game.setFocusable(true); game.addMouseListener(new java.awt.event.MouseAdapter() { @Override public void mousePressed(java.awt.event.MouseEvent e) { game.requestFocusInWindow(); } });
      JPanel chat = new JPanel(new BorderLayout()); JTextPane tp = new JTextPane(); tp.setText("<Ian> - good luck!\n"); in[0] = new JTextField();
      chat.add(new JScrollPane(tp), BorderLayout.CENTER); chat.add(in[0], BorderLayout.SOUTH);
      f[0].add(ChatPlace.install(game, chat, null)); f[0].setVisible(true);
    });
    edt(() -> ChatPlace.setPlace(ChatPlace.Place.WINDOW));
    edt(() -> ChatPlace.win.setBounds(700, 200, 420, 400));
    if (a.length > 0) sh("import", "-window", "root", a[0] + "/chat-own-window-wm.png");
    check(sh("wmctrl", "-l").contains("Chat"), "the chat's window is there");
    click(200, 500);
    check(f[0].isActive() && !ChatPlace.win.isActive(), "a click on the battlefield: the keys go to the main window");
    check(!at(900, 400).equals(new Color(0x6f8a4e)), "the chat still in front of the main window");
    click(900, 585);
    check(ChatPlace.win.isActive(), "a click in the chat: the keys go to it");
    edt(() -> f[0].setExtendedState(Frame.ICONIFIED));
    check(!ChatPlace.win.isShowing() && !ChatPlace.minimised(), "main window minimised: the chat goes with it, not put away");
    edt(() -> f[0].setExtendedState(Frame.NORMAL)); Thread.sleep(500);
    check(ChatPlace.win != null && ChatPlace.win.isShowing() && !ChatPlace.minimised(), "main window back: the chat too");
    check(ChatPlace.win.getX() == 700 && ChatPlace.win.getWidth() == 420, "where it was (" + ChatPlace.win.getBounds() + ")");
    // every window at once, the chat first
    edt(() -> { ((Frame) ChatPlace.win).setExtendedState(Frame.ICONIFIED); f[0].setExtendedState(Frame.ICONIFIED); });
    check(!ChatPlace.minimised(), "every window minimised at once: the chat is not put away");
    edt(() -> f[0].setExtendedState(Frame.NORMAL)); Thread.sleep(500);
    check(ChatPlace.win != null && ChatPlace.win.isShowing(), "back with the main window");
    // the title bar's own button
    Insets i = ChatPlace.win.getInsets(); Rectangle r = ChatPlace.win.getBounds();
    boolean hit = false;
    for (int x = r.x + r.width - 12; x > r.x + r.width - 90 && !hit; x -= 6) {
      if (x > r.x + r.width - 46) continue;   // close and maximise
      click(x, r.y + i.top / 2); hit = ChatPlace.minimised();
    }
    check(hit && ChatPlace.win == null, "the system's minimise button puts the chat away");
    check(!sh("wmctrl", "-l").contains("Chat"), "nothing left behind");
    edt(ChatPlace::show);
    check(ChatPlace.win != null && ChatPlace.win.isShowing() && ChatPlace.win.isActive() && in[0].isFocusOwner(), "Window > Chat, F4: back in front, ready to type");
    check(ChatPlace.win.getBounds().equals(r), "where it was (" + ChatPlace.win.getBounds() + ")");
    java.util.prefs.Preferences.userRoot().node(ChatPlace.prefsNode).removeNode();
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
}
