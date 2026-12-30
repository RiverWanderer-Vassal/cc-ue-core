package ccue.ui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.text.html.HTMLEditorKit;

/**
 * Where the chat sits (docs/standards.md): the five places in a 1440x875 window, the sizes kept, the window and its way
 * back, the typing line's count of new lines, the battlefield away, and the Quick setup's suggestion. Needs a display:
 * xvfb-run -a java -cp <out> ccue.ui.ChatPlaceTest [folder for screenshots] (prints ALL OK).
 */
public final class ChatPlaceTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }
  static JFrame frame; static JPanel game; static JPanel chatter; static JTextPane pane; static String shots;

  static void idle() throws Exception { for (int i = 0; i < 6; i++) SwingUtilities.invokeAndWait(() -> { }); Thread.sleep(40); for (int i = 0; i < 3; i++) SwingUtilities.invokeAndWait(() -> { }); }
  static void say(String line) throws Exception {
    SwingUtilities.invokeAndWait(() -> { try { pane.getDocument().insertString(pane.getDocument().getLength(), line + "\n", null); } catch (Exception e) { throw new RuntimeException(e); } });
    idle();
  }
  static void shot(String name) throws Exception {
    if (shots == null) return;
    SwingUtilities.invokeAndWait(() -> {
      try {
        Rectangle r = frame.getBounds();
        if (ChatPlace.isWindowOpen()) r = r.union(ChatPlace.win.getBounds());
        BufferedImage img = new Robot().createScreenCapture(r);
        javax.imageio.ImageIO.write(img, "png", new java.io.File(shots, "chat-" + name + ".png"));
      } catch (Exception e) { System.out.println("(no screenshot: " + e + ")"); }
    });
  }

  public static void main(String[] a) throws Exception {
    shots = a.length > 0 ? a[0] : null;
    ChatPlace.prefsNode = "ccue-test/chatPlace";
    java.util.prefs.Preferences.userRoot().node(ChatPlace.prefsNode).removeNode();
    SwingUtilities.invokeAndWait(() -> {
      frame = new JFrame("UE"); frame.setBounds(0, 0, 1440, 875); frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      game = new JPanel(); game.setBackground(new Color(0x6f8a4e)); game.setMinimumSize(new Dimension(300, 200)); game.setPreferredSize(new Dimension(1200, 800));
      // VASSAL's chat as it is built: the conversation in a scroll pane, the typing line under it
      chatter = new JPanel(new BorderLayout());
      pane = new JTextPane(); pane.setEditorKit(new HTMLEditorKit()); pane.setEditable(false);
      chatter.add(new JScrollPane(pane), BorderLayout.CENTER); chatter.add(new JTextField(), BorderLayout.SOUTH);
      chatter.setPreferredSize(new Dimension(300, 58));   // as CCA set it
      JPanel slot = new JPanel(); slot.add(chatter);      // VASSAL's own place for it: taken out
      JComponent root = ChatPlace.install(game, chatter, (k, x) -> k);
      check(chatter.getParent() == ChatPlace.box(), "the chat is in its box with the heading");
      frame.getContentPane().add(root, BorderLayout.CENTER);
      frame.setVisible(true);
    });
    idle();

    // below, as before: the default
    check(ChatPlace.place() == ChatPlace.Place.BELOW, "below at first");
    check(ChatPlace.split != null && ChatPlace.split.getOrientation() == JSplitPane.VERTICAL_SPLIT && ChatPlace.split.getRightComponent() == ChatPlace.box(), "below: a strip under the game");
    int h = ChatPlace.box().getHeight();
    check(Math.abs(h - ChatPlace.BELOW_DEFAULT) <= 2, "below: 80 px high at first (" + h + ")");
    say("<Mark> - left flank, 3 units ordered  [t4.1.88]");
    check(ChatPlace.unread() == 0, "a line seen below is not counted");
    SwingUtilities.invokeAndWait(() -> ChatPlace.openAtLeast(130)); idle();
    check(ChatPlace.box().getHeight() >= 128, "online: the strip opens to 130 (" + ChatPlace.box().getHeight() + ")");
    shot("below");

    // right: a full-height column, its width kept when dragged
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.RIGHT)); idle();
    check(ChatPlace.split.getOrientation() == JSplitPane.HORIZONTAL_SPLIT && ChatPlace.split.getRightComponent() == ChatPlace.box(), "right: a column right of the game");
    check(Math.abs(ChatPlace.box().getWidth() - ChatPlace.SIDE_DEFAULT) <= 2, "right: 300 px wide (" + ChatPlace.box().getWidth() + ")");
    check(ChatPlace.box().getHeight() > 800, "right: full height");
    SwingUtilities.invokeAndWait(() -> ChatPlace.split.setDividerLocation(ChatPlace.split.getWidth() - ChatPlace.split.getDividerSize() - 360)); idle();
    check(java.util.prefs.Preferences.userRoot().node(ChatPlace.prefsNode).getInt("side", 0) == 360, "the column's dragged width is kept");
    shot("right");

    // left: the same column, left of the game, the kept width
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.LEFT)); idle();
    check(ChatPlace.split.getLeftComponent() == ChatPlace.box(), "left: a column left of the game");
    check(Math.abs(ChatPlace.box().getWidth() - 360) <= 2, "left: the kept width (" + ChatPlace.box().getWidth() + ")");
    shot("left");

    // its own window: the game alone in the main window; closing the window puts the chat back where it was docked
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.WINDOW)); idle();
    check(ChatPlace.isWindowOpen() && SwingUtilities.getWindowAncestor(ChatPlace.box()) == ChatPlace.win, "window: the chat in its own window");
    check(game.getParent() != null && game.getWidth() > 1400, "window: the game takes the whole main window");
    check(!ChatPlace.win.isAlwaysOnTop(), "the window is never always on top");
    SwingUtilities.invokeAndWait(() -> ChatPlace.win.setBounds(900, 120, 400, 500)); idle();
    shot("window");
    say("<Ian> - the woods block your line of sight?  [t4.2.91]");
    SwingUtilities.invokeAndWait(() -> ChatPlace.win.dispatchEvent(new java.awt.event.WindowEvent(ChatPlace.win, java.awt.event.WindowEvent.WINDOW_CLOSING))); idle();
    check(!ChatPlace.isWindowOpen() && ChatPlace.place() == ChatPlace.Place.LEFT, "closing the window: back on the left (" + ChatPlace.place() + ")");
    java.util.prefs.Preferences p = java.util.prefs.Preferences.userRoot().node(ChatPlace.prefsNode);
    check(p.getInt("x", 0) == 900 && p.getInt("w", 0) == 400, "the window's place and size kept");
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.WINDOW)); idle();
    check(ChatPlace.win.getX() == 900 && ChatPlace.win.getWidth() == 400, "the window opens where it was");
    SwingUtilities.invokeAndWait(() -> ChatPlace.detachButton.doClick()); idle();
    check(!ChatPlace.isWindowOpen() && ChatPlace.place() == ChatPlace.Place.LEFT, "⇲ puts it back where it was docked");

    // the typing line only: new lines counted, a click on the heading opens it out where it was docked
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.BELOW)); idle();
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.LINE)); idle();
    check(!ChatPlace.lines.isVisible(), "line: the conversation folded away");
    check(ChatPlace.box().getHeight() < 70 && ChatPlace.input.isShowing(), "line: just the heading and the typing line (" + ChatPlace.box().getHeight() + ")");
    say("<Ian> - no problem, carry on  [t4.2.93]");
    say("Ian undid the last move.");
    check(ChatPlace.unread() == 2 && ChatPlace.badge.isVisible() && ChatPlace.badge.getText().contains("2"), "line: 2 new lines counted (" + ChatPlace.unread() + ")");
    shot("line");
    SwingUtilities.invokeAndWait(() -> { MouseEvent e = new MouseEvent(ChatPlace.heading, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 5, 5, 1, false); for (java.awt.event.MouseListener l : ChatPlace.heading.getMouseListeners()) l.mouseClicked(e); }); idle();
    check(ChatPlace.place() == ChatPlace.Place.BELOW && ChatPlace.lines.isVisible(), "a click on the heading opens it below again");
    check(ChatPlace.unread() == 0 && !ChatPlace.badge.isVisible(), "opened: the count cleared");
    check(Math.abs(ChatPlace.box().getHeight() - 130) <= 2, "below: the kept height (" + ChatPlace.box().getHeight() + ")");

    // the battlefield in its own window: a docked chat takes the room, then gives it back
    SwingUtilities.invokeAndWait(() -> ChatPlace.gameAway(true)); idle();
    check(game.getHeight() <= ChatPlace.MIN_GAME_H + 45 && ChatPlace.box().getHeight() > 600, "battlefield away: the chat fills the main window (game " + game.getHeight() + ")");
    check(p.getInt("below", 0) == 130, "the kept height is not overwritten while the battlefield is away");
    shot("away");
    SwingUtilities.invokeAndWait(() -> ChatPlace.gameAway(false)); idle();
    check(Math.abs(ChatPlace.box().getHeight() - 130) <= 2, "battlefield back: the chat back to its height (" + ChatPlace.box().getHeight() + ")");
    SwingUtilities.invokeAndWait(() -> { ChatPlace.setPlace(ChatPlace.Place.LINE); ChatPlace.gameAway(true); }); idle();
    check(ChatPlace.lines.isVisible() && ChatPlace.box().getHeight() > 600, "battlefield away: the typing line opens out");
    SwingUtilities.invokeAndWait(() -> ChatPlace.gameAway(false)); idle();
    check(!ChatPlace.lines.isVisible() && ChatPlace.place() == ChatPlace.Place.LINE, "battlefield back: folded again");

    // F4: to the typing line
    SwingUtilities.invokeAndWait(ChatPlace::focus); idle();
    check(ChatPlace.input.isFocusOwner() || !frame.isFocused(), "F4: the typing line has the focus");
    check(ChatPlace.place().docked() && ChatPlace.lines.isVisible(), "F4 from the typing line: the chat opened out where it was docked (" + ChatPlace.place() + ")");

    // the Window menu's Chat (Mark, 29 Dec 2026): always plainly in view, wherever it sits
    SwingUtilities.invokeAndWait(() -> { ChatPlace.setPlace(ChatPlace.Place.BELOW); }); idle();
    SwingUtilities.invokeAndWait(() -> ChatPlace.split.setDividerLocation(ChatPlace.split.getHeight() - ChatPlace.split.getDividerSize() - 4)); idle();
    check(ChatPlace.box().getHeight() < ChatPlace.SHOWN_MIN, "squeezed to a thin strip (" + ChatPlace.box().getHeight() + ")");
    SwingUtilities.invokeAndWait(() -> check(ChatPlace.show(), "shown")); idle();
    check(ChatPlace.box().getHeight() >= ChatPlace.SHOWN_MIN, "a thin strip opened out (" + ChatPlace.box().getHeight() + ")");
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.WINDOW)); idle();
    SwingUtilities.invokeAndWait(() -> { ChatPlace.win.setVisible(false); }); idle();
    SwingUtilities.invokeAndWait(ChatPlace::show); idle();
    check(ChatPlace.isWindowOpen() && ChatPlace.win.isShowing(), "its own window: brought back into view");

    // only during a game (Mark, 30 Dec 2026): off the battlefield no chat, in any place; back as it was
    for (ChatPlace.Place pl : ChatPlace.Place.values()) {
      SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(pl)); idle();
      Dimension was = ChatPlace.box().getSize();
      SwingUtilities.invokeAndWait(() -> { ChatPlace.offBoard(true); check(!ChatPlace.available() && !ChatPlace.show(), "off the battlefield: no chat to show"); }); idle();
      check(!ChatPlace.box().isShowing() && !ChatPlace.isWindowOpen() && ChatPlace.split == null && game.getSize().equals(ChatPlace.root.getSize()), pl + ", off the battlefield: no chat, no divider, the page has the whole window");
      check(ChatPlace.place() == pl, pl + ": the place is kept");
      say("a line of set-up");
      check(ChatPlace.unread() == 0, pl + ": nothing counted off the battlefield");
      SwingUtilities.invokeAndWait(() -> ChatPlace.offBoard(false)); idle();
      check(ChatPlace.box().isShowing() && Math.abs(ChatPlace.box().getHeight() - was.height) <= 2 && Math.abs(ChatPlace.box().getWidth() - was.width) <= 2, pl + ", on the battlefield: back at its size (" + was + ", " + ChatPlace.box().getSize() + ")");
      // minimised with its button: gone, counted, still gone after the browser, back with Window > Chat or F4
      check(ChatPlace.minimiseButton.isShowing() == (pl != ChatPlace.Place.WINDOW), pl + ": a minimise button of ours only where the system has none");
      if (pl == ChatPlace.Place.WINDOW) {   // the system's own button; as it tells us
        SwingUtilities.invokeAndWait(() -> ChatPlace.win.dispatchEvent(new java.awt.event.WindowEvent(ChatPlace.win, java.awt.event.WindowEvent.WINDOW_ICONIFIED))); Thread.sleep(ChatPlace.ALL_MS + 100);
      } else SwingUtilities.invokeAndWait(() -> ChatPlace.minimiseButton.doClick(0));
      idle();
      check(ChatPlace.minimised() && !ChatPlace.box().isShowing() && !ChatPlace.isWindowOpen() && game.getSize().equals(ChatPlace.root.getSize()), pl + ", minimised: the battlefield has the whole window");
      if (pl == ChatPlace.Place.BELOW) shot("minimised");
      say("<Ian> - are you there?");
      check(ChatPlace.unread() == 1, pl + ", minimised: a new line counted (" + ChatPlace.unread() + ")");
      SwingUtilities.invokeAndWait(() -> { ChatPlace.offBoard(true); ChatPlace.offBoard(false); }); idle();
      check(!ChatPlace.box().isShowing(), pl + ": still minimised after the Start Screen");
      SwingUtilities.invokeAndWait(() -> check(ChatPlace.available() && ChatPlace.show(), "brought back")); idle();
      check(!ChatPlace.minimised() && ChatPlace.box().isShowing() && ChatPlace.lines.isVisible() && ChatPlace.unread() == 0, pl + ": back in view, the count cleared");
    }
    // the window has the system's minimise button: a frame, or on the Mac a dialog of the main window that asks for it
    SwingUtilities.invokeAndWait(() -> {
      Window f = ChatPlace.minimisable(frame, false), d = ChatPlace.minimisable(frame, true);
      check(f instanceof Frame, "elsewhere: a frame");
      check(d instanceof JDialog && d.getOwner() == frame && Boolean.TRUE.equals(((JDialog) d).getRootPane().getClientProperty("Window.minimizable")), "the Mac: a dialog of the main window with the minimise button");
      f.dispose(); d.dispose();
    });
    // going online brings a minimised chat back, a strip at least as high as asked; a place chosen does too
    SwingUtilities.invokeAndWait(() -> { ChatPlace.setPlace(ChatPlace.Place.BELOW); p.putInt("below", 80); ChatPlace.minimise(true); }); idle();
    SwingUtilities.invokeAndWait(() -> ChatPlace.openAtLeast(130)); idle();
    check(ChatPlace.box().isShowing() && ChatPlace.box().getHeight() >= 128, "going online: the chat back, 130 high (" + ChatPlace.box().getHeight() + ")");
    SwingUtilities.invokeAndWait(() -> { ChatPlace.minimise(true); ChatPlace.menuItems()[1].doClick(0); }); idle();
    check(ChatPlace.box().isShowing() && ChatPlace.place() == ChatPlace.Place.RIGHT, "a place chosen: the chat back, there");
    SwingUtilities.invokeAndWait(() -> { ChatPlace.minimise(true); ChatPlace.offBoard(true); ChatPlace.setPlace(ChatPlace.Place.WINDOW); ChatPlace.restoreLayout(ChatPlace.layoutState()); }); idle();
    check(!ChatPlace.isWindowOpen(), "a screen layout put back off the battlefield opens no chat window");
    SwingUtilities.invokeAndWait(() -> { ChatPlace.offBoard(false); ChatPlace.minimise(false); }); idle();
    SwingUtilities.invokeAndWait(() -> ChatPlace.minimise(true));
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.LINE)); idle();

    // kept on this computer: a new start comes up where the player left it
    SwingUtilities.invokeAndWait(() -> { frame.dispose(); ChatPlace.reset(); });
    SwingUtilities.invokeAndWait(() -> {
      JPanel g2 = new JPanel(); JPanel c2 = new JPanel(new BorderLayout()); c2.add(new JScrollPane(new JTextPane())); c2.add(new JTextField(), BorderLayout.SOUTH);
      ChatPlace.install(g2, c2, null);
    });
    check(ChatPlace.place() == ChatPlace.Place.LINE, "the place is kept for the next start");
    check(ChatPlace.minimised(), "minimised is kept for the next start");
    SwingUtilities.invokeAndWait(() -> ChatPlace.minimise(false));

    // the Quick setup's suggestion: only when the player has never chosen
    check(!ChatPlace.suggest(ChatPlace.Place.RIGHT), "a suggestion never overrides the player's choice");
    p.putBoolean("chosen", false);
    check(ChatPlace.suggest(ChatPlace.Place.RIGHT) && ChatPlace.place() == ChatPlace.Place.RIGHT, "a suggestion is taken when the player has not chosen");
    check(!p.getBoolean("chosen", true), "a suggestion is not the player's choice");

    // the menu: five places, the current one ticked; text falls back to English
    JMenuItem[] items = ChatPlace.menuItems();
    check(items.length == 5 && items[1].isSelected() && "On the right".equals(items[1].getText()), "the menu: five places, On the right ticked");

    // a screen layout (ScreenLayouts): kept as a line and put back
    String[] st = new String[1];
    SwingUtilities.invokeAndWait(() -> st[0] = ChatPlace.layoutState());
    check(st[0].startsWith("RIGHT;"), "layout line: " + st[0]);
    SwingUtilities.invokeAndWait(() -> ChatPlace.setPlace(ChatPlace.Place.WINDOW)); idle();
    check(ChatPlace.isWindowOpen(), "moved to a window");
    SwingUtilities.invokeAndWait(() -> ChatPlace.restoreLayout(st[0])); idle();
    check(!ChatPlace.isWindowOpen() && ChatPlace.place() == ChatPlace.Place.RIGHT && p.getBoolean("chosen", false), "layout put back: on the right, the window closed (" + ChatPlace.place() + ")");

    SwingUtilities.invokeAndWait(ChatPlace::reset);
    java.util.prefs.Preferences.userRoot().node(ChatPlace.prefsNode).removeNode();
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
}
