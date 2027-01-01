package ccue.vassal;

import java.awt.Component;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Core ServerPlay (from the games' copies, v0.240.0; shared services, step 2): the Host's parts it uses without a
 *  server. java ccue.vassal.ServerPlayTest */
public final class ServerPlayTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  static class Fake implements ServerPlay.Host {
    List<String> history = Arrays.asList("START", "MOVE|1", "SETTING|ALL|PUBLISH|x");
    public String prefix() { return "cctest"; }
    public ccue.ui.Strings words() { return (k, a) -> k + (a.length > 0 ? ":" + a[0] : ""); }
    public Component holder() { return null; }
    public String version() { return "0.1.1"; }
    public String moduleName() { return "Test"; }
    public String localName() { return "me"; }
    public boolean gameOpen() { return true; }
    public List<String> history() { return history; }
    public int historySize() { return history.size(); }
    public boolean lastStepRevealed() { return false; }
    public RoomLink.Awaiting awaiting(String mover) { return new RoomLink.Awaiting(mover, "continue", "1"); }
    public ServerPlay.Step replayed(String text, List<String> actions, String mover) { return new ServerPlay.Step(actions.size() == 2, awaiting(mover)); }
    public String firstSeat(String text) { return "TOP"; }
    public boolean keptHere(String action) { return action.startsWith("SETTING|ALL|PUBLISH|"); }
    public String actionKind(String action) { return action.split("\\|")[0]; }
    public String[] firstRefused(String text, List<String> actions) { return null; }
    public boolean busy() { return false; }
    public void refresh() { }
    public String mySeat() { return "TOP"; }
    public boolean botGame() { return false; }
    public void notOpened(Exception e) { }
    public String serviceLabel() { return "TEST01"; }
    public String diceGame() { return null; }
    public Map<String, String> seatArmies() { Map<String, String> m = new LinkedHashMap<>(); m.put("TOP", "FRENCH"); m.put("BOTTOM", "BRITISH"); return m; }
    public String rosterName(String seat) { return seat; }
    public String scenarioName() { return "TEST01"; }
    public String scenarioText(String scenario) { return "text"; }
    public void carry(String scenario, String text) { }
    public String receive(String sd, String action) { return null; }
    public void flash(String text) { }
    public String load(String scenario, List<String> actions, boolean keepCarried) { return null; }
    public void claimSide(String seat) { }
    public String refusalWhy(Exception e) { return "own".equals(e.getMessage()) ? "the game's words" : null; }
    public void warn(String text) { }
  }
  public static void main(String[] a) {
    Fake f = new Fake(); ServerPlay sp = new ServerPlay(f);
    check(ServerPlay.HOST == f && ServerPlay.CURRENT == sp, "the module's host and its ServerPlay kept once");
    check("cctest.serverGames".equals(ServerPlay.prefGames()) && "cctest.serverGamesAccount".equals(ServerPlay.prefAccountGames()), "the preference names keep the game's prefix (saved lists carry on)");
    check(sp.held(f.history).equals(Arrays.asList("START", "MOVE|1")), "a finished hidden-hands game's card records stay on this computer");
    check(sp.held(Arrays.asList("START")).equals(Arrays.asList("START")), "nothing held back otherwise");
    check(ServerPlay.sides("B001\tTOP+BOTTOM\tFrench+British\t4").equals(Arrays.asList("TOP", "BOTTOM")) && ServerPlay.sides(null).isEmpty(), "both seats of a game played from one computer");
    check("the game's words".equals(ServerPlay.reason(new Exception("own"))), "a refusal the game words itself");
    check("ui.server.unreachable".equals(ServerPlay.reason(new java.net.ConnectException("x"))), "no connection: said in the player's words");
    check("refused".equals(ServerPlay.reason(new DiceService.Refused(409, "refused"))), "the room's refusal as it says it");
    check(!sp.active() && !sp.mayClaim() && !sp.playingBack(), "no room open: nothing to send, claim or play back");
    check(ServerPlay.NAMES != null, "the player names share the host");
    check("French".equals(f.armyName("FRENCH")), "armyName: a nation's name reads French by default");
    ServerPlay.Host own = new Fake() { @Override public String armyName(String army) { return army; } };
    check("Sassanid Persian".equals(own.armyName("Sassanid Persian")), "armyName: a game keeps its scenario's side names");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
