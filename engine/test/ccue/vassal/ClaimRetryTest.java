// SPDX-License-Identifier: LGPL-2.1-only
package ccue.vassal;

/** ClaimRetry: 429, 500, 503 and no answer are asked again with growing gaps, never refused; 403 and 409 refuse (after the
 *  other identities); 401 asks for sign-in. Prints ALL OK. */
public class ClaimRetryTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    check(ClaimRetry.of(new DiceService.Refused(429, "too many requests")) == ClaimRetry.Kind.TRY_AGAIN, "429: ask again, not a refusal");
    check(ClaimRetry.of(new DiceService.Refused(500, "internal error")) == ClaimRetry.Kind.TRY_AGAIN, "500: ask again");
    check(ClaimRetry.of(new DiceService.Refused(503, "unavailable")) == ClaimRetry.Kind.TRY_AGAIN, "503: ask again");
    check(ClaimRetry.of(new DiceService.Refused(403, "seat held")) == ClaimRetry.Kind.TAKEN, "403: taken (a real refusal)");
    check(ClaimRetry.of(new DiceService.Refused(409, "seat claimed")) == ClaimRetry.Kind.TAKEN, "409: taken (a real refusal)");
    check(ClaimRetry.of(new DiceService.Refused(409, "rolls limit reached")) == ClaimRetry.Kind.TRY_AGAIN, "409 capacity limit: busy, ask again");
    check(ClaimRetry.of(new DiceService.Refused(401, "sign in")) == ClaimRetry.Kind.SIGN_IN, "401: sign in");
    check(ClaimRetry.of(new java.io.IOException("connection reset")) == ClaimRetry.Kind.TRY_AGAIN, "no answer: ask again");
    check(ClaimRetry.of(200) == ClaimRetry.Kind.OK && ClaimRetry.of(400) == ClaimRetry.Kind.OTHER && ClaimRetry.of(0) == ClaimRetry.Kind.TRY_AGAIN, "plain statuses");

    long[] now = { 0 };
    ClaimRetry r = new ClaimRetry(); r.clock = () -> now[0];
    check(r.due(), "first claim: due at once");
    check(r.tryAgainLater() == 3_000 && !r.due(), "busy: wait 3 s");
    now[0] += 3_000; check(r.due(), "due after 3 s");
    check(r.tryAgainLater() == 6_000, "busy again: 6 s");
    r.tryAgainLater(); r.tryAgainLater();
    check(r.tryAgainLater() == ClaimRetry.MAX_GAP_MS && r.tryAgainLater() == ClaimRetry.MAX_GAP_MS, "the gaps stop growing at 30 s");
    r.answered();
    check(r.due() && r.fails() == 0 && r.tryAgainLater() == 3_000, "answered: starts from 3 s again");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
