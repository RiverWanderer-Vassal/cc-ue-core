package ccue.vassal;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Locked alpha content (AlphaContent). Offline: a locked file opens only with its wave's key and under its own name,
 * the loader opens name.enc when name is missing, keys survive in the preference and are replaced by each answer. With
 * -Dccue.diceUrl=http://127.0.0.1:8787 -Dccue.alphaCode=<the testers' code> and the service's dev server (see
 * fairplay-service scripts/alpha-smoke.mjs, with this test's wave key as w0 in ALPHA_KEYS: -Dccue.alphaKey=<hex>):
 * not signed in -> 401, signed in -> 403, joined -> the key, which opens the file.
 */
public class AlphaContentTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    String kHex = System.getProperty("ccue.alphaKey", AlphaContent.hex(rnd(32)));
    byte[] key = AlphaContent.unhex(kHex), other = rnd(32);
    byte[] plain = "code: B003\nname: Vimeiro\n".getBytes(StandardCharsets.UTF_8);
    String name = "ccnue/scenarios/B003.txt";
    byte[] enc = AlphaContent.encrypt(key, "w0", name, plain);
    check("w0".equals(AlphaContent.wave(enc)), "a locked file says its wave");
    check(!new String(enc, StandardCharsets.ISO_8859_1).contains("Vimeiro"), "and its text is not readable");
    check(java.util.Arrays.equals(plain, AlphaContent.decrypt(name, enc, w -> w.equals("w0") ? key : null)), "the wave's key opens it");
    check(AlphaContent.decrypt(name, enc, w -> null) == null, "no key: nothing");
    check(AlphaContent.decrypt(name, enc, w -> other) == null, "another key: nothing");
    check(AlphaContent.decrypt("ccnue/scenarios/B004.txt", enc, w -> key) == null, "under another name: nothing (one file can't pass as another)");
    byte[] bad = enc.clone(); bad[bad.length - 3] ^= 1;
    check(AlphaContent.decrypt(name, bad, w -> key) == null, "altered: nothing");
    check(AlphaContent.wave("code: B001".getBytes(StandardCharsets.UTF_8)) == null, "a plain file is not taken for a locked one");

    Map<String, String> prefs = new HashMap<>();
    AlphaContent ac = new AlphaContent(prefs::get, prefs::put);
    Map<String, byte[]> files = new HashMap<>(); files.put(name + ".enc", enc); files.put("ccnue/scenarios/index.txt", "B003\n".getBytes(StandardCharsets.UTF_8));
    Function<String, InputStream> base = n -> files.containsKey(n) ? new ByteArrayInputStream(files.get(n)) : null;
    Function<String, InputStream> load = ac.wrap(base);
    check(load.apply(name) == null, "the loader without the key: the scenario is missing");
    check(load.apply("ccnue/scenarios/index.txt") != null, "plain files load as before");
    int[] told = { 0 }; ac.onChange.add(() -> told[0]++);
    Map<String, String> k = new HashMap<>(); k.put("w0", kHex); k.put("bad wave!", kHex); k.put("w9", "zz");
    check(ac.replace(k) && told[0] == 1, "taking keys is told once");
    check(ac.waves().equals(java.util.Collections.singletonList("w0")), "only well-formed keys are kept");
    check(new String(load.apply(name).readAllBytes(), StandardCharsets.UTF_8).contains("Vimeiro"), "with the key the loader opens the scenario");
    AlphaContent again = new AlphaContent(prefs::get, prefs::put);
    check(again.key("w0") != null && java.util.Arrays.equals(again.key("w0"), key), "the key survives in the preference (offline play)");
    check(!ac.replace(k) && told[0] == 1, "the same keys again: no change told");
    ac.replace(new HashMap<>());
    check(ac.waves().isEmpty() && load.apply(name) == null, "a wave taken back is gone");

    String url = System.getProperty("ccue.diceUrl");
    if (url != null) {
      String s = AlphaContent.hex(rnd(48));
      try { AlphaContent.fetch(url, "CCNue", s); check(false, "not signed in is refused"); }
      catch (DiceService.Refused r) { check(r.status == 401, "not signed in: 401"); }
      // sign in through the stand-in Discord (user d)
      String link = post(url + "/players/link", "{\"secret\":\"" + s + "\"}");
      String state = link.replaceAll("(?s).*state=([0-9a-f]+).*", "$1");
      HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url + "/discord/callback?code=d&state=" + state)).build(), HttpResponse.BodyHandlers.ofString());
      try { AlphaContent.fetch(url, "CCNue", s); check(false, "not released is refused"); }
      catch (DiceService.Refused r) { check(r.status == 403 && !r.banned(), "signed in, not released: 403, not a ban"); }
      try { AlphaContent.join(url, "CCNue", s, "nope-nope"); check(false, "wrong code refused"); }
      catch (DiceService.Refused r) { check(r.status == 404, "a wrong code: 404"); }
      AlphaContent.Answer ans = AlphaContent.join(url, "CCNue", s, System.getProperty("ccue.alphaCode", ""));
      check(kHex.equals(ans.keys.get("w0")), "the invite code gives w0's key");
      ac.replace(ans.keys);
      check(new String(load.apply(name).readAllBytes(), StandardCharsets.UTF_8).contains("Vimeiro"), "which opens the locked scenario");
      check(ac.refresh(url, "CCNue", s).keys.containsKey("w0"), "and refresh keeps it");
    } else System.out.println("(no -Dccue.diceUrl: the service part skipped)");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
  static byte[] rnd(int n) { byte[] b = new byte[n]; new SecureRandom().nextBytes(b); return b; }
  static String post(String u, String body) throws Exception {
    return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(u)).header("content-type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString()).body();
  }
}
