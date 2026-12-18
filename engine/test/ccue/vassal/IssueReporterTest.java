package ccue.vassal;

import com.sun.net.httpserver.HttpServer;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Reports go only through the relay, with only the module's own files (Mark, 13 Dec 2026). Prints ALL OK. */
public class IssueReporterTest {
  static int fails = 0;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    // no GitHub form left: no method builds a form address or opens the browser's form
    for (java.lang.reflect.Method m : IssueReporter.class.getDeclaredMethods())
      check(!m.getName().matches("prepare|problemUrl|requestUrl|debugField"), "no GitHub-form method: " + m.getName());
    check(Feedback.EN.get("ui.feedback.github") == null && Feedback.EN.get("ui.feedback.retry") != null, "Feedback offers Try again, not GitHub");

    File dir = Files.createTempDirectory("ir").toFile();
    File log = new File(dir, "G1.vlog"); Files.write(log.toPath(), new byte[] { 'P', 'K', 3, 4 });
    // the log's companions (Mark, 18 Dec 2026: the computer's reasons go with a report); not another game's, the v4 copy or a film
    Files.write(new File(dir, "G1.why").toPath(), "3\tFRENCH\tMOVE\tadvance on the objective\n".getBytes(StandardCharsets.UTF_8));
    Files.write(new File(dir, "G1 chat.txt").toPath(), ("Log: " + System.getProperty("user.home") + "/G1.vlog\n").getBytes(StandardCharsets.UTF_8));
    for (String other : new String[] { "G10.vlog", "G10.why", "G1_v4.vlog", "G1.mp4", "G1 test report.zip" }) Files.write(new File(dir, other).toPath(), new byte[] { 1 });
    List<String> comp = new ArrayList<>(); for (File f : IssueReporter.companions(log)) comp.add(f.getName());
    check(comp.equals(java.util.Arrays.asList("G1 chat.txt", "G1.why")), "the log's companions: its .why and chat, nothing else: " + comp);
    // a game opened again to play on: its second session's log in the game's own folder; the first session (where the computer
    // played and gave its reasons) goes too, after this session's files; not another game's folder
    File gd = new File(dir, "CCNGB1-EmilVsBernaBot-a1b2c3"); gd.mkdirs();
    for (String n : new String[] { "CCNGB1-EmilVsBernaBot-a1b2c3.vlog", "CCNGB1-EmilVsBernaBot-a1b2c3.why", "CCNGB1-EmilVsBernaBot-a1b2c3_v4.vlog",
                                   "CCNGB1-EmilVsBernaBot-a1b2c3-2.vlog", "CCNGB1-EmilVsBernaBot-a1b2c3-2.times", "CCNGB1-EmilVsBernaBot-a1b2c3 end.jpg" })
      Files.write(new File(gd, n).toPath(), new byte[] { 2 });
    List<String> c2 = new ArrayList<>(); for (File f : IssueReporter.companions(new File(gd, "CCNGB1-EmilVsBernaBot-a1b2c3-2.vlog"))) c2.add(f.getName());
    check(c2.equals(java.util.Arrays.asList("CCNGB1-EmilVsBernaBot-a1b2c3-2.times", "CCNGB1-EmilVsBernaBot-a1b2c3.vlog", "CCNGB1-EmilVsBernaBot-a1b2c3.why")), "a later session: its own files, then the first session's log and reasons: " + c2);
    check(IssueReporter.named("G1-2.vlog", "G1") && !IssueReporter.named("G10.vlog", "G1") && !IssueReporter.named("G1-x.vlog", "G1"), "names of a game's files");
    IssueReporter.Host host = new IssueReporter.Host() {
      public String shortName() { return "CCN UE"; }
      public String fullName() { return "Commands & Colors: Napoleonics UE"; }
      public String version() { return "0.1.999"; }
      public String environment() { return "env"; }
      public String scenario() { return "Ligny (101)"; }
      public String gameState(String c) { return "state"; }
      public File gameLog() { return log; }
      public File reportsFolder() { return new File(dir, "Reports"); }
      public boolean gameOpen() { return false; }
      public String text(String key, Object... args) { return key; }   // a module with no words: English from EN
      public java.awt.Window window() { return null; }
      public String debugDetails() { return "action 1"; }
      public String relayModule() { return "CCNue"; }
    };
    check(IssueReporter.t(host, "ui.report.send").equals("Send report") && IssueReporter.t(host, "ui.report.retry").equals("Try again"), "English words when the module has none");
    check(IssueReporter.t(host, "ui.report.sendKept", "x", "/f").contains("/f") && !IssueReporter.t(host, "ui.report.sendKept", "x", "/f").contains("GitHub"), "a failed send names the folder, not GitHub");

