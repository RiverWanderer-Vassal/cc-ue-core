package ccue.vassal;

import java.util.*;
import VASSAL.configure.BooleanConfigurer;
import VASSAL.configure.Configurer;
import VASSAL.configure.StringConfigurer;

/** Core ChangedSettings: which settings are off their default, reset, names, English words. Headless. */
public final class ChangedSettingsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BooleanConfigurer sound = new BooleanConfigurer("x.SOUND", "Sound:", true);
    StringConfigurer layout = new StringConfigurer("x.HAND", "Hand layout", "Auto");
    BooleanConfigurer tilt = new BooleanConfigurer("x.TILT", "Tilt", false);
    List<Object[]> restorable = new ArrayList<>();
    restorable.add(new Object[] { sound, true }); restorable.add(new Object[] { layout, "Auto" }); restorable.add(new Object[] { tilt, false });
    check(ChangedSettings.changed(restorable).isEmpty(), "all at default");
    sound.setValue(false); layout.setValue("Column");
    List<Object[]> ch = ChangedSettings.changed(restorable);
    check(ch.size() == 2 && ch.get(0)[0] == sound && ch.get(1)[0] == layout, "two changed, in order");
    int[] applied = { 0 };
    ChangedSettings.reset(null, Collections.singletonList(ch.get(0)), Collections.singletonList(() -> applied[0]++));
    check(Boolean.TRUE.equals(sound.getValue()) && "Column".equals(layout.getValueString()) && applied[0] == 1, "one reset, applied");
    ChangedSettings.Host h = new ChangedSettings.Host() {
      @Override public String text(String key, Object... args) { return "ui.changed.on".equals(key) ? "Marche" : null; }
      @Override public String where(String key) { return "Look"; }
      @Override public String name(Configurer c) { return c == tilt ? "Tilted battlefield" : null; }
      @Override public String prefix() { return "x."; }
    };
    check(ChangedSettings.name(h, sound).equals("Sound") && ChangedSettings.name(h, tilt).equals("Tilted battlefield"), "names");
    check(ChangedSettings.shown(h, "true").equals("Marche") && ChangedSettings.shown(h, "false").equals("Off"), "the game's words, else English");
    check(ChangedSettings.t(h, "ui.changed.count", 1).equals("1 setting changed") && ChangedSettings.t(h, "ui.changed.count", 3).equals("3 settings changed"), "count");
    ChangedSettings.reset(null, ChangedSettings.changed(restorable), Collections.emptyList());
    check(ChangedSettings.changed(restorable).isEmpty(), "reset all");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
