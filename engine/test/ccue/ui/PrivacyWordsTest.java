package ccue.ui;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.regex.*;

/** Privacy window words: core gives English where a game has none, key names never show, and core's own English and
 *  every { "key", "words" } pair core's sources carry stay free of key names and of "Secure dice" / "Fair Play" (Mark's
 *  rules on player text, 29 Dec 2026). Run from the core repo root. */
public final class PrivacyWordsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    Function<String, String> keyNames = k -> k.equals("ui.privacy.sum.sold") ? "ui.privacy.sum.dice" : k;   // a tool's slip
    String sum = PrivacyNotice.summaryHtml(keyNames);
    check(sum.contains("Online dice:") && !sum.contains("ui.privacy.sum.dice") && sum.contains("Nothing about you is ever sold"), "summary falls back to English, never a key name");
    check(!PrivacyNotice.withNew(k -> k).apply("ui.about.close").startsWith("ui."), "Close has English");
    List<String> miss = PrivacyNotice.missing(k -> k);
    check(miss.contains("ui.privacy.intro") && !miss.contains("ui.about.close") && !miss.contains("ui.privacy.sum.dice"), "missing lists only keys with no words anywhere: " + miss);
    check(PrivacyNotice.missing(k -> "words").isEmpty(), "a full game misses nothing");
    // the tournament line only in a game that fetches schedules (a core Feed made)
    check(!PrivacyNotice.summaryHtml(k -> k).contains("Tournaments:") && !PrivacyNotice.html(k -> k).contains("Tournament schedules"), "no tournament line without a Feed");
    new ccue.tournament.Feed("CCX", null, null, n -> null);
    check(PrivacyNotice.summaryHtml(k -> k).contains("Tournaments: once a day") && PrivacyNotice.html(k -> k).contains("Tournament schedules"), "tournament line once a Feed is made");
    // the commandsandcolors.net section only in a game whose game-over window reads the site (v0.184.0), never in the summary
    check(!PrivacyNotice.html(k -> k).contains("commandsandcolors.net"), "no site section before a game reads the site");
    PrivacyNotice.readsSitePages();
    check(PrivacyNotice.html(k -> k).contains("public page on commandsandcolors.net") && !PrivacyNotice.summaryHtml(k -> k).contains("commandsandcolors.net"), "site section in the full notice only, once the game reads the site");
    check(PrivacyNotice.keys().contains("ui.privacy.keptHead") && PrivacyNotice.keys().contains("ui.privacy.sum.sold"), "keys lists heads and points");
    // the source scan the games' tools do: { "key", "value" } pairs must never have a key name as the value
    Pattern pair = Pattern.compile("\\{\\s*\"([a-z][A-Za-z0-9_.]+)\"\\s*,\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    Pattern bad = Pattern.compile("(?i)secure dice|fair ?play|secure server");
    for (String root : new String[] { "engine/src", "ui/src", "vassal/src" })
      try (java.util.stream.Stream<Path> s = Files.walk(Paths.get(root))) {
        for (Path f : (Iterable<Path>) s.filter(x -> x.toString().endsWith(".java"))::iterator) {
          Matcher m = pair.matcher(new String(Files.readAllBytes(f), "UTF-8"));
          while (m.find()) {
            String k = m.group(1), v = m.group(2);
            if (!(k.startsWith("ui.") || k.startsWith("intro.") || k.startsWith("setup.") || k.startsWith("log."))) continue;
            check(!v.matches("ui\\.[A-Za-z0-9_.]+"), f.getFileName() + " " + k + " has a key name as its words: " + v);
            check(!bad.matcher(v).find(), f.getFileName() + " " + k + " says " + v);
          }
        }
      }
    for (String k : PrivacyNotice.NEW_KEYS.keySet()) check(!bad.matcher(PrivacyNotice.NEW_KEYS.get(k)).find(), k + " English: " + PrivacyNotice.NEW_KEYS.get(k));
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