    // through a stand-in relay: the zip holds the log and the debug details; a picture of the window
    List<String> names = new ArrayList<>(); Map<String, byte[]> files = new TreeMap<>();
    HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    s.createContext("/", ex -> {
      byte[] b; try (InputStream in = ex.getRequestBody()) { b = in.readAllBytes(); }
      String path = ex.getRequestURI().getPath(), reply; int port = ex.getLocalAddress().getPort();
      if (path.equals("/reports")) {
        String body = new String(b, StandardCharsets.UTF_8);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"name\":\"([^\"]+)\"").matcher(body);
        StringBuilder up = new StringBuilder();
        while (m.find()) { names.add(m.group(1)); up.append(up.length() == 0 ? "" : ",").append("{\"name\":\"").append(m.group(1)).append("\",\"url\":\"http://127.0.0.1:").append(port).append("/reports/r1/files/").append(m.group(1).replace(" ", "%20")).append("\"}"); }
        reply = "{\"reportId\":\"r1\",\"uploadToken\":\"t\",\"uploads\":[" + up + "]}";
      } else if (path.contains("/files/")) { files.put(path.substring(path.lastIndexOf('/') + 1), b); reply = "{}"; }
      else if (path.endsWith("/submit")) reply = "{\"issue\":5,\"url\":\"https://github.com/x/issues/5\"}";
      else reply = "{}";
      byte[] o = reply.getBytes(StandardCharsets.UTF_8);
      ex.sendResponseHeaders(path.equals("/reports") ? 201 : 200, o.length); try (OutputStream os = ex.getResponseBody()) { os.write(o); }
    });
    s.start();
    System.setProperty("ccue.reportRelay", "http://127.0.0.1:" + s.getAddress().getPort());
    CountDownLatch done = new CountDownLatch(1);
    try {
      // an error's own report (no dialogs): it goes, and the fallback (the error dialog) does not run
      boolean[] fell = { false };
      IssueReporter.send(host, false, new IllegalStateException("boom"), "ctx", "", "what", "", log, false, new BufferedImage(40, 30, BufferedImage.TYPE_INT_RGB), () -> fell[0] = true);
      for (int i = 0; i < 100 && files.size() < 2; i++) Thread.sleep(50);
      javax.swing.SwingUtilities.invokeAndWait(done::countDown);
      done.await(2, TimeUnit.SECONDS);
      check(names.contains("CCN-UE game files.zip") && names.stream().anyMatch(n -> n.startsWith("Screenshot.")) && names.size() == 2, "sends the game files zip and the window's picture only: " + names);
      byte[] zip = files.get("CCN-UE%20game%20files.zip"); if (zip == null) zip = files.get("CCN-UE game files.zip");
      List<String> in = new ArrayList<>();
      if (zip != null) try (ZipInputStream z = new ZipInputStream(new java.io.ByteArrayInputStream(zip))) { ZipEntry e; while ((e = z.getNextEntry()) != null) in.add(e.getName()); }
      check(in.size() == 4 && in.contains("G1.vlog") && in.contains("G1.why") && in.contains("G1 chat.txt") && in.contains("Debug details.txt") && in.stream().allMatch(TestReport::zipType), "zip holds the log, its .why and chat, and the debug details, only module files: " + in);
      if (zip != null) try (ZipInputStream z = new ZipInputStream(new java.io.ByteArrayInputStream(zip))) {
        ZipEntry e; while ((e = z.getNextEntry()) != null) if (e.getName().equals("G1 chat.txt")) { String c = new String(z.readAllBytes(), StandardCharsets.UTF_8); check(c.contains("~/G1.vlog") && !c.contains(System.getProperty("user.home")), "home folder out of the chat copy: " + c); }
      }
      check(!fell[0], "sent, so no error dialog");
    } finally { s.stop(0); }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
