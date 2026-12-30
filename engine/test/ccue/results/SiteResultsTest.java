package ccue.results;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

/** SiteResults: a scenario page's figures and logged games as commandsandcolors.net serves them; the already-logged
 *  check. A cut-down copy of a real page's markup (30 Dec 2026). Offline. Prints ALL OK. */
public final class SiteResultsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static final String PAGE = "<div><span class=\"text-uppercase\">Total Plays:</span> <span class=\"fw-bold fs-6\">35</span></div>"
      + "<div class=\"d-flex\"><div class=\"ms-2\">Top Army</div><div class=\"small\">Avg VP 6.1</div><div class=\"fw-bold text-success\">(69%)</div></div>"
      + "<div class=\"d-flex\"><div class=\"ms-2\">Bottom Army</div><div class=\"small\">Avg VP 4.0</div><div class=\"fw-bold text-danger\">(31%)</div></div>"
      + "<table><thead><tr><th>Matchup (Top Army vs Bottom Army)</th><th>Date</th></tr></thead><tbody>"
      + "<tr><td class=\"text-center\"><i class='bi bi-trophy' title='Winner'></i> <span class='text-success'><strong>RiverWanderer</strong> (8)</span> <span class='mx-1'>vs</span> <span class='text-danger'>Parry (4)</span></td>  <td>2026-11-23</td></tr>"
      + "<tr><td class=\"text-center\"><span class='text-danger'>Jean&nbsp;Luc (3)</span> <span>vs</span> <i title='Winner'></i> <span class='text-success'><strong>Solo</strong> (6)</span></td><td>2026-10-02</td></tr>"
      + "</tbody></table>";
  public static void main(String[] a) {
    SiteResults r = SiteResults.parse(PAGE);
    check(r.plays == 35, "plays " + r.plays);
    check(r.topPct == 69 && r.bottomPct == 31, "shares " + r.topPct + " " + r.bottomPct);
    check(r.rows.size() == 2, "rows " + r.rows);
    SiteResults.Row x = r.rows.get(0);
    check(x.top.equals("RiverWanderer") && x.topVp == 8 && x.bottom.equals("Parry") && x.bottomVp == 4 && x.date.equals(LocalDate.of(2026, 11, 23)), "row " + x);
    check(r.rows.get(1).top.equals("Jean Luc"), "entities: " + r.rows.get(1).top);
    check(r.logged(8, 4, LocalDate.of(2026, 11, 24), Arrays.asList("riverwanderer")) == x, "same banners, a day out, name case-folded");
    check(r.logged(8, 4, LocalDate.of(2026, 11, 23), Arrays.asList("Someone")) == null, "another player's game");
    check(r.logged(8, 4, LocalDate.of(2026, 11, 26), Collections.emptyList()) == null, "three days out");
    check(r.logged(4, 8, LocalDate.of(2026, 11, 23), Collections.emptyList()) == null, "banners the other way round");
    check(r.logged(3, 6, LocalDate.of(2026, 10, 2), Collections.emptyList()) != null, "no names known: banners and date");
    SiteResults empty = SiteResults.parse("<html>nothing</html>");
    check(empty == null, "not a scenario page");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
