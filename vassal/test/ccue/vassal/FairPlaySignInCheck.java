package ccue.vassal;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

/**
 * Fair Play sign-in and bans (fairplay-service 0.6.15+, Mark 13 Dec 2026). The offline part always runs: the refusals
 * read as they should. With -Dccue.diceUrl the four cases run against a local service and the stand-in Discord:
 * <pre>
 *   node scripts/discord-smoke.mjs --stand-in
 *   npx wrangler dev --var DISCORD_API:http://127.0.0.1:8799 --var DISCORD_BOT_TOKEN:test --var DISCORD_CLIENT_SECRET:test \
 *     --var REQUIRE_SIGNIN:CCNue,CCAue,CCMue,CCSBue --var BAN_SYNC_MINUTES:0
 *   java -Dccue.diceUrl=http://127.0.0.1:8787 -cp &lt;out&gt; ccue.vassal.FairPlaySignInCheck
 * </pre>
 * Prints ALL OK.
 */
public class FairPlaySignInCheck {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "PASS  " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] args) throws Exception {
    DiceService.Refused daily = new DiceService.Refused(429, "this address has asked for as many secured rolls as it may today; try again tomorrow (UTC)");
    check(daily.daily() && daily.capacity() && !daily.signIn() && !daily.banned(), "a used-up daily share is capacity: rolled here, not retried");
    DiceService.Refused flood = new DiceService.Refused(429, "too many roll requests from this address; try again shortly");
    check(!flood.daily() && !flood.capacity(), "a short burst limit is still waited out");
    check(new DiceService.Refused(503, "this module has started as many secured games as it may today").capacity(), "the module's daily share (503) is capacity");
    DiceService.Refused si = new DiceService.Refused(401, "sign in with Discord first (Tools › Sign in with Discord…) to use Fair Play dice");
    check(si.signIn() && !si.banned() && !si.capacity(), "401: sign in");
    DiceService.Refused ban = new DiceService.Refused(403, "this Discord account is banned from the games server, so it can't use the Fair Play service");
    check(ban.banned() && !ban.signIn() && !ban.capacity(), "403 banned: banned");
    check(!new DiceService.Refused(403, "wrong token for this seat").banned(), "another 403 is not a ban");

    ccue.ui.Strings none = (k, x) -> k, mine = (k, x) -> k.equals("ui.signin.menu") ? "Mit Discord anmelden…" : k;
    check(FairPlaySignIn.t(none, "ui.signin.menu").equals("Sign in with Discord…"), "a module without the words gets English");
    check(FairPlaySignIn.t(mine, "ui.signin.menu").equals("Mit Discord anmelden…"), "a module's own word wins");
    check(FairPlaySignIn.t(none, "ui.signin.signedInAs", "Mark").equals("Signed in with Discord as Mark."), "arguments filled in");
    check(FairPlaySignIn.t(none, "ui.fairplay.banned").contains("module's maintainer"), "apostrophes kept");
    check(FairPlaySignIn.why(none, si).equals("sign in with Discord to use online dice") && FairPlaySignIn.why(none, ban).contains("banned"), "why: our words for sign-in and bans");

    String url = System.getProperty("ccue.diceUrl");
    if (url == null) { System.out.println("(online part SKIPPED: no -Dccue.diceUrl)"); finish(); return; }
    url = url.replaceAll("/+$", "");
    ccue.engine.Fair.SERVICE_MODULE = "CCNue";
    Map<String, String> prefs = new HashMap<>();
    AccountIdentity ai = new AccountIdentity(prefs::get, prefs::put);
    DiceService.player = () -> ai.signedIn() ? AccountIdentity.serviceSecret(ai.account()) : null;

    // 1. not signed in: refused, asking for sign-in
    try { DiceService.newGame("FairPlaySignInCheck"); check(false, "a game without sign-in is refused"); }
    catch (DiceService.Refused e) { check(e.signIn(), "a game without sign-in is refused (401: " + e.getMessage() + ")"); }

    // 2. signed in with Discord (stand-in user 444): the game starts and rolls
    AccountIdentityTest.link(url, AccountIdentity.serviceSecret(ai.local()), "d");
    ai.refresh(url);
    check(ai.signedIn(), "signed in with Discord");
    String solo = DiceService.newGame("FairPlaySignInCheck", true);
    check(solo != null && DiceService.roll(solo, 1, "ab").seed != null, "a solo game needs no sign-in, and rolls");
    String g = DiceService.newGame("FairPlaySignInCheck");
    check(g != null && g.matches("[0-9a-f]{32}"), "signed in, the game starts");
    check(DiceService.roll(g, 1, "a1".repeat(32)).n == 1, "and rolls");

    // 3. banned on the Discord server: refused when starting a game and when rolling in the game it started
    standIn("{\"perm\":true}"); standIn("{\"id\":\"444\",\"on\":true}");
    sync(url);
    try { DiceService.newGame("FairPlaySignInCheck"); check(false, "a banned player can't start a game"); }
    catch (DiceService.Refused e) { check(e.banned(), "a banned player can't start a game (403: " + e.getMessage() + ")"); }
    try { DiceService.roll(g, 2, "a2".repeat(32)); check(false, "nor roll in the game they started"); }
    catch (DiceService.Refused e) { check(e.banned(), "nor roll in the game they started"); }

    // 4. unbanned: plays again
    standIn("{\"id\":\"444\",\"on\":false}");
    sync(url);
    check(DiceService.roll(g, 2, "a2".repeat(32)).n == 2, "unbanned, the game rolls again");
    check(DiceService.newGame("FairPlaySignInCheck") != null, "and a new game starts");
    finish();
  }

  static final HttpClient H = HttpClient.newHttpClient();
  static void standIn(String body) throws Exception {
    H.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:8799/_ban")).POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
  }
  /** Starting any game copies the ban list (BAN_SYNC_MINUTES 0): a module that needs no sign-in, then a moment. */
  static void sync(String url) throws Exception {
    H.send(HttpRequest.newBuilder(URI.create(url + "/games")).header("content-type", "application/json")
      .POST(HttpRequest.BodyPublishers.ofString("{\"module\":\"WeimarXE\"}")).build(), HttpResponse.BodyHandlers.ofString());
    Thread.sleep(1500);
  }
  static void finish() {
    System.out.println(fails == 0 ? "FairPlaySignInCheck: ALL OK" : "FairPlaySignInCheck: " + fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
