// SPDX-License-Identifier: LGPL-2.1-only
package ccue.tournament;

import java.util.*;

/** Schedules: reading, checking, heats, slots, standings, log names and forum posts. Prints ALL OK. */
public final class TournamentTest {
  static int fails;
  static void check(String what, boolean ok) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  static final String MT =
      "{\"format\":\"ccue-tournament/1\",\"game\":\"CCM\",\"id\":\"MT08\",\"name\":\"Fall of the King\",\"organiser\":\"Mark McG\",\"placeholder\":true,"
    + "\"minVersion\":\"0.0.42\",\"standard\":{\"options\":[\"WOTR\"],\"secureDice\":true},"
    + "\"structure\":[{\"stage\":\"groups\",\"match\":\"single\",\"scoring\":\"banners\",\"ties\":[\"blocksLost\"],\"advance\":2},"
    + "{\"stage\":\"knockout\",\"match\":\"bothSides\",\"from\":\"groupTop2\",\"scoring\":\"banners\"}],"
    + "\"players\":[{\"name\":\"Ann\",\"group\":\"Red\"},{\"name\":\"Bob\",\"group\":\"Red\"},{\"name\":\"Cy\",\"group\":\"White\"},{\"name\":\"Di\",\"group\":\"White\"}],"
    + "\"rounds\":[{\"round\":\"training\",\"scenario\":\"WOTR01\",\"training\":true},"
    + "{\"round\":\"R1\",\"scenario\":\"WOTR02\",\"heat\":1,\"groupSides\":{\"Red\":\"TOP\",\"White\":\"BOTTOM\"},\"due\":\"2027-01-31\"},"
    + "{\"round\":\"R2\",\"scenario\":\"WOTR03\",\"heat\":2,\"groupSides\":{\"White\":\"TOP\",\"Red\":\"BOTTOM\"}},"
    + "{\"round\":\"Final\",\"scenario\":\"WOTR07\",\"stage\":1,\"pairs\":[{\"a\":\"Ann\",\"b\":\"Cy\",\"game1\":{\"a\":\"top\"}}]}],"
    + "\"results\":[{\"round\":\"R1\",\"a\":\"Ann\",\"b\":\"Cy\",\"sides\":[\"TOP\",\"BOTTOM\"],\"banners\":[6,3],\"blocksLost\":[4,9]},"
    + "{\"round\":\"R1\",\"a\":\"Bob\",\"b\":\"Di\",\"sides\":[\"TOP\",\"BOTTOM\"],\"banners\":[3,6],\"blocksLost\":[8,5]}],"
    + "\"reporting\":{\"mode\":\"forum\",\"film\":false}}";

  static TournamentRules rules(String version) {
    return new TournamentRules() {
      public String game() { return "CCM"; }
      public String version() { return version; }
      public boolean hasScenario(String c) { return c.startsWith("WOTR"); }
      public String scenarioName(String c) { return "WOTR02".equals(c) ? "Blore Heath" : c; }
      public String sideName(String c, String s) { return "TOP".equals(s) ? "Lancastrian" : "Yorkist"; }
      public boolean knowsOption(String k) { return "WOTR".equals(k); }
    };
  }

