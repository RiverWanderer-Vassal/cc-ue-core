package ccue.vassal;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.io.InputStream;

/**
 * AlphaDays (the 12 days of Christmas alpha). Offline: the service's answer read, the calendar kept on disk, the cached
 * files opened. With -Dccue.diceUrl=http://127.0.0.1:8787 -Dccue.alphaKeyD1=<d1's key> against the service's dev server
 * (fairplay-service scripts/alpha-days-smoke.mjs, header: test calendar, ALPHA_NOW 26 Dec, the stand-in Discord, and
 * alpha/CCNue/B001.txt.enc in R2 made with d1's key by `AlphaContent encrypt`): a new tester holds the tutorial step,
 * lessons open Day 1, its file downloads into the cache and opens.
 */
public final class AlphaDaysTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    String json = "{\"name\":\"Mark\",\"today\":2,\"steps\":[{\"id\":\"s0\",\"opens\":\"2026-12-24\",\"open\":true,\"done\":true,\"lessons\":[\"module-01\"],"
      + "\"scenarios\":[],\"played\":[],\"need\":1,\"have\":1,\"kind\":\"lessons\"},{\"id\":\"d1\",\"opens\":\"2026-12-25\",\"open\":true,\"done\":false,"
      + "\"lessons\":[],\"scenarios\":[\"B001\"],\"played\":[],\"need\":1,\"have\":0,\"kind\":\"games\"},{\"id\":\"d2\",\"opens\":\"2026-12-26\",\"open\":false,"
      + "\"done\":false,\"lessons\":[],\"scenarios\":[\"B003\",\"B004\"],\"played\":[],\"need\":1,\"have\":0,\"kind\":\"games\"}],"
      + "\"keys\":{\"s0\":\"" + "ab".repeat(32) + "\",\"d1\":\"" + "cd".repeat(32) + "\",\"bad\":\"xyz\"}}";
    AlphaDays.Status st = new AlphaDays.Status(json);
    check("Mark".equals(st.name) && st.today == 2 && st.steps.size() == 3, "the answer read: name, today, three steps");
    check(st.steps.get(1).open && !st.steps.get(1).done && st.steps.get(1).scenarios.contains("B001"), "Day 1 open, not done, with its scenario");
    check(st.next() == st.steps.get(2) && st.current() == st.steps.get(1), "next to open: Day 2; to finish now: Day 1");
    check(st.open(0) && st.open(1) && !st.open(2) && !st.open(3) && !st.open(-1), "open(day): Christmas Eve and Day 1 may start, Day 2 not yet");
    // the early code ended (23 Dec, 18:00 to 22:00 UK): nothing open yet, Christmas Eve and Day 1 already done: wait for Day 2
    AlphaDays.Status sd = new AlphaDays.Status(json.replace("\"open\":true", "\"open\":false").replace("\"done\":false,\"lessons\":[],\"scenarios\":[\"B001\"]", "\"done\":true,\"lessons\":[],\"scenarios\":[\"B001\"]"));
    check(sd.current() == null && sd.steps.get(0).done && sd.steps.get(1).done && sd.next() == sd.steps.get(2), "days done before they open: the next day not done is the one to wait for (Day 2)");
    check(st.keys.size() == 2 && !st.keys.containsKey("bad"), "only well-formed keys kept");
    check(st.earlyUpTo == 0 && st.earlyUntil == null && !st.early(1), "no early access unless the server says so");
    AlphaDays.Status se = new AlphaDays.Status(json.substring(0, json.length() - 1) + ",\"early\":{\"upTo\":1,\"until\":\"2026-12-23T18:00:00Z\"}}");
    check(se.earlyUpTo == 1 && "2026-12-23T18:00:00Z".equals(se.earlyUntil) && se.early(1) && !se.early(0) && !se.early(2), "early access by a code: up to Day 1, until 18:00 on 23 Dec");
    AlphaDaysWindow w = new AlphaDaysWindow("CCNue", null, null, null, null, null);
    String ok = w.codeOk(se), ok0 = w.codeOk(st);
    check(ok.startsWith("✓ Code accepted.") && ok.contains("Day 1 · ") && ok.contains("23 Dec") && ok0.startsWith("✓ Code accepted.") && !ok0.contains("early"), "a code accepted: what it opens early and until when (Marc, 22 Dec 2026) — " + ok);
    check(AlphaDays.Json.parse("{\"a\":[1,2.5,\"x\\u00e7\\\"\"],\"b\":null,\"c\":false}").toString().equals("{a=[1.0, 2.5, xç\"], b=null, c=false}"), "the small JSON reader");

    Map<String, String> prefs = new HashMap<>();
    AlphaContent ac = new AlphaContent(prefs::get, prefs::put);
    File dir = Files.createTempDirectory("alphadays").toFile();
    byte[] key = rnd(32);
    Files.write(new File(dir, "B001.txt.enc").toPath(), AlphaContent.encrypt(key, "d1", "ccnue/scenarios/B001.txt", "code: B001\nname: Rolica\n".getBytes(StandardCharsets.UTF_8)));
    AlphaDays days = new AlphaDays("CCNue", dir, ac);
    Function<String, InputStream> load = days.wrap(n -> null);
    check(load.apply("ccnue/scenarios/B001.txt") == null, "a cached file without its key stays shut");
    Map<String, String> k = new HashMap<>(); k.put("d1", AlphaContent.hex(key)); ac.replace(k);
    InputStream in = load.apply("ccnue/scenarios/B001.txt");
    check(in != null && new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("Rolica"), "with its key the cached file opens (by its name in the module)");
    check(days.last() == null, "no calendar heard yet");

    String url = System.getProperty("ccue.diceUrl");
    if (url != null) {
      File d2 = Files.createTempDirectory("alphadays2").toFile();
      Map<String, String> p2 = new HashMap<>();
      AlphaContent ac2 = new AlphaContent(p2::get, p2::put);
      AlphaDays ad = new AlphaDays("CCNue", d2, ac2);
      String s = AlphaContent.hex(rnd(48));
      try { ad.sync(url, s); check(false, "not signed in is refused"); }
      catch (DiceService.Refused r) { check(r.status == 401, "not signed in: 401"); }
      String link = post(url + "/players/link", "{\"secret\":\"" + s + "\"}");
      String state = link.replaceAll("(?s).*state=([0-9a-f]+).*", "$1");
      HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url + "/discord/callback?code=b&state=" + state)).build(), HttpResponse.BodyHandlers.ofString());
      AlphaDays.Status s1 = ad.sync(url, s);
      check(s1.steps.get(0).open && !s1.steps.get(1).open && ac2.waves().contains("s0") && !ac2.waves().contains("d1"), "a new tester: the tutorial step and its key only");
      ad.lessonDone(url, s, "module-01");
      AlphaDays.Status s2 = ad.lessonDone(url, s, "module-02");
      check(s2.steps.get(1).open && ac2.waves().contains("d1"), "the lessons done: Day 1 opens, with its key");
      check(new File(d2, "B001.txt.enc").isFile(), "Day 1's file downloaded into the cache");
      InputStream got = ad.wrap(n -> null).apply("ccnue/scenarios/B001.txt");
      String want = System.getProperty("ccue.alphaKeyD1");
      if (want != null) check(got != null && new String(got.readAllBytes(), StandardCharsets.UTF_8).contains("B001"), "and opens with the key the service gave");
      AlphaDays again = new AlphaDays("CCNue", d2, ac2);
      check(again.last() != null && again.last().steps.get(1).open, "the calendar is kept for offline play");
      try { ad.gameDone(url, s, "B001", "nosuch", "x"); check(false, "an unknown game is refused"); }
      catch (DiceService.Refused r) { check(r.status == 400, "a game the service never saw: 400"); }
    } else System.out.println("(no -Dccue.diceUrl: the service part skipped)");
    // Help › Privacy gains the alpha's section (before "Your data") once a days alpha runs (v0.106.0)
    { String h = ccue.ui.PrivacyNotice.html(q -> q.equals("ui.privacy.rightsHead") ? "Your data" : q);
      int i = h.indexOf("The 12 days alpha"), j = h.indexOf("Your data");
      check(i > 0 && j > i && h.contains("after a year in which you have not used it"), "privacy notice has the alpha section, with its deletion rule (a year after last use; Mark, 24 Dec 2026)"); }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
  static byte[] rnd(int n) { byte[] b = new byte[n]; new SecureRandom().nextBytes(b); return b; }
  static String post(String u, String body) throws Exception {
    return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(u)).header("content-type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString()).body();
  }
}
