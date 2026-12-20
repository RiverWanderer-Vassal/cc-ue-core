package ccue.vassal;

import com.sun.net.httpserver.HttpServer;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Feedback and ReportRelay's email (core).  java -cp <out> ccue.vassal.FeedbackTest  (prints ALL OK; no display needed) */
public final class FeedbackTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } else System.out.println("ok   " + what); }

  public static void main(String[] a) throws Exception {
    // every category of both places has English, and so does every key the window uses
    for (String area : new String[] { Feedback.TUTORIAL, Feedback.CATALOGUE }) {
      check(Feedback.EN.containsKey("ui.feedback.area." + area), "area " + area);
      String[] k = Feedback.kinds(area);
      check("other".equals(k[k.length - 1]), area + ": 'other' last (the default)");
      for (String x : k) check(Feedback.EN.containsKey("ui.feedback.kind." + x), area + " kind " + x);
    }
    // words: the game's when it has them, else English (also when the game answers the key itself)
    Feedback.install(host(k -> k.equals("ui.feedback.send") ? "Senden" : k));
    check(Feedback.t("ui.feedback.send").equals("Senden"), "game's text used");
    check(Feedback.t("ui.feedback.cancel").equals("Cancel"), "English fallback");
    check(Feedback.t("ui.feedback.badEmail").equals("That email address doesn't look right."), "apostrophe unescaped");
    check(Feedback.t("ui.feedback.where", "Tutorial").equals("About: Tutorial"), "argument");
    // email check as the relay's
    check(Feedback.emailOk("") && Feedback.emailOk(null) && Feedback.emailOk(" a@b.co ") && !Feedback.emailOk("ab.co") && !Feedback.emailOk("a@b"), "email check");
    // the issue: English title and fields, home folder hidden
    String home = System.getProperty("user.home");
    String title = Feedback.title(Feedback.TUTORIAL, "unclear", "Step 4 says\nthe wrong hex");
    check(title.equals("[CCN UE 0.1.230] Tutorial feedback (Something is unclear): Step 4 says"), "title: " + title);
    Map<String, String> f = Feedback.fields(Feedback.CATALOGUE, "Quatre Bras (101)", "map", "Hill at E5 missing " + home + "/x");
    check(f.get("area").equals("Scenarios and maps") && f.get("category").equals("The map or terrain is wrong") && f.get("where").equals("Quatre Bras (101)"), "fields " + f);
    check(!f.get("feedback").contains(home) && f.get("feedback").contains("~/x"), "home folder hidden");
    Map<String, String> r = Feedback.asRequest(f);
    check(r.get("request").startsWith("**Scenarios and maps feedback: The map or terrain is wrong**") && r.get("request").contains("Where: Quatre Bras (101)") && r.containsKey("environment"), "as a request: " + r);

    // the relay: kind feedback with the email; a 400 on the kind falls back to request
    List<String> bodies = new ArrayList<>();
    boolean[] oldRelay = { false };
    HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    s.createContext("/", ex -> {
      String b; try (InputStream in = ex.getRequestBody()) { b = new String(in.readAllBytes(), StandardCharsets.UTF_8); }
      String path = ex.getRequestURI().getPath(), reply; int st = 200;
      if (path.equals("/reports")) {
        bodies.add(b);
        if (oldRelay[0] && b.contains("\"kind\":\"feedback\"")) { st = 400; reply = "{\"error\":\"kind must be 'problem', 'request' or 'test'\"}"; }
        else reply = "{\"reportId\":\"r1\",\"uploadToken\":\"t\",\"uploads\":[{\"name\":\"window.png\",\"url\":\"http://127.0.0.1:" + ex.getLocalAddress().getPort() + "/reports/r1/files/window.png\"}]}";
      } else if (path.endsWith("/submit")) reply = "{\"issue\":77,\"url\":\"https://github.com/x/issues/77\"}";
      else reply = "{}";
      byte[] o = reply.getBytes(StandardCharsets.UTF_8);
      ex.sendResponseHeaders(st, o.length); try (OutputStream os = ex.getResponseBody()) { os.write(o); }
    });
    s.start();
    System.setProperty("ccue.reportRelay", "http://127.0.0.1:" + s.getAddress().getPort());
    try {
      List<ReportRelay.Attachment> files = Collections.singletonList(new ReportRelay.Attachment("window.png", new byte[] { 1 }));
      ReportRelay.Result res = ReportRelay.send("CCNue", "feedback", title, f, " me@example.com ", files);
      check(res.issue == 77, "sent: issue " + res.issue);
      check(bodies.get(0).contains("\"kind\":\"feedback\"") && bodies.get(0).contains("\"email\":\"me@example.com\"") && bodies.get(0).contains("\"category\":"), "body has kind, email, category: " + bodies.get(0));
      ReportRelay.send("CCNue", "problem", "t", Collections.singletonMap("what-happened", "x"), Collections.emptyList());
      check(!bodies.get(1).contains("\"email\""), "no email key when none given");
      // an old relay: Feedback.send's fallback path, through the same calls it makes
      oldRelay[0] = true; bodies.clear();
      ReportRelay.Result r2;
      try { r2 = ReportRelay.send("CCNue", "feedback", title, f, null, files); }
      catch (ReportRelay.Failed x) {
        check(x.status == 400 && x.getMessage().contains("kind"), "old relay refuses the kind: " + x.getMessage());
        r2 = ReportRelay.send("CCNue", "request", title, Feedback.asRequest(f), null, files);
      }
      check(r2.issue == 77 && bodies.size() == 2 && bodies.get(1).contains("\"kind\":\"request\""), "falls back to a request");
    } finally { s.stop(0); }

    // the privacy notice: the new "How it is used" section shows in English until the game translates it
    String html = ccue.ui.PrivacyNotice.html(k -> k);
    check(html.contains("How it is used") && html.contains("never sold"), "privacy notice: use section falls back to English");
    check(ccue.ui.PrivacyNotice.html(k -> k.equals("ui.privacy.use") ? "Nie verkauft." : k).contains("Nie verkauft."), "privacy notice: game's text wins");

    // a wrong translation (TranslationReport): the block the tracker's check reads, and the issue title from it
    String blk = TranslationReport.block("de", "Öffne die Einstellungen", "Öffne die Einstellungen des Moduls {0}", "eine Notiz");
    check(blk.startsWith(TranslationReport.MARK) && blk.contains("**Language:** de (German)") && blk.contains("```text\nÖffne die Einstellungen\n```"), "translation block layout");
    check(blk.contains("**Note:**\n\neine Notiz"), "translation note");
    check(TranslationReport.fence("a ```` b").startsWith("`````text"), "fence longer than the words' backticks");
    check(Feedback.translationTitle(blk).equals("de: \u201cÖffne die Einstellungen\u201d"), "translation title: " + Feedback.translationTitle(blk));
    check(Feedback.title(Feedback.CATALOGUE, Feedback.TRANSLATION, blk).endsWith("(A translation is wrong): de: \u201cÖffne die Einstellungen\u201d"), "feedback title for a translation");
    for (String[] e : TranslationReport.EN) check(Feedback.EN.containsKey(e[0]) && IssueReporter.EN.containsKey(e[0]), "English for " + e[0]);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }

  static Feedback.Host host(java.util.function.Function<String, String> text) {
    return new Feedback.Host() {
      public String relayModule() { return "CCNue"; }
      public String shortName() { return "CCN UE"; }
      public String fullName() { return "Commands & Colors: Napoleonics UE"; }
      public String version() { return "0.1.230"; }
      public String environment() { return "VASSAL 3.8.1, Java 17"; }
      public String text(String key, Object... args) { return text.apply(key); }
    };
  }
}
