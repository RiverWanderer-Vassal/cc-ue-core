package ccue.vassal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.Action;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import VASSAL.tools.menu.ChildProxy;
import VASSAL.tools.menu.MenuItemProxy;
import VASSAL.tools.menu.MenuProxy;
import ccue.vassal.ModuleMenus.Place;

/** ModuleMenus: Help's places in the standard order whatever order the game fills them in, empty places left out, the
 *  scenario page moved into Community on request; Tools entries after Vassal's last dividing line, once, with Vassal's
 *  unused entries hidden. Prints ALL OK. */
public class ModuleMenusTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  static String label(ChildProxy<?> c) {
    if (c instanceof MenuProxy) return ((MenuProxy) c).getText() + " ›";
    if (c instanceof MenuItemProxy) return String.valueOf(((MenuItemProxy) c).getAction().getValue(Action.NAME));
    return "?";
  }
  static List<String> labels(ModuleMenus.Help h) {
    List<String> out = new ArrayList<>(); h.sink(c -> out.add(label(c))).install(); return out;
  }

  static ModuleMenus.Help sample() {
    ModuleMenus.Help h = new ModuleMenus.Help();
    // filled out of order on purpose
    h.item(Place.PRIVACY, "Privacy…", () -> { });
    h.item(Place.REPORT, "Report an issue…", () -> { });
    h.links(Place.COMMUNITY, "Community", new String[][] { { "commandsandcolors.net", "https://www.commandsandcolors.net" }, { "Rules FAQ", "https://x" } });
    h.item(Place.PLAYER_AIDS, "Player Aids", () -> { });
    h.menu(Place.RULES, new MenuProxy("Rules"));
    h.item(Place.SCENARIO_PAGE, "Scenario Page", () -> { });
    h.submenu(Place.SUBMIT, "Submit", Arrays.asList("A scenario…", "A feature request…"), Arrays.asList(() -> { }, () -> { }));
    h.item(Place.OWN_AIDS, "Board colours", () -> { });
    h.item(Place.OWN_AIDS, "Battle notes", () -> { });
    return h;
  }

  public static void main(String[] a) {
    List<String> l = labels(sample().scenarioPageInCommunity(false));
    check(l.equals(Arrays.asList("Rules ›", "Scenario Page", "Player Aids", "Board colours", "Battle notes", "Community ›", "Submit ›", "Report an issue…", "Privacy…")), "standard order: " + l);

    ModuleMenus.Help h = sample();   // the default: the scenario page in Community › (Mark, 30 Dec 2026)
    List<ChildProxy<?>> got = new ArrayList<>(); h.sink(got::add).install();
    List<String> l2 = new ArrayList<>(); for (ChildProxy<?> c : got) l2.add(label(c));
    check(!l2.contains("Scenario Page"), "page not loose when in Community: " + l2);
    MenuProxy community = null; for (ChildProxy<?> c : got) if (c instanceof MenuProxy && "Community".equals(((MenuProxy) c).getText())) community = (MenuProxy) c;
    check(community != null && community.getChildCount() == 3, "Community holds the page and its two links");

    ModuleMenus.Help guest = new ModuleMenus.Help();
    Action greyed = guest.item(Place.OWN_AIDS, "Battle notes", "no game open", () -> { });
    greyed.setEnabled(false);
    guest.item(Place.GUEST, "Welcome", () -> { });
    guest.menu(Place.RULES, new MenuProxy("Rules"));
    check(labels(guest).equals(Arrays.asList("Rules ›", "Battle notes", "Welcome")), "empty places left out");
    check(!greyed.isEnabled() && "no game open".equals(greyed.getValue(Action.SHORT_DESCRIPTION)), "greyed action with tip");

    ModuleMenus.Help reordered = sample().order(Arrays.asList(Place.PLAYER_AIDS, Place.RULES));
    check(labels(reordered).equals(Arrays.asList("Player Aids", "Rules ›")), "another order");

    // Tools
    JMenu tools = new JMenu("Tools");
    tools.add(new JMenuItem("Server status"));
    tools.addSeparator();
    tools.add(new JMenuItem("Refresh Counters"));
    tools.add(new JMenuItem("Debug Window"));
    ModuleMenus.Tools t = new ModuleMenus.Tools();
    t.item("Start Screen", "tip", () -> { });
    t.item("Import a classic game log…", null, () -> { });
    t.install(tools);
    t.install(tools);   // twice: nothing more
    List<String> tl = new ArrayList<>(), shown = new ArrayList<>();
    for (int i = 0; i < tools.getItemCount(); i++) if (tools.getItem(i) != null) { tl.add(tools.getItem(i).getText()); if (tools.getItem(i).isVisible()) shown.add(tools.getItem(i).getText()); }
    check(tl.equals(Arrays.asList("Server status", "Start Screen", "Import a classic game log…", "Refresh Counters", "Debug Window")), "tools order: " + tl);
    check(shown.equals(Arrays.asList("Server status", "Start Screen", "Import a classic game log…")), "Vassal's unused hidden: " + shown);
    check("tip".equals(t.items().get(0).getToolTipText()), "tools tip");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
