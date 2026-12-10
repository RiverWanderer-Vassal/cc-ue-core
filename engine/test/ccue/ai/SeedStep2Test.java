package ccue.ai;

import ccue.engine.Side;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;

/** The pieces moved from CCN UE into core on 16 Nov 2026 (docs/seeding.md, audit): AiReply, RulesSoak, LogNames,
 *  ChatLog, HoverRegions. Prints ALL OK. */
public final class SeedStep2Test {
  static int fails, checks;
  static void ok(boolean c, String what) { checks++; if (!c) { fails++; System.out.println("FAIL: " + what); } }

  public static void main(String[] a) throws Exception {
    // AiReply
    AiReply r = AiReply.parse("Thinking...\n**CHOICE 3**\nREASON: soften first");
    ok(r.ok() && r.choice == 3 && r.reason.equals("soften first"), "CHOICE in prose: " + r.choice + " / " + r.reason);
    r = AiReply.parse("```\nPLAN\n- CARD Probe Center\n1. ORDER 5,7\nMOVE 5,7 -> 6,6\n```\nREASON press");
    ok(r.isPlan() && r.plan.size() == 3 && r.plan.get(2).equals("MOVE 5,7 -> 6,6"), "PLAN cleaned: " + r.plan);
    ok(!AiReply.parse("attack on the left").ok() && !AiReply.parse("").ok(), "unreadable replies refused");
    // RulesSoak on AiTest's toy game: the random bot keeps the rules; a bot that cheats is caught
    AiTest.PileRules rules = new AiTest.PileRules();
    RulesSoak<AiTest.Pile, AiTest.Act> soak = new RulesSoak<>(rules, seed -> new AiTest.Pile(9, seed), () -> Bot.random(rules),
        g -> g.pile < 0 ? Collections.singletonList("negative pile") : Collections.emptyList(), 500);
    RulesSoak.Report rep = soak.run("pile", 20, new RulesSoak.Report());
    ok(rep.clean() && rep.games == 60 && rep.answers > 0, "toy soak clean: " + rep);
    RulesSoak<AiTest.Pile, AiTest.Act> bad = new RulesSoak<>(rules, seed -> new AiTest.Pile(9, seed),
        () -> Bot.of((g, rr) -> new AiTest.Act("TAKE", 4, 0), "greedy"), null, 500);
    RulesSoak.Report rb = bad.run("pile", 2, new RulesSoak.Report());
    ok(rb.refused > 0 && !rb.clean() && !rb.notes.isEmpty(), "illegal answers counted: " + rb);
    // LogNames
    String n = ccue.vassal.LogNames.name("CCA", "001", "Mark B", "Nick", "03480c");
    ok(n.equals("CCA001-MarkBVsNick-03480c"), "log name by key: " + n);
    ok(ccue.vassal.LogNames.name("CCN", "B001", "Mark", "", LocalDate.of(2026, 11, 16), 3).equals("CCNB001-MarkVsOpen-26111603"), "log name by date");
    File dir = Files.createTempDirectory("logs").toFile();
    File s1 = ccue.vassal.LogNames.session(dir, "G"); s1.createNewFile();
    ok(ccue.vassal.LogNames.session(dir, "G").getName().equals("G-2.vlog"), "second session numbered");
    ok(ccue.vassal.LogNames.beside(s1, " chat.txt").getName().equals("G chat.txt"), "companion beside the log");
    // ChatLog
    ok(ccue.vassal.ChatLog.indexed("the hill?", "t3.2.57").equals("the hill?  [t3.2.57]"), "chat line indexed");
    ok(ccue.vassal.ChatLog.indexed("/roll", "t3.2.57").equals("/roll"), "console command left as typed");
    ok(ccue.vassal.ChatLog.normalise("<Mark> - t3.2.57 hello", "t4.1.1").equals("<Mark> - hello  [t3.2.57]"), "old prefix moved to the end");
    // HoverRegions
    ccue.ui.HoverRegions h = new ccue.ui.HoverRegions();
    h.add(new Rectangle(0, 0, 10, 10), "under"); h.add(new Rectangle(5, 5, 10, 10), "over"); h.add(new Rectangle(50, 50, 1, 1), "");
    ok("over".equals(h.at(new Point(6, 6))) && "under".equals(h.at(new Point(1, 1))) && h.at(new Point(40, 40)) == null && h.size() == 2, "hover regions");
    System.out.println(fails == 0 ? "ALL OK (" + checks + " checks)" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
