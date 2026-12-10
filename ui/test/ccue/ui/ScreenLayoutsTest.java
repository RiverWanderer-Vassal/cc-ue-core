package ccue.ui;

import java.util.prefs.Preferences;

/** ScreenLayouts: a layout kept for each set of screens, put back when the screens change (no display needed). */
public class ScreenLayoutsTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }
  static String chat = "BELOW", hand = "AUTO";

  public static void main(String[] a) throws Exception {
    ScreenLayouts.prefsNode = "ccue-test/screenLayouts-" + System.nanoTime();
    ScreenLayouts.add(ScreenLayouts.part("chat", () -> chat, v -> chat = v));
    ScreenLayouts.add(ScreenLayouts.part("hand", () -> hand, v -> hand = v));
    ScreenLayouts.add(ScreenLayouts.part("hand", () -> hand, v -> hand = v));
    check(ScreenLayouts.parts.size() == 2, "a part added twice is kept once");

    String lap = "1440x900", desk = "2560x1440+1440x900";
    check(!ScreenLayouts.known(lap), "nothing kept at first");
    check(!ScreenLayouts.restore(lap), "nothing to put back");
    ScreenLayouts.save(lap);
    check(ScreenLayouts.known(lap), "laptop layout kept");

    // a monitor plugged in: first time, so the game's starting layout for a desktop
    String[] first = new String[1];
    ScreenLayouts.firstTime = s -> { first[0] = s; chat = "RIGHT"; hand = "SIDE"; };
    ScreenLayouts.current = lap;
    switchTo(desk);
    check(desk.equals(first[0]) && chat.equals("RIGHT"), "new screens start from the game's layout");
    ScreenLayouts.save(desk);
    chat = "WINDOW"; ScreenLayouts.save(desk);  // the player moves the chat out on the big screen

    // unplugged: the laptop layout comes back
    first[0] = null; String[] told = new String[1]; ScreenLayouts.onSwitch = s -> told[0] = s;
    switchTo(lap);
    check(chat.equals("BELOW") && hand.equals("AUTO") && first[0] == null, "laptop layout put back: " + chat + "/" + hand);
    check(lap.equals(told[0]), "game told of the switch");
    // plugged in again: the desktop layout the player left
    switchTo(desk);
    check(chat.equals("WINDOW") && hand.equals("SIDE"), "desktop layout put back: " + chat + "/" + hand);

    // a part that fails does not stop the others
    ScreenLayouts.add(ScreenLayouts.part("broken", () -> { throw new IllegalStateException(); }, v -> { throw new IllegalStateException(); }));
    chat = "LEFT"; ScreenLayouts.save(lap); chat = "BELOW"; check(ScreenLayouts.restore(lap) && chat.equals("LEFT"), "a broken part is skipped");

    check(ScreenLayouts.looksLikeLaptop("1440x900") && ScreenLayouts.looksLikeLaptop("1680x1050"), "one small screen is a laptop");
    check(!ScreenLayouts.looksLikeLaptop("2560x1440") && !ScreenLayouts.looksLikeLaptop(desk), "a big screen or two screens is a desktop");
    check(ScreenLayouts.looksLikeLaptop("headless"), "no display: laptop");
    check(ScreenLayouts.clean("2560x1440+1440x900").equals("2560x1440+1440x900"), "signature is a node name");

    ScreenLayouts.forget();
    check(!ScreenLayouts.known(lap) && !ScreenLayouts.known(desk), "forget clears every layout");
    Preferences.userRoot().node("ccue-test").removeNode();
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad > 0) System.exit(1);
  }
  /** The timer sees new screens (after its last look kept the layout). */
  static void switchTo(String sig) { ScreenLayouts.seen(ScreenLayouts.current); ScreenLayouts.seen(sig); }
}
