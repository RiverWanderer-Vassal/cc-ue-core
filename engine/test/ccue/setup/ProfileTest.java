package ccue.setup;

import java.util.*;

/** The Quick setup's profile and words (no display). Run: java -cp <out> ccue.setup.ProfileTest (prints ALL OK). */
public class ProfileTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }
  public static void main(String[] a) {
    Profile d = new Profile();
    check(d.equals(Profile.DEFAULTS), "a new profile is the defaults");
    check(d.soloMode == Profile.SoloMode.NORMAL && d.automation == Profile.Automation.STANDARD && d.show == Profile.Show.STANDARD && d.help == Profile.BoardHelp.FULL && d.sound == Profile.Sound.ON, "defaults are today's settings");
    check(Profile.Automation.values()[0] == Profile.Automation.HANDS_ON, "no Manual level (Mark, 22 Nov 2026)");
    Profile p = d.copy();
    p.soloMode = Profile.SoloMode.CDG; p.automation = Profile.Automation.FULL; p.sound = Profile.Sound.KEY_MOMENTS; p.displayName = "Mark B; =100% sure"; p.discord = "river"; p.results = true;
    Profile q = Profile.decode(p.encode());
    check(q.equals(p), "encode and decode round trip: " + p.encode());
    check(q.displayName.equals("Mark B; =100% sure"), "escaped name kept: " + q.displayName);
    check(p.changedFrom(d).equals(Arrays.asList("automation", "sound", "soloMode", "displayName", "discord", "results")), "changed fields: " + p.changedFrom(d));
    check(d.changedFrom(d.copy()).isEmpty(), "nothing changed");
    Profile old = Profile.decode("automation=MANUAL;show=BRISK;future=1;units=HEXES");
    check(old.automation == Profile.Automation.STANDARD && old.show == Profile.Show.BRISK && old.units == Profile.Units.BLOCKS, "unknown values and fields ignored");
    check(Profile.Automation.values().length == 3 && Profile.decode("automation=ASSISTED").automation == Profile.Automation.FULL, "three levels; a stored Assisted reads as Full auto (Mark, 19 Dec 2026)");
    check(!SetupStrings.EN.containsKey("setup.automation.ASSISTED"), "no Assisted answer");
    check(Profile.BoardHelp.values()[0] == Profile.BoardHelp.CLEAN && Profile.Show.values()[0] == Profile.Show.BRISK && Profile.decode("show=NONE").show == Profile.Show.BRISK && Profile.Sound.values()[0] == Profile.Sound.OFF
        && Profile.Automation.values()[2] == Profile.Automation.FULL && Profile.Units.values()[0] == Profile.Units.LABELS, "every page: closest to the board game first, most help last (Mark, 19 Dec 2026)");
    check(Profile.decode(null).equals(d) && Profile.decode("skipped").equals(d), "empty or skipped: defaults");
    // the boxes owned (Mark, 24 Dec 2026)
    check(d.owned.isEmpty() && !d.ownedAsked, "no boxes, not asked, by default");
    Profile o = new Profile(); o.owned.add(0); o.owned.add(5); o.owned.add(1); o.ownedAsked = true;
    Profile o2 = Profile.decode(o.encode());
    check(o2.ownedAsked && o2.owned.toString().equals("[0, 1, 5]") && o.encode().contains("owned=0,1,5"), "boxes kept: " + o.encode());
    check(Profile.decode("owned=0,x,99999,3;ownedAsked=true").owned.toString().equals("[0, 3]"), "odd box values ignored");
    check(Profile.decode("automation=FULL").owned.isEmpty() && !Profile.decode("automation=FULL").ownedAsked, "an answer from before v0.114.0 has not been asked");
    // every word the pages use has English
    List<String> keys = new ArrayList<>(Arrays.asList("setup.title", "setup.welcome.text", "setup.step", "setup.aboutButton", "setup.summary.head"));
    for (Enum<?>[] vs : new Enum<?>[][] { Profile.Experience.values(), Profile.Style.values(), Profile.Automation.values(), Profile.BoardHelp.values(), Profile.Show.values(), Profile.Units.values(), Profile.Opponent.values(), Profile.Screen.values() })
      for (Enum<?> v : vs) { String f = field(v); keys.add("setup." + f + "." + v.name()); keys.add("setup." + f + "." + v.name() + ".text"); keys.add("setup." + f + ".head"); }
    for (Profile.Earlier e : Profile.Earlier.values()) if (e != Profile.Earlier.ANY) { keys.add("setup.experience." + e.name()); keys.add("setup.experience." + e.name() + ".text"); }
    for (Profile.Sound s : Profile.Sound.values()) keys.add("setup.sound." + s.name());
    for (Profile.SoloMode s : Profile.SoloMode.values()) keys.add("setup.solo." + s.name());
    for (String f : Profile.FIELDS) keys.add("setup.field." + f);
    for (String k : keys) check(SetupStrings.EN.containsKey(k), "English for " + k);
    check(SetupStrings.t((k, x) -> k, "setup.step", 2, 8).equals("Question 2 of 8"), "fallback with arguments");
    check(SetupStrings.t((k, x) -> k, "setup.experience.VASSAL").equals("I've played it on Vassal"), "apostrophe: " + SetupStrings.t((k, x) -> k, "setup.experience.VASSAL"));
    check(SetupStrings.t((k, x) -> k, "setup.experience.ASSISTED", "the v5 module").equals("I've played on Vassal and prefer the v5 module"), "earlier module named");
    Profile v5 = new Profile(); v5.experience = Profile.Experience.VASSAL; v5.earlier = Profile.Earlier.ASSISTED;
    check(Profile.decode(v5.encode()).equals(v5) && Profile.decode("experience=VASSAL").earlier == Profile.Earlier.ANY, "earlier stored; older answers read as any");
    Profile desk = new Profile(); desk.screen = Profile.Screen.DESKTOP;
    check(Profile.decode(desk.encode()).screen == Profile.Screen.DESKTOP && Profile.decode("units=BLOCKS").screen == Profile.Screen.LAPTOP, "screen stored; older answers read as laptop");
    check(SetupStrings.EN.containsKey("setup.screen.note"), "screen note");
    check(SetupStrings.t((k, x) -> "Fragen", "setup.title").equals("Fragen"), "the game's words first");
    // One look page (Mark, 19 Dec 2026): Ultimate Edition / Like the v4 module / Customise
    java.util.function.Predicate<Profile.Units> all = u -> true, noLabels = u -> u != Profile.Units.LABELS;
    check(new Profile().lookOf(false, all) == Profile.Look.UE && Profile.DEFAULTS.look == Profile.Look.UE, "the defaults are the Ultimate Edition look");
    Profile v = new Profile(); v.lookPreset(Profile.Look.V4, false, all);
    check(v.style == Profile.Style.TABLE && v.automation == Profile.Automation.HANDS_ON && v.help == Profile.BoardHelp.CLEAN && v.show == Profile.Show.BRISK && v.units == Profile.Units.LABELS && v.lookOf(false, all) == Profile.Look.V4, "v4 look: board game pace, hands on, clean, brisk, v4 counters");
    v.lookPreset(Profile.Look.V4, false, noLabels); check(v.units == Profile.Units.BLOCKS, "v4 look without counters: blocks");
    Profile u = new Profile(); u.lookPreset(Profile.Look.UE, true, all);
    check(u.show == Profile.Show.BRISK && new Profile().lookOf(true, all) == Profile.Look.UE, "slow computer: Ultimate Edition plays Brisk and still reads as UE");
    Profile c = new Profile(); c.units = Profile.Units.LABELS; check(c.lookOf(false, all) == Profile.Look.CUSTOM, "Toganalper's mix (modern look, v4 counters) is Customise");
    check(!Profile.decode("automation=FULL").lookStored && Profile.decode("look=V4").lookStored && Profile.decode("look=V4").look == Profile.Look.V4, "a stored look is known as chosen");
    { // takeShared (Mark, 29 Dec 2026): only answers that mean the same in this game
      Profile src = new Profile(); src.automation = Profile.Automation.HANDS_ON; src.sound = Profile.Sound.KEY_MOMENTS; src.units = Profile.Units.LABELS;
      src.opponent = Profile.Opponent.COMPUTER; src.soloMode = Profile.SoloMode.CDG; src.screen = Profile.Screen.DESKTOP; src.displayName = "Other"; src.bgg = "b";
      src.experience = Profile.Experience.NEW; src.owned.add(1); src.ownedAsked = true; src.testReports = false;
      QuickSetupGame plain = new QuickSetupGame() { public Profile current() { return new Profile(); } public void apply(Profile p) { }
        public boolean offers(Profile.Units u) { return u != Profile.Units.LABELS; } public boolean offersComputer() { return false; } };
      Profile t = new Profile(); t.displayName = "Mine"; t.takeShared(src, plain);
      check(t.automation == Profile.Automation.HANDS_ON && !t.testReports, "levels and sharing taken");
      check(t.sound == Profile.Sound.ON && t.units == Profile.Units.BLOCKS && t.opponent == Profile.Opponent.ONLINE && t.soloMode == Profile.SoloMode.NORMAL && t.screen == Profile.Screen.LAPTOP, "what the game lacks is left");
      check("Mine".equals(t.displayName) && "b".equals(t.bgg), "own names kept, empty ones filled");
      check(t.experience == Profile.Experience.BOARD_GAME && t.owned.isEmpty() && !t.ownedAsked, "experience and boxes not taken");
    }
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad > 0) System.exit(1);
  }
  static String field(Enum<?> v) {
    if (v instanceof Profile.BoardHelp) return "help";
    String n = v.getClass().getSimpleName(); return Character.toLowerCase(n.charAt(0)) + n.substring(1);
  }
}
