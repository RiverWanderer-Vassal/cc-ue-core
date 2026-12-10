package ccue.vassal;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.security.MessageDigest;

/** ModuleUpdate: reading versions.json, comparing versions, downloading, checking and swapping the module file. Prints ALL OK. */
public class ModuleUpdateTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    byte[] vmod = new byte[300_000]; new java.util.Random(3).nextBytes(vmod);
    String sha = ModuleUpdate.hex(MessageDigest.getInstance("SHA-256").digest(vmod));
    com.sun.net.httpserver.HttpServer srv = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    int port = srv.getAddress().getPort();
    String json = "{ \"ccn\": { \"full\": { \"version\": \"0.1.258\", \"date\": \"2026-11-26\", \"url\": \"http://127.0.0.1:" + port + "/m.vmod\","
        + " \"size\": " + vmod.length + ", \"sha256\": \"" + sha + "\", \"news\": \"Report a game\\nStart Screen \\u2013 new\" },"
        + " \"guest\": { \"version\": \"0.1.257\", \"url\": \"http://127.0.0.1:" + port + "/bad.vmod\", \"size\": 5, \"sha256\": \"00\" } }, \"cca\": {} }";
    srv.createContext("/versions.json", x -> { byte[] b = json.getBytes("UTF-8"); x.sendResponseHeaders(200, b.length); x.getResponseBody().write(b); x.close(); });
    srv.createContext("/m.vmod", x -> { x.sendResponseHeaders(200, vmod.length); x.getResponseBody().write(vmod); x.close(); });
    srv.createContext("/bad.vmod", x -> { x.sendResponseHeaders(200, 5); x.getResponseBody().write(new byte[5]); x.close(); });
    srv.start();
    try {
      ModuleUpdate.versionsUrl = "http://127.0.0.1:" + port + "/versions.json";
      ModuleUpdate.Release r = ModuleUpdate.latest("ccn", "full");
      check(r != null && r.version.equals("0.1.258") && r.size == vmod.length, "read the full build: " + r);
      check(r.news.equals("Report a game\nStart Screen – new"), "news unescaped");
      check(ModuleUpdate.latest("cca", "full") == null, "no release for cca");
      check(ModuleUpdate.newer(r, "0.1.256") && !ModuleUpdate.newer(r, "0.1.258") && !ModuleUpdate.newer(r, "0.1.1000"), "newer");

      Path dir = Files.createTempDirectory("upd"), cur = dir.resolve("CCNapoleonicsUltimate.vmod");
      Files.write(cur, "old".getBytes());
      int[] last = { -1 };
      ModuleUpdate.Installed in = ModuleUpdate.install(r, cur, "0.1.256", pc -> last[0] = pc);
      check(in.outcome == ModuleUpdate.Outcome.REPLACED && in.path.equals(cur), "replaced in place");
      check(java.util.Arrays.equals(Files.readAllBytes(cur), vmod), "new module in place");
      check(new String(Files.readAllBytes(dir.resolve("Previous/CCNapoleonicsUltimate v0.1.256.vmod"))).equals("old"), "old kept in Previous");
      check(last[0] == 100, "progress to 100");

      ModuleUpdate.Release g = ModuleUpdate.latest("ccn", "guest");
      Path gcur = dir.resolve("Guest.vmod"); Files.write(gcur, "g".getBytes());
      boolean damaged = false;
      try { ModuleUpdate.install(g, gcur, "0.1.250", null); } catch (ModuleUpdate.Damaged e) { damaged = true; }
      check(damaged, "a download not matching its SHA-256 is refused");
      check(new String(Files.readAllBytes(gcur)).equals("g") && !Files.exists(dir.resolve("Guest v0.1.257.vmod.part")), "nothing changed after a bad download");
    } finally { srv.stop(0); }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
