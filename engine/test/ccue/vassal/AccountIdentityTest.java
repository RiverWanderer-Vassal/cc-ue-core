package ccue.vassal;

import ccue.table.Identity;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

/**
 * The account identity (Identity.fromSeed, AccountIdentity): offline, the key made from a seed is the same every time,
 * signs and verifies, and its secrets don't depend on the key's encoding. With -Dccue.diceUrl=http://127.0.0.1:8787 and
 * the service's local dev server with the stand-in Discord (fairplay-service scripts/discord-smoke.mjs --stand-in), two
 * computers sign in as one Discord account and end up with the same account identity, and Unlink signs both out.
 */
public class AccountIdentityTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    byte[] seed = new byte[32]; new SecureRandom().nextBytes(seed);
    long t0 = System.nanoTime();
    Identity x = Identity.fromSeed(seed), y = Identity.fromSeed(seed.clone());
    check((System.nanoTime() - t0) / 1_000_000 < 2000, "making the key from a seed is quick (" + (System.nanoTime() - t0) / 1_000_000 + " ms for two)");
    check(x.tag().equals(y.tag()) && x.publicKey().equals(y.publicKey()), "one seed, one key: the same tag and public key every time");
    check(java.util.Arrays.equals(x.secret("p"), y.secret("p")) && !java.util.Arrays.equals(x.secret("p"), x.secret("q")), "the same secrets every time; one per purpose");
    String sig = x.sign("challenge-1");
    check(Identity.verify(x.tag(), y.publicKey(), "challenge-1", sig), "a signature by the seed's key verifies with its public key (the point is right)");
    check(!Identity.verify(x.tag(), x.publicKey(), "challenge-2", sig), "and not for another challenge");
    byte[] other = seed.clone(); other[0] ^= 1;
    Identity z = Identity.fromSeed(other);
    check(!z.tag().equals(x.tag()) && !java.util.Arrays.equals(z.secret("p"), x.secret("p")), "another seed, another identity");
    check(x.isAccount() && !Identity.fresh().isAccount(), "an account identity says so; a computer's own does not");
    boolean refused = false; try { x.export("pw".toCharArray()); } catch (IllegalStateException e) { refused = true; }
    check(refused, "an account identity is never exported (it comes from the service)");
    // A known answer, so a change to the derivation can't slip by: this must never change, or every player loses their seats.
    Identity k = Identity.fromSeed(new byte[32]);
    check("5e37e448de7389b41d15f5c1".equals(k.tag()), "known answer: the zero seed's tag is still 5e37e448de7389b41d15f5c1");
    check("ue1:".equals(AccountIdentity.ROSTER_PREFIX) && AccountIdentity.rosterIdOf(k).startsWith("ue1:"), "known answer: roster ids start ue1:");

    // AccountIdentity on plain maps (no VASSAL): local identity first, then the account's
    Map<String, String> prefs = new HashMap<>();
    AccountIdentity ai = new AccountIdentity(prefs::get, prefs::put);
    check(!ai.signedIn() && ai.current() == ai.local() && ai.rosterId() == null && ai.name() == null, "not signed in: the computer's own identity, no roster id, no name");
    ai.adoptSeed(seed, true, "Mark");
    check(ai.signedIn() && ai.current().tag().equals(x.tag()) && "Mark".equals(ai.name()), "signed in: the account identity and its name");
    String rid = ai.rosterId();
    check(rid.startsWith(AccountIdentity.ROSTER_PREFIX) && rid.length() == AccountIdentity.ROSTER_PREFIX.length() + 32, "a roster id of its own kind: " + rid.substring(0, 8) + "…");
    AccountIdentity again = new AccountIdentity(prefs::get, prefs::put);
    check(again.signedIn() && again.current().tag().equals(x.tag()) && rid.equals(again.rosterId()) && again.local().tag().equals(ai.local().tag()), "kept through a restart");
    again.signedOut();
    AccountIdentity out = new AccountIdentity(prefs::get, prefs::put);
    check(!out.signedIn() && out.current() == out.local() && out.account() != null && rid.equals(out.rosterId()), "signed out: new seats go back to the computer's own; the account identity stays for seats taken with it");

    String url = System.getProperty("ccue.diceUrl");
    if (url != null) online(url);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }

  /** Two computers of one player against the local service and its stand-in Discord. */
  static void online(String url) throws Exception {
    Map<String, String> p1 = new HashMap<>(), p2 = new HashMap<>(), p3 = new HashMap<>();
    AccountIdentity c1 = new AccountIdentity(p1::get, p1::put), c2 = new AccountIdentity(p2::get, p2::put), c3 = new AccountIdentity(p3::get, p3::put);
    check(!c1.refresh(url) && !c1.signedIn(), "a computer not signed in stays on its own identity");
    link(url, AccountIdentity.serviceSecret(c1.local()), "a"); link(url, AccountIdentity.serviceSecret(c2.local()), "a"); link(url, AccountIdentity.serviceSecret(c3.local()), "b");
    final int[] told = { 0 }; c1.onChange.add(() -> told[0]++);
    check(c1.refresh(url) && c1.signedIn() && told[0] == 1, "signed in with Discord: computer 1 takes the account identity (and says so)");
    c2.refresh(url); c3.refresh(url);
    check(c2.signedIn() && c2.current().tag().equals(c1.current().tag()) && c2.rosterId().equals(c1.rosterId()), "computer 2, the same Discord account: the same identity and roster id");
    check(c3.signedIn() && !c3.current().tag().equals(c1.current().tag()), "another player's account: another identity");
    check(c1.name() != null && c1.name().startsWith("Mark"), "the player's name is the account's (" + c1.name() + ")");
    RoomLink.Notes n = RoomLink.Notes.me(url, AccountIdentity.serviceSecret(c1.current()));
    check(n.linked, "the service knows the account identity as the same signed-in player");
    check(!c1.refresh(url), "a second check changes nothing");
    RoomLink.Notes.unlink(url, AccountIdentity.serviceSecret(c2.current()));
    c1.refresh(url); c2.refresh(url);
    check(!c1.signedIn() && !c2.signedIn() && c1.account() != null, "Unlink on one computer signs both out; the account identity is kept for its seats");
    check(c3.refresh(url) == false && c3.signedIn(), "the other player stays signed in");
    link(url, AccountIdentity.serviceSecret(c2.local()), "a");
    String before = c1.account().tag();
    c2.refresh(url);
    check(c2.signedIn() && c2.current().tag().equals(before), "signing in again gives back the same identity");
  }

  static void link(String url, String secret, String code) throws Exception {
    HttpClient h = HttpClient.newHttpClient();
    String body = "{\"secret\":\"" + secret + "\"}";
    String r = h.send(HttpRequest.newBuilder(URI.create(url + "/players/link")).header("content-type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString()).body();
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("state=([0-9a-f]{32})").matcher(r);
    if (!m.find()) throw new IllegalStateException("no sign-in link: " + r);
    h.send(HttpRequest.newBuilder(URI.create(url + "/discord/callback?code=" + code + "&state=" + m.group(1))).GET().build(), HttpResponse.BodyHandlers.ofString());
  }
}
