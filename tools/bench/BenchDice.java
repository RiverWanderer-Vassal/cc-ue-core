import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.regex.*;

/**
 * Stand-in for the UE dice service in the responsiveness benchmark: answers POST /games and POST /games/{id}/rolls as
 * the real service does, but each roll number n gets the seed the played game recorded for that number (read from the
 * plan), signed with a key made for this run, so the benchmark game comes out exactly as the real one did. -Dlatency
 * (ms, default 150) is added to every answer, as the round trip to the real service.
 *   java -cp <core classes> BenchDice <plan.tsv> <port> <key out file>
 */
public class BenchDice {
  public static void main(String[] a) throws Exception {
    ccue.engine.Fair.SERVICE_MODULE = System.getProperty("module", "CCAue");   // the label the module signs under (Game sets it in the module)
    Map<Integer, String> seeds = new HashMap<>();
    Pattern p = Pattern.compile("~SS:([0-9a-f]{64}):(\\d+):");
    // the recorded rolls by the action they belong to (its hash), in the game's order: an undone action used up a number
    // in the played game, so numbers alone would give a later action the wrong roll
    Map<String, ArrayDeque<String[]>> byHash = new HashMap<>();
    for (String l : Files.readAllLines(Paths.get(a[0]))) {
      Matcher m = p.matcher(l); if (!m.find()) continue;
      seeds.put(Integer.parseInt(m.group(2)), m.group(1));
      String enc = l.split("\t", 4)[3]; StringBuilder core = new StringBuilder();
      for (String t : enc.split("\\|")) if (!t.startsWith("~")) { if (core.length() > 0) core.append('|'); core.append(t); }
      byHash.computeIfAbsent(ccue.engine.Fair.actionHash(core.toString()), k -> new ArrayDeque<>()).add(new String[] { m.group(2), m.group(1) });
    }
    KeyPair kp = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    byte[] enc = kp.getPublic().getEncoded(); byte[] raw = Arrays.copyOfRange(enc, enc.length - 32, enc.length);
    StringBuilder hex = new StringBuilder(); for (byte b : raw) hex.append(String.format("%02x", b));
    Files.write(Paths.get(a[2]), hex.toString().getBytes(StandardCharsets.UTF_8));
    int latency = Integer.getInteger("latency", 150);
    HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", Integer.parseInt(a[1])), 64);
    s.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(8));
    Random fresh = new Random(1);
    s.createContext("/", x -> {
      try {
        Thread.sleep(latency);
        String body = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), path = x.getRequestURI().getPath(), out; int code = 200;
        if (path.equals("/games")) out = "{\"gameId\":\"bench\"}";
        else if (path.matches("/games/[^/]+/rolls")) {
          String gid = path.split("/")[2];
          int n = Integer.parseInt(field(body, "n")); String hash = field(body, "actionHash");
          String seed = null;
          synchronized (byHash) {
            ArrayDeque<String[]> q = byHash.get(hash.toLowerCase());
            while (q != null && !q.isEmpty() && Integer.parseInt(q.peek()[0]) < n) q.poll();   // passed already
            if (q != null && !q.isEmpty()) { String[] r = q.poll(); n = Integer.parseInt(r[0]); seed = r[1]; }
          }
          if (seed == null) { synchronized (fresh) { seed = String.format("%016x%016x%016x%016x", fresh.nextLong(), fresh.nextLong(), fresh.nextLong(), fresh.nextLong()); } }
          Signature sg = Signature.getInstance("Ed25519"); sg.initSign(kp.getPrivate());
          sg.update(ccue.engine.Fair.serviceMessage(gid, n, hash, seed).getBytes(StandardCharsets.UTF_8));
          String sig = Base64.getEncoder().encodeToString(sg.sign());
          out = "{\"n\":" + n + ",\"seed\":\"" + seed + "\",\"sig\":\"" + sig + "\"}";
          System.out.println("roll " + n + (seed != null && seeds.containsValue(seed) ? " recorded" : " NEW") + " " + System.currentTimeMillis());
        } else { code = 404; out = "{\"error\":\"not here\"}"; }
        byte[] b = out.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("content-type", "application/json"); x.sendResponseHeaders(code, b.length); x.getResponseBody().write(b);
      } catch (Exception e) { e.printStackTrace(); x.sendResponseHeaders(500, -1); }
      x.close();
    });
    s.start();
    System.out.println("dice stand-in on " + a[1] + ", " + seeds.size() + " recorded seeds, latency " + latency + " ms");
  }
  static String field(String json, String name) {
    Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*(\"([^\"]*)\"|(-?\\d+))").matcher(json);
    if (!m.find()) throw new IllegalStateException("no " + name); return m.group(2) != null ? m.group(2) : m.group(3);
  }
}
