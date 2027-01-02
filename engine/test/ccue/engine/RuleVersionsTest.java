// SPDX-License-Identifier: LGPL-2.1-only
package ccue.engine;

import java.util.*;

/** RuleVersions: needs from options and other things, the cap, unlisted options, versions newer than a build. ALL OK. */
public class RuleVersionsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    RuleVersions v = new RuleVersions("0.1.0").old("PATHS", "SEEDED").option("FEWEST_IGNORE", "0.1.523").option("BB_ASK", "0.1.538").option("DICE", "0.1.200").other("OVERRIDE", "MANUAL", "0.1.146");
    check(v.needs(Arrays.asList("PATHS", "SEEDED"), null, null).equals("0.1.0"), "old options need only the baseline");
    check(v.needs(Arrays.asList("PATHS", "FEWEST_IGNORE"), null, null).equals("0.1.523"), "the highest option wins");
    check(v.needs(Arrays.asList("BB_ASK", "FEWEST_IGNORE"), null, "0.1.530").equals("0.1.530"), "never newer than the module itself (a build numbered below an entry)");
    check(v.needs(Arrays.asList("DICE:abc123"), null, null).equals("0.1.200"), "an option with a value: by its name");
    check(v.needs(Collections.<String>emptyList(), Collections.singletonList(new String[] { "OVERRIDE", "MANUAL" }), null).equals("0.1.146"), "other things in the record");
    check(v.unlisted(Arrays.asList("PATHS", "FEWEST_IGNORE", "NEW_RULE", "DICE:x", "ZED:1")).equals(Arrays.asList("NEW_RULE", "ZED")), "unlisted options found: " + v.unlisted(Arrays.asList("PATHS", "FEWEST_IGNORE", "NEW_RULE", "DICE:x", "ZED:1")));
    check(v.newerThan("0.1.530").equals(Collections.singletonList("BB_ASK 0.1.538")), "entries newer than a build: " + v.newerThan("0.1.530"));
    check(RuleVersions.compare("0.1.146", "0.1.99") > 0 && RuleVersions.compare("0.1.523.4", "0.1.523") > 0 && RuleVersions.compare("0.2", "0.1.999") > 0 && RuleVersions.compare("0.1.5", "0.1.5") == 0, "numeric compare");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