  public static void main(String[] a) {
    Schedule s = Schedule.parse(MT);
    check("reads id, name, placeholder", "MT08".equals(s.id) && "Fall of the King".equals(s.name) && s.placeholder);
    check("standard options and secure dice", s.standard.options.equals(List.of("WOTR")) && s.standard.secureDice);
    check("round inherits standard", s.round("R1").standard.options.equals(List.of("WOTR")));
    check("no problems for 0.0.42", s.problems(rules("0.0.42")).isEmpty());
    check("old version is a problem", s.problems(rules("0.0.41")).size() == 1);
    check("groups in order", s.groups().equals(List.of("Red", "White")));

    List<Schedule.Pair> h1 = s.pairs(s.round("R1"));
    check("heat 1: Ann v Cy, Bob v Di, Red TOP", h1.size() == 2 && h1.get(0).a.equals("Ann") && h1.get(0).b.equals("Cy") && h1.get(1).b.equals("Di") && "TOP".equals(h1.get(0).game1));
    List<Schedule.Pair> h2 = s.pairs(s.round("R2"));
    check("heat 2: White TOP, Cy v Bob, Di v Ann", h2.size() == 2 && h2.get(0).a.equals("Cy") && h2.get(0).b.equals("Bob") && h2.get(1).b.equals("Ann"));
    List<Schedule.Slot> sl = s.slots(s.round("R2"), "Ann");
    check("Ann's R2 slot: v Di as BOTTOM", sl.size() == 1 && sl.get(0).opponent.equals("Di") && "BOTTOM".equals(sl.get(0).side));
    check("training has no pairs", s.pairs(s.round("training")).isEmpty());
    check("Ann's current round is R2", "R2".equals(s.current("Ann").id));
    List<Schedule.Slot> fin = s.slots(s.round("Final"), "Cy");
    check("final both sides: Cy BOTTOM then TOP", fin.size() == 2 && "BOTTOM".equals(fin.get(0).side) && "TOP".equals(fin.get(1).side) && fin.get(1).game == 2);

    String opt = s.gameOption(sl.get(0));
    check("game option", "TOURNAMENT:MT08:R2:G1:P1:TOP".equals(opt));
    String[] f = Schedule.fromOptions(List.of("SECURE_DICE", opt));
    check("option read back", Arrays.equals(f, new String[] { "MT08", "R2", "1", "1", "TOP" }));
    check("pair from option", s.pairOf(f).a.equals("Di") && s.pairOf(f).b.equals("Ann"));
    Schedule.Result made = s.resultOf(f, new int[] { 5, 2 }, new int[] { 6, 11 });
    check("result from option: Di TOP 5 banners, Ann BOTTOM 2", made.a.equals("Di") && made.banners[0] == 5 && made.blocksLost[1] == 11 && "BOTTOM".equals(made.sides[1]));
    check("log name", "MT08-R2-G1-Di-v-Ann".equals(TournamentText.logName(s, sl.get(0))));

    List<Standings.Line> st = Standings.of(s, 0);
    check("standings: Ann and Di 6 banners, Ann fewer blocks lost first", st.get(0).player.equals("Ann") && st.get(1).player.equals("Di") && st.get(0).points == 6);
    check("standings per group", Standings.group(st, "White").get(0).player.equals("Di"));
    check("OT points", Arrays.equals(Standings.otPoints(1, 1, 7, 5), new double[] { 2, 1 }) && Arrays.equals(Standings.otPoints(2, 0, 0, 0), new double[] { 3, 0 }));

    String post = TournamentText.forumPost(s, rules("0.0.42"), s.results.get(0));
    check("forum post", post.startsWith("MT08 Round 1 - Blore Heath\n") && post.contains("Ann (Lancastrian): 6 banners, 4 blocks lost") && post.contains("Cy (Yorkist): 3 banners, 9 blocks lost"));

    boolean threw = false; try { Schedule.parse("{\"format\":\"other\"}"); } catch (IllegalArgumentException e) { threw = true; }
    check("rejects another format", threw);
    threw = false; try { Schedule.parse("{\"format\":"); } catch (IllegalArgumentException e) { threw = true; }
    check("rejects broken JSON", threw);
    check("unknown player in pairs is a problem", !Schedule.parse(MT.replace("\"b\":\"Cy\",\"game1\"", "\"b\":\"Zed\",\"game1\"")).problems(rules("0.0.42")).isEmpty());
    check("versions compare", Schedule.newer("0.1.10", "0.1.9") && !Schedule.newer("0.0.42", "0.0.42"));

    try {
      java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("feed");
      Map<String, String> web = new HashMap<>();
      Feed fd = new Feed("CCM", dir, new String[] { "MT08.tournament.json" }, n -> MT, "http://x/");
      fd.http = web::get;
      check("feed: bundled schedule when offline", !fd.refresh(true) && fd.schedules(rules("0.0.42")).size() == 1);
      check("feed: bundled schedule hidden for an older module", fd.schedules(rules("0.0.40")).isEmpty());
      web.put("http://x/CCM/index.json", "{\"files\":[\"MT08.tournament.json\",\"bad.tournament.json\"]}");
      web.put("http://x/CCM/MT08.tournament.json", MT.replace("Fall of the King", "Fall of the King (fetched)"));
      web.put("http://x/CCM/bad.tournament.json", "{oops");
      check("feed: fetches and keeps only good files", fd.refresh(true) && java.nio.file.Files.exists(dir.resolve("MT08.tournament.json")) && !java.nio.file.Files.exists(dir.resolve("bad.tournament.json")));
      List<Schedule> got = fd.schedules(rules("0.0.42"));
      check("feed: fetched copy wins over bundled", got.size() == 1 && got.get(0).name.endsWith("(fetched)"));
      check("feed: no fetch again within a day", !fd.refresh(false));
      web.put("http://x/CCM/index.json", "{\"files\":[]}");
      check("feed: withdrawn schedule removed", fd.refresh(true) && fd.schedules(rules("0.0.42")).get(0).name.equals("Fall of the King"));
    } catch (java.io.IOException e) { check("feed: " + e, false); }

    // where it is run, sign-ups and player ids (Mark, 29 Dec 2026)
    check("default host: commandsandcolors.net, players known by C&C.net name", Schedule.CCNET_SITE.equals(s.site) && Schedule.CCNET.equals(s.idKind));
    check("no sign-up page: sign-ups not offered", !s.signupOpen("2026-12-29"));
    Schedule su = Schedule.parse(MT.replace("\"results\":[{", "\"host\":{\"signup\":\"https://example.org/signup\",\"signupCloses\":\"2027-01-10\"},\"results\":[],\"x\":[{")
        .replace("\"due\":\"2027-01-31\"", "\"opens\":\"2027-01-15\""));
    check("sign-ups open before closing", su.signupOpen("2026-12-29") && su.signupOpen("2027-01-10"));
    check("sign-ups closed after the closing day", !su.signupOpen("2027-01-11"));
    check("sign-up page checked", su.problems(rules("0.0.42")).isEmpty());
    Schedule dz = Schedule.parse(MT.replace("{\"name\":\"Ann\",", "{\"name\":\"Ann\",\"ccnet\":\"AnnTheBold\",\"discord\":\"ann#1\",").replace("\"organiser\"", "\"host\":{\"site\":\"discord\"},\"organiser\""));
    check("a Discord tournament knows players by Discord name", Schedule.DISCORD.equals(dz.idKind) && dz.playerById("ANN#1").name.equals("Ann") && dz.playerById("Ann") == null);
    check("C&C.net name found, listed name only when no other given", s.playerById(" ann ").name.equals("Ann") && Schedule.parse(MT.replace("{\"name\":\"Ann\",", "{\"name\":\"Ann\",\"ccnet\":\"AnnTheBold\",")).playerById("Ann") == null);
    check("bad sign-up page is a problem", !Schedule.parse(MT.replace("\"organiser\"", "\"host\":{\"signup\":\"http://x\"},\"organiser\"")).problems(rules("0.0.42")).isEmpty());

    // presets, some or all (Mark, 30 Dec 2026), and the pages the browser links
    Schedule pl = Schedule.parse(MT.replace("\"results\":[{", "\"standard\":{\"options\":[\"WOTR\"],\"off\":[\"WOTR\"]},\"links\":{\"forum\":\"https://f.example/t\"},\"results\":[],\"x\":[{"));
    Schedule.Locks lk = pl.locks(pl.round("R1"), null);
    check("an option switched on is locked on; one the schedule doesn't name is free", Boolean.TRUE.equals(lk.value("WOTR")) && lk.value("TOUCH_MOVE") == null && lk.value(Schedule.SECURE_DICE) == null && lk.side == null);
    Schedule la = Schedule.parse(MT.replace("\"results\":[{", "\"standard\":{\"secureDice\":true,\"lockAll\":true},\"results\":[],\"x\":[{"));
    Schedule.Locks ll = la.locks(la.round("R1"), la.slots(la.round("R1"), "Ann").get(0));
    check("lockAll: dice on, every other option off and locked, side from the game", Boolean.TRUE.equals(ll.value(Schedule.SECURE_DICE)) && Boolean.FALSE.equals(ll.value("TOUCH_MOVE")) && ll.all() && ll.side != null);
    Schedule ro = Schedule.parse(MT.replace("\"results\":[{", "\"standard\":{\"touchMove\":false},\"results\":[],\"x\":[{").replace("{\"round\":\"Final\",", "{\"round\":\"Final\",\"page\":\"https://f.example/final\",\"standard\":{\"off\":[\"WOTR\"]},"));
    check("a round's own presets; touchMove named false is locked off", Boolean.FALSE.equals(ro.locks(ro.round("Final"), null).value("WOTR")) && ro.locks(ro.round("R1"), null).value("WOTR") == null && Boolean.FALSE.equals(ro.locks(ro.round("R1"), null).value(Schedule.TOUCH_MOVE)));
    check("round page read; others none", "https://f.example/final".equals(ro.round("Final").page) && ro.round("R1").page == null);
    check("main page: forum thread when no main or sign-up page", "https://f.example/t".equals(pl.mainPage()) && s.mainPage() == null || s.links.containsKey("forum"));
    check("main page: sign-up page before the forum", su.mainPage().equals("https://example.org/signup"));
    check("heading tag", "signup".equals(su.tag("2026-12-29")) && (su.placeholder ? "placeholder" : "tournament").equals(su.tag("2027-02-01")));
    check("a round page must be https", !Schedule.parse(MT.replace("{\"round\":\"Final\",", "{\"round\":\"Final\",\"page\":\"http://x\",")).problems(rules("0.0.42")).isEmpty());

    // players (Players, SignupProof; from Medieval, 30 Dec 2026)
    Schedule pub = Schedule.parse(MT.replace("\"placeholder\":true,", "").replace("\"organiser\"", "\"host\":{\"idKind\":\"ccnet\"},\"links\":{\"forum\":\"https://f.example/t\"},\"organiser\""));
    Players pp = new Players("CCM", rules("0.0.42"), null, n -> null);
    java.util.Map<String, Schedule> only = new java.util.HashMap<>();
    String[][] who = { null };
    pp.account = () -> who[0] == null ? new String[2] : who[0];
    pp.secret = pu -> who[0] == null ? null : (who[0][0] + "/" + pu).getBytes(java.nio.charset.StandardCharsets.UTF_8);
    java.util.Map<String, String> web = new java.util.HashMap<>();
    pp.fetch = web::get; pp.registry = null;
    check("not signed in: sign in", pp.who(pub) == Players.Who.SIGN_IN && pp.me(pub) == null && pp.code(pub) == null);
    who[0] = new String[] { "acct1", "ann#1" };
    String code = pp.code(pub);
    check("signed in: a code UE- and six letters, the same each time", code != null && code.matches("UE-[0-9A-HJKMNP-TV-Z]{6}") && code.equals(pp.code(pub)));
    check("C&C.net tournament: asks for the name", pp.who(pub) == Players.Who.NEED_CCNET);
    try { java.nio.file.Path d = java.nio.file.Files.createTempDirectory("pl"); pp.init(d); } catch (java.io.IOException e) { throw new RuntimeException(e); }
    pp.setCcnetName("Ann");
    check("listed, not proven: needs proof, no games offered", pp.who(pub) == Players.Who.NEED_PROOF && pp.me(pub) == null);
    web.put("https://f.example/t", "<a href=\"#11\">#11</a><a href=\"/forum/user/5-ann.html\">Ann</a><p>in! " + code + "</p>");
    pp.check(pub);
    check("code in a post by that name: playing", pp.who(pub) == Players.Who.PLAYER && "Ann".equals(pp.me(pub)) && pp.mine(pub));
    pp.setCcnetName("Bob");
    check("another name: not proven by Ann's post", pp.who(pub) == Players.Who.NEED_PROOF);
    web.put("https://f.example/t", "<a href=\"#12\">#12</a><a href=\"/forum/user/6-bob.html\">Bob</a><p>quote <a href=\"/forum/user/5-ann.html\">Ann</a> " + code + "</p>");
    pp.check(pub);
    check("Bob's post holding the code counts for Bob", pp.who(pub) == Players.Who.PLAYER);
    // on another computer: no name yet, found again from the post holding the code (Mark, 30 Dec 2026)
    Players p2 = new Players("CCM", rules("0.0.42"), null, n -> null);
    p2.account = pp.account; p2.secret = pp.secret; p2.fetch = web::get; p2.registry = null;
    try { p2.init(java.nio.file.Files.createTempDirectory("pl2")); } catch (java.io.IOException e) { throw new RuntimeException(e); }
    web.put("https://f.example/t", "<a href=\"#11\">#11</a><a class=\"x\" href=\"/forum/user/5-mark-mcg.html\" title=\"y\">Mark McG</a><p>in! " + code + "</p>");
    check("another computer: name not known, worth checking", p2.who(pub) == Players.Who.NEED_CCNET && p2.worthChecking(pub) && !p2.checked(pub));
    p2.check(pub);
    check("name found from the post holding the code, and proven", "Mark McG".equals(p2.ccnetName()) && p2.proven(pub) && p2.checked(pub));
    Players p3 = new Players("CCM", rules("0.0.42"), null, n -> null);
    p3.account = pp.account; p3.secret = pp.secret; p3.fetch = web::get; p3.registry = null;
    try { p3.init(java.nio.file.Files.createTempDirectory("pl3")); } catch (java.io.IOException e) { throw new RuntimeException(e); }
    web.put("https://f.example/t", "<a href=\"#11\">#11</a><a href=\"/forum/user/5-ann.html\">Ann</a><p>" + code + "</p><a href=\"#12\">#12</a><a href=\"/forum/user/6-bob.html\">Bob</a><p>" + code + "</p>");
    p3.check(pub);
    check("two authors hold the code: no guess, both offered", p3.ccnetName() == null && p3.candidates.get(pub.id).size() == 2);
    p3.setCcnetName("Bob");
    check("a name entered: looked at again by itself", !p3.checked(pub));
    p3.check(pub);
    check("then proven", p3.proven(pub));
    // the round it opens at: the first unreported one not past its due date (OT2026 lists only the latest results; 30 Dec 2026)
    String lateText = MT.replace("\"placeholder\":true,", "").replace("\"organiser\"", "\"host\":{\"idKind\":\"ccnet\"},\"links\":{\"forum\":\"https://f.example/t\"},\"organiser\"").replace("\"heat\":2,", "\"heat\":2,\"due\":\"2027-03-31\",");
    Schedule late = Schedule.parse(lateText.substring(0, lateText.indexOf("\"results\"")) + "\"results\":[]," + lateText.substring(lateText.indexOf("\"reporting\"")));
    p3.check(late);
    ccue.ui.TournamentBar bar = new ccue.ui.TournamentBar(p3, () -> { });
    String[] day = { "2027-01-10" };
    p3.today = () -> day[0];
    check("opens at the first unreported round", late.results.isEmpty() && bar.currentRound(late) != null && "R1".equals(bar.currentRound(late).id));
    day[0] = "2027-02-15";
    check("a round past its due date and unreported is passed over for the live one", "R2".equals(bar.currentRound(late).id));
    day[0] = "2027-05-01";
    check("all past: the first unreported round", "R1".equals(bar.currentRound(late).id));
    check("placeholder schedule: never anyone's games", pp.me(s) == null);
    check("bundled schedules read through the index", new Players("CCM", rules("0.0.42"), "t.txt", n -> n.equals("t.txt") ? "a.tournament.json\n" : n.equals("a.tournament.json") ? MT : null).schedules().size() == 1);

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
