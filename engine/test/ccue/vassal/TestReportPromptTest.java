package ccue.vassal;

import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * The test-report prompt (core). java -cp <out> ccue.vassal.TestReportPromptTest  (prints ALL OK). The logic needs no
 * display; with a display (xvfb-run) it also builds the prompt for each reason, and -Dshots=<dir> saves a picture of each.
 */
public final class TestReportPromptTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } else System.out.println("ok   " + what); }

  static File logs;
  static boolean wanted = true;
  static List<String> chat = new ArrayList<>();
  static TestReportPrompt.Host host(Map<String, String> words) {
    return new TestReportPrompt.Host() {
      @Override public String relayModule() { return "CCNue"; }
      @Override public boolean wanted() { return wanted; }
      @Override public TestReportPrompt.Draft draft(TestReportPrompt.Reason why) { return TestReportPromptTest.draft("a1b2c3"); }
      @Override public File logsFolder() { return logs; }
      @Override public java.awt.Window window() { return null; }
      @Override public void chat(String line) { chat.add(line); }
      @Override public String text(String key, Object... args) { return words.get(key); }
      @Override public String environment() { return "CCN UE 0.1.327, Vassal 3.8.1\nC:\\\\Users\\\\x\\\\n"; }
    };
  }
  static TestReportPrompt.Draft draft(String key) {
    TestReportPrompt.Draft d = new TestReportPrompt.Draft();
    d.key = key; d.title = "[CCN UE 0.1.327] Test report: Bailén (S101) #" + key; d.scenario = "Bailén (S101)";
    d.fields.put("what-happened", "Spanish won 6-3.");
    d.fields.put("comments", "_None._");
    d.fields.put("debug", "actions...");
    d.files.put("CCNS101-x-" + key + ".vlog", "log".getBytes(StandardCharsets.UTF_8));
    d.files.put("CCNS101-x-" + key + " chat.txt", ("Logging to " + System.getProperty("user.home") + "/Documents/x").getBytes(StandardCharsets.UTF_8));
    d.keepAt = new File(logs, "CCNS101-x-" + key + " test report.zip");
    return d;
  }

  public static void main(String[] a) throws Exception {
    logs = Files.createTempDirectory("trp").toFile();
    TestReportPrompt.Host h = host(Map.of("ui.testPrompt.send", "Senden"));
    TestReportPrompt.host = h;

    // words: the game's, else English; the email's from Feedback
    check(TestReportPrompt.t("ui.testPrompt.send").equals("Senden"), "game's word used");
    check(TestReportPrompt.t("ui.testPrompt.notNow").equals("Not now"), "English fallback");
    check(TestReportPrompt.t("ui.feedback.email").equals("Your email (optional):"), "the email's words are Feedback's");
    check(TestReportPrompt.t("ui.testPrompt.ask", "").contains("Players' names are left out"), "apostrophes unescaped");
    for (String k : TestReportPrompt.EN.keySet()) check(!TestReportPrompt.t(k, "x", "y", "z").contains("{"), "no stray placeholder in " + k);

    // the report as it goes: the player's summary above the module's, why offered, the error's trace
    TestReportPrompt.Draft d = draft("a1b2c3");
    Map<String, String> f = TestReportPrompt.fields(TestReportPrompt.Reason.CLOSED, d, "The retreat went the wrong way.");
    check(f.get("what-happened").startsWith("**The player's summary:**\n\nThe retreat went the wrong way.\n\n**From the module:**\n\nSpanish won 6-3."), "summary first: " + f.get("what-happened"));
    check(f.get("what-happened").endsWith("Offered: when the game was closed before its end"), "why offered");
    check(!f.containsKey("error"), "no error field without an error");
    f = TestReportPrompt.fields(TestReportPrompt.Reason.OVER, d, "");
    check(f.get("what-happened").startsWith("Spanish won") && f.get("what-happened").endsWith("when the finished game was closed"), "no summary: the module's alone");
    TestReportPrompt.ERRORS.put("a1b2c3", IssueReporter.trace(new IllegalStateException("boom"), 11000));
    f = TestReportPrompt.fields(TestReportPrompt.Reason.CRASH, d, "");
    check(f.get("error") != null && f.get("error").contains("IllegalStateException: boom"), "the crash's trace in error");
    Map<String, byte[]> x = TestReportPrompt.extras(d, f);
    check(x.containsKey("debug details.txt") && x.containsKey("error details.txt") && x.size() == 4, "zip: game files, debug and error details " + x.keySet());

    // the marker: written at the first action (only when reports are wanted), read back, gone when settled
    wanted = false;
    TestReportPrompt.acted(h, "dddddd", "t", "s", null);
    Thread.sleep(300);
    check(!TestReportPrompt.marker(h).exists() && !TestReportPrompt.ACTED.contains("dddddd"), "no marker when reports are off");
    wanted = true;
    File log = new File(logs, "CCNS101-x-a1b2c3.vlog");
    Files.write(log.toPath(), "the log".getBytes(StandardCharsets.UTF_8));
    Files.write(new File(logs, "CCNS101-x-a1b2c3 battle.txt").toPath(), "battle".getBytes(StandardCharsets.UTF_8));
    Files.write(new File(logs, "CCNS101-other.vlog").toPath(), "not this game".getBytes(StandardCharsets.UTF_8));
    TestReportPrompt.acted(h, "a1b2c3", d.title, "Bailén (S101)\nline two", log);
    for (int i = 0; i < 50 && !TestReportPrompt.marker(h).exists(); i++) Thread.sleep(50);
    Map<String, String> m = TestReportPrompt.readMarker(h);
    check(m != null && "a1b2c3".equals(m.get("key")) && m.get("base").equals("CCNS101-x-a1b2c3"), "marker written: " + m);
    TestReportPrompt.Draft found = TestReportPrompt.fromMarker(m);
    check(found.title.equals(d.title) && found.scenario.equals("Bailén (S101)\nline two") && found.fields.get("environment").equals(h.environment()), "marker read back: " + found.title + " / " + found.fields);
    check(found.files.keySet().equals(new HashSet<>(Arrays.asList("CCNS101-x-a1b2c3.vlog", "CCNS101-x-a1b2c3 battle.txt"))), "the game's files found by its log's name " + found.files.keySet());
    check(found.keepAt.getName().equals("CCNS101-x-a1b2c3 test report.zip"), "kept beside its log");
    TestReportPrompt.acted(h, "a1b2c3", d.title, "changed", log);
    Thread.sleep(200);
    check(TestReportPrompt.unone(TestReportPrompt.readMarker(h).get("scenario")).equals("Bailén (S101)\nline two"), "written once a game, not each action");

    // the relay: reported? by the game's key; a 404 (old relay) or no answer means "offer it"
    Set<String> reported = new HashSet<>();
    List<String> bodies = new ArrayList<>();
    HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    int[] port = { 0 };
    s.createContext("/", ex -> {
      String b; try (InputStream in = ex.getRequestBody()) { b = new String(in.readAllBytes(), StandardCharsets.UTF_8); }
      String path = ex.getRequestURI().getPath(), reply; int st = 200;
      if (path.startsWith("/reports/test-games/")) {
        String k = path.substring(path.lastIndexOf('/') + 1);
        if (k.equals("eeeeee")) { st = 404; reply = "{\"error\":\"not found\"}"; }
        else reply = reported.contains(k) ? "{\"reported\":true,\"issue\":41,\"url\":\"u\"}" : "{\"reported\":false}";
      } else if (path.equals("/reports")) { bodies.add(b); reply = "{\"reportId\":\"r1\",\"uploadToken\":\"t\",\"uploads\":[{\"name\":\"game files.zip\",\"url\":\"http://127.0.0.1:" + port[0] + "/reports/r1/files/game%20files.zip\"}]}"; }
      else if (path.endsWith("/submit")) reply = "{\"issue\":42,\"url\":\"https://github.com/x/issues/42\"}";
      else { if (path.contains("/files/")) bodies.add("FILE " + b.length()); reply = "{}"; }
      byte[] o = reply.getBytes(StandardCharsets.UTF_8);
      ex.sendResponseHeaders(st, o.length); try (OutputStream os = ex.getResponseBody()) { os.write(o); }
    });
    s.start();
    port[0] = s.getAddress().getPort();
    System.setProperty("ccue.reportRelay", "http://127.0.0.1:" + port[0]);
    check(ReportRelay.reported("CCNue", "a1b2c3") == -1, "relay: not reported");
    reported.add("bbbbbb");
    check(ReportRelay.reported("CCNue", "bbbbbb") == 41, "relay: reported, its issue");
    boolean threw = false; try { ReportRelay.reported("CCNue", "eeeeee"); } catch (ReportRelay.Failed e) { threw = e.status == 404; }
    check(threw, "relay from before the check: 404, a failure (the prompt is offered)");
    check(TestReportPrompt.alreadySent(h, "eeeeee") == -1, "can't say: offered");
    check(TestReportPrompt.alreadySent(h, "bbbbbb") == 41, "another player sent it: not offered");
    TestReport.record(TestReportPrompt.record(h), "cccccc", 9);
    check(TestReportPrompt.alreadySent(h, "cccccc") == 0, "this computer sent it: not offered");

    // not at the moment the game ends (Mark, 6 Dec 2026: "Wait for the close of the game or the module itself"): OVER is
    // offered at the close, as CLOSED, and only for a game acted in
    TestReportPrompt.ACTED.remove("a1b2c3");
    check(!TestReportPrompt.offer(h, TestReportPrompt.Reason.OVER, null), "a finished game closed with no action taken here: nothing");
    // once per game: a close with no action taken here is not offered; one another player sent is not either
    TestReportPrompt.ACTED.remove("a1b2c3");
    check(!TestReportPrompt.offer(h, TestReportPrompt.Reason.CLOSED, null), "closed with no actions taken: nothing");
    TestReportPrompt.ACTED.add("a1b2c3");
    reported.add("a1b2c3");
    check(!TestReportPrompt.offer(h, TestReportPrompt.Reason.CLOSED, null), "closed, but another player reported it: nothing");
    check(TestReportPrompt.DONE.contains("a1b2c3"), "...and never asked again this session");
    for (int i = 0; i < 40 && TestReportPrompt.marker(h).exists(); i++) Thread.sleep(50);
    check(!TestReportPrompt.marker(h).exists(), "...and its marker gone");
    wanted = false;
    TestReportPrompt.DONE.clear();
    check(!TestReportPrompt.offer(h, TestReportPrompt.Reason.OVER, null), "reports off: nothing");
    wanted = true;

    // the send: kind test, the email kept apart, the summary and error in the fields, the zip scrubbed
    Feedback.prefs().remove("email");
    ReportRelay.Result r = TestReportPrompt.send(h, TestReportPrompt.Reason.CRASH, d, "Summary here", "me@example.org");
    check(r.issue == 42, "sent: issue 42");
    String body = bodies.get(0);
    check(body.contains("\"kind\":\"test\"") && body.contains("\"email\":\"me@example.org\"") && body.contains("The player's summary") && body.contains("\"error\":\"java.lang.IllegalStateException: boom"), "relay body: test, email, summary, error");
    check(!body.contains(System.getProperty("user.home") + "/"), "no home folder in the fields");

    // kept when it can't be sent: the zip has the report's text and files
    String kept = TestReportPrompt.keep(d, TestReportPrompt.Reason.CLOSED, "said");
    check(kept != null && new File(kept).isFile(), "kept: " + kept);
    Set<String> names = new HashSet<>();
    try (ZipInputStream z = new ZipInputStream(Files.newInputStream(new File(kept).toPath()))) { for (ZipEntry e; (e = z.getNextEntry()) != null; ) names.add(e.getName()); }
    check(names.contains("game files.zip") && names.contains("report.txt"), "kept zip " + names);

    // approved while offline: kept, and sent by itself at the next connection (Mark, 6 Dec 2026: "leave it pending for
    // the next network connect, if approved")
    System.setProperty("ccue.reportRelay", "http://127.0.0.1:1");   // nothing listens: no connection
    boolean offline = false;
    try { TestReportPrompt.send(h, TestReportPrompt.Reason.CLOSED, d, "Offline summary", "me@example.org"); }
    catch (ReportRelay.Failed nf) { offline = TestReportPrompt.retryable(nf); }
    check(offline, "no connection: a failure worth trying again");
    check(!TestReportPrompt.retryable(new ReportRelay.Failed(400, "too big")) && TestReportPrompt.retryable(new ReportRelay.Failed(503, "down")) && TestReportPrompt.retryable(new ReportRelay.Failed(429, "cap")), "400 is final; 5xx and the daily cap wait");
    check(TestReportPrompt.pend(h, TestReportPrompt.Reason.CLOSED, d, "Offline summary", "me@example.org"), "kept to send later");
    File waiting = new File(TestReportPrompt.outbox(h), "a1b2c3.zip");
    check(waiting.isFile(), "waiting in the logs folder: " + waiting.getName());
    check(TestReportPrompt.sendWaiting(h) == 1 && waiting.isFile(), "still offline: it waits");
    System.setProperty("ccue.reportRelay", "http://127.0.0.1:" + port[0]);   // back online
    bodies.clear(); chat.clear();
    new File(TestReportPrompt.record(h).getPath()).delete();
    check(TestReportPrompt.sendWaiting(h) == 0 && !waiting.exists(), "online again: sent and taken out");
    String later = bodies.isEmpty() ? "" : bodies.get(0);
    check(later.contains("Offline summary") && later.contains("\"email\":\"me@example.org\"") && later.contains("#a1b2c3"), "sent as approved: summary, email, title");
    check(bodies.stream().anyMatch(bx -> bx.startsWith("FILE ")), "with its game files");
    check(TestReport.sent(TestReportPrompt.record(h), "a1b2c3"), "recorded as sent");
    for (int i = 0; i < 20 && chat.isEmpty(); i++) Thread.sleep(50);
    check(chat.size() == 1 && chat.get(0).contains("Bailén (S101)") && chat.get(0).contains("#42"), "the chat says so: " + chat);
    s.stop(0);

    // the prompt itself, for each reason (with a display)
    if (!java.awt.GraphicsEnvironment.isHeadless()) {
      String shots = System.getProperty("shots");
      for (TestReportPrompt.Reason why : TestReportPrompt.Reason.values()) {
        javax.swing.JDialog[] dl = { null };
        javax.swing.SwingUtilities.invokeAndWait(() -> dl[0] = TestReportPrompt.dialog(h, why, d));
        check(dl[0] != null && dl[0].isModal(), why + ": modal prompt");
        List<javax.swing.JButton> bs = new ArrayList<>(); collect(dl[0].getContentPane(), bs);
        check(bs.stream().filter(b -> "Senden".equals(b.getText()) || "Not now".equals(b.getText())).allMatch(b -> b instanceof ccue.ui.ReadableButton), why + ": Send and Not now are ReadableButton");
        check(bs.stream().anyMatch(b -> "Senden".equals(b.getText())) && bs.stream().anyMatch(b -> "Not now".equals(b.getText())), why + ": Send and Not now");
        if (shots != null) {
          javax.swing.SwingUtilities.invokeAndWait(() -> {
            dl[0].setModal(false); dl[0].setVisible(true);
            java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(dl[0].getWidth(), dl[0].getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
            dl[0].paint(im.getGraphics());
            try { new File(shots).mkdirs(); javax.imageio.ImageIO.write(im, "png", new File(shots, "test-prompt-" + why.name().toLowerCase(Locale.ROOT) + ".png")); } catch (Exception e) { throw new RuntimeException(e); }
          });
        }
        javax.swing.SwingUtilities.invokeAndWait(() -> dl[0].dispose());
      }
    }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
  static void collect(java.awt.Container c, List<javax.swing.JButton> out) {
    for (java.awt.Component k : c.getComponents()) { if (k instanceof javax.swing.JButton) out.add((javax.swing.JButton) k); if (k instanceof java.awt.Container) collect((java.awt.Container) k, out); }
  }
}
