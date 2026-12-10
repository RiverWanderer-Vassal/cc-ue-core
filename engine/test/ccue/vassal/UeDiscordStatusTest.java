package ccue.vassal;

import ccue.discord.DiscordActivity;
import java.util.Arrays;

/** The lines of a UE module's Discord status at each level (no Vassal, no Discord). Prints ALL OK. */
public class UeDiscordStatusTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { System.out.println("FAIL " + what); bad++; } }
  static boolean eq(Object a, Object b) { return a == null ? b == null : a.equals(b); }

  static UeDiscordStatus.Facts facts(String level) {
    UeDiscordStatus.Facts f = new UeDiscordStatus.Facts();
    f.level = level; f.name = "C&C Napoleonics"; f.version = "0.1.260"; f.vassalVersion = "3.8.1"; f.start = 1700000000L;
    f.asset = "ccn";
    return f;
  }

  public static void main(String[] a) {
    DiscordActivity x = facts(UeDiscordStatus.LEVEL_BATTLE).toActivity(null);
    check(eq("C&C Napoleonics", x.getDetails()) && eq("Choosing a scenario", x.getState()), "no game: " + x);
    check(eq("ccn", x.getLargeImage()) && eq("C&C Napoleonics 0.1.260", x.getLargeText()), "the module's asset is the picture");
    check(eq(UeDiscordStatus.VASSAL_IMAGE, x.getSmallImage()) && eq("Vassal 3.8.1", x.getSmallText()), "the Vassal logo is the badge");
    check(eq(1700000000L, x.getStartTimestamp()), "timer");

    UeDiscordStatus.Facts f = facts(UeDiscordStatus.LEVEL_BATTLE);
    f.scenario = "Ligny (1815)"; f.progress = "Turn 6";
    x = f.toActivity(null);
    check(eq("C&C Napoleonics · Ligny (1815)", x.getDetails()) && eq("Solo · Turn 6", x.getState()), "solo at battle: " + x);
    f.bot = "Bernabot";
    check(eq("Solo · vs Bernabot · Turn 6", f.toActivity(null).getState()), "against the bot: " + f.toActivity(null).getState());

    f.level = UeDiscordStatus.LEVEL_GAME;
    x = f.toActivity(null);
    check(eq("C&C Napoleonics", x.getDetails()) && eq("Solo", x.getState()), "game only hides battle, turn and bot: " + x);

    f = facts(UeDiscordStatus.LEVEL_BATTLE);
    f.scenario = "Ligny (1815)"; f.progress = "French 3 – 2"; f.online = true; f.otherPlayers = Arrays.asList("Gonzo");
    check(eq("Online · 2 players · French 3 – 2", f.toActivity(null).getState()), "online at battle: count, no names: " + f.toActivity(null).getState());
    f.level = UeDiscordStatus.LEVEL_EVERYTHING;
    check(eq("Online vs Gonzo · French 3 – 2", f.toActivity(null).getState()), "everything names the opponent");
    f.otherPlayers = null;
    check(eq("Online · French 3 – 2", f.toActivity(null).getState()), "online, nobody else in the room");

    f = facts(UeDiscordStatus.LEVEL_BATTLE);
    f.scenario = "Ligny (1815)"; f.reviewing = true;
    x = f.toActivity(null);
    check(eq("C&C Napoleonics · Reviewing a log", x.getDetails()) && x.getState() == null, "log at battle: " + x);
    f.level = UeDiscordStatus.LEVEL_GAME;
    check(eq("Reviewing a log", f.toActivity(null).getState()), "log at game only");

    f = facts(UeDiscordStatus.LEVEL_BATTLE);
    f.asset = null; f.image = "https://example.com/ccn.png";
    check(eq("https://example.com/ccn.png", f.toActivity(null).getLargeImage()), "https picture when no asset");
    f.image = "images/box.png";
    x = f.toActivity(null);
    check(eq(UeDiscordStatus.VASSAL_IMAGE, x.getLargeImage()) && x.getSmallImage() == null, "otherwise the Vassal logo");

    f = facts(UeDiscordStatus.LEVEL_BATTLE);
    f.scenario = "Wagram (1809)"; f.battleAsset = "ccn6"; f.battleAssetText = "Expansion #6: EPIC Napoleonics";
    x = f.toActivity(null);
    check(eq("ccn6", x.getLargeImage()) && eq("Expansion #6: EPIC Napoleonics", x.getLargeText()), "the battle's box: " + x);
    f.level = UeDiscordStatus.LEVEL_GAME;
    check(eq("ccn", f.toActivity(null).getLargeImage()), "game only keeps the module's picture");
    f.level = UeDiscordStatus.LEVEL_BATTLE; f.scenario = null;
    check(eq("ccn", f.toActivity(null).getLargeImage()), "no battle, the module's picture");

    f = facts(UeDiscordStatus.LEVEL_BATTLE);
    f.libraryProject = "CCNapoleonicsUE"; f.findGameUrl = "https://discord.gg/example";
    x = f.toActivity(null);
    check(x.getButtons().size() == 2 && eq("https://vassalengine.org/library/projects/CCNapoleonicsUE", x.getButtons().get(0).getUrl())
      && eq("Find a game", x.getButtons().get(1).getLabel()), "Get the module and Find a game buttons");
    f.moduleUrl = UeDiscordStatus.releasesPage("ccn");
    check(eq("https://github.com/RiverWanderer-Vassal/vassal-module-issues/releases?q=ccn-v&expanded=true", f.toActivity(null).getButtons().get(0).getUrl()), "the release page wins over the library");
    check(UeDiscordStatus.releasesPage("c c") == null, "bad key gives no page");
    check(UeDiscordStatus.libraryPage("../etc") == null && UeDiscordStatus.libraryPage(null) == null, "bad slugs give no page");

    String[] labels = { "Rien", "Le jeu", "Le jeu et la bataille", "Tout" };
    check(eq(UeDiscordStatus.LEVEL_EVERYTHING, UeDiscordStatus.levelOf("Tout", labels)), "a translated label reads back");
    check(eq(UeDiscordStatus.LEVEL_NOTHING, UeDiscordStatus.levelOf("Nothing", labels)), "an English label still reads back");
    check(eq(UeDiscordStatus.LEVEL_BATTLE, UeDiscordStatus.levelOf(null, labels)), "default: the game and the battle");

    // v0.90.0: no choice any more; an old Nothing is kept, anything else is the one status
    check(eq(UeDiscordStatus.LEVEL_NOTHING, UeDiscordStatus.fixedLevel(UeDiscordStatus.levelOf("Nothing", labels))), "an old Nothing stays Nothing");
    for (String v : new String[] { null, "The game only", "Tout", "battle" })
      check(eq(UeDiscordStatus.LEVEL_BATTLE, UeDiscordStatus.fixedLevel(UeDiscordStatus.levelOf(v, labels))), "one status for " + v);

    check(eq("Le jeu", UeDiscordStatus.t((k, args) -> k.equals("discord.level.game") ? "Le jeu" : k, "discord.level.game")), "the game's words win");
    check(eq("Online vs A, B", UeDiscordStatus.t((k, args) -> k, "discord.onlineVs", "A, B")), "English when the game has none");

    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
}
