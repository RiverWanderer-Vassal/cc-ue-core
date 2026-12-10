package ccue.engine;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Workers, ReplayCache and HexTable (core v0.33.0). Prints ALL OK. */
public final class WorkersTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }

  /** A toy game: the state is the list of steps applied (copy shares nothing). */
  static final class Toy implements ReplayCache.Game<List<String>> {
    final AtomicInteger applied = new AtomicInteger();
    public List<String> start() { return new ArrayList<>(); }
    public List<String> copy(List<String> s) { return new ArrayList<>(s); }
    public void apply(List<String> s, String step) { applied.incrementAndGet(); s.add(step); }
  }

  public static void main(String[] a) throws Exception {
    // --- Workers
    check(Workers.SIZE >= 2, "pool has at least two workers (" + Workers.SIZE + ")");
    String[] name = new String[1]; boolean[] daemon = new boolean[1];
    Workers.pool().submit(() -> { name[0] = Thread.currentThread().getName(); daemon[0] = Thread.currentThread().isDaemon(); }).get();
    check(name[0].startsWith("ue-worker-") && daemon[0], "workers are named daemon threads (" + name[0] + ")");
    check(!Workers.inPool(), "the main thread is not a worker");
    List<Integer> in = new ArrayList<>(); for (int i = 0; i < 40; i++) in.add(i);
    Set<String> threads = ConcurrentHashMap.newKeySet();
    List<Integer> sq = Workers.parallel(in, x -> { threads.add(Thread.currentThread().getName()); sleep(10); return x * x; });
    boolean order = true; for (int i = 0; i < 40; i++) order &= sq.get(i) == i * i;
    check(order, "parallel keeps the inputs' order");
    check(threads.size() == Math.min(Workers.BATCH, 40) && threads.stream().allMatch(n -> n.startsWith("ue-batch-")), "parallel runs on the batch pool, every core (" + threads.size() + " of " + Runtime.getRuntime().availableProcessors() + ")");
    int[] prio = new int[1]; Workers.batch().submit(() -> prio[0] = Thread.currentThread().getPriority()).get();
    check(prio[0] == Thread.MIN_PRIORITY && Workers.BATCH == Runtime.getRuntime().availableProcessors(), "batch workers on every core at the lowest priority");
    long free = Workers.freeMemory();
    check(Workers.processes(1L << 20, 0) >= 1 && Workers.processes(1L << 20, 0) <= Workers.BATCH, "processes: one per core at most (" + Workers.processes(1L << 20, 0) + ", " + (free >> 20) + " MB free)");
    check(free < 0 || Workers.processes(Long.MAX_VALUE / 4, 0) == 1, "processes: at least one even when memory is short");
    check(free < 0 || Workers.processes(1L << 30, free) == 1, "processes: never eats into the memory kept free");
    List<String> nc = Workers.niced(Arrays.asList("ffmpeg", "-i", "x"));
    check(nc.get(nc.size() - 3).equals("ffmpeg") && (nc.size() == 3 || nc.subList(0, 3).equals(Arrays.asList("nice", "-n", "10"))), "niced puts nice -n 10 in front where there is one (" + nc + ")");
    List<Integer> nested = Workers.batch().submit(() -> Workers.parallel(in, x -> x + 1)).get(5, TimeUnit.SECONDS);
    check(nested.get(39) == 40, "parallel from inside a worker runs without waiting on itself");
    try { Workers.parallel(in, x -> { if (x == 7) throw new IllegalStateException("seven"); return x; }); check(false, "a failure is thrown"); }
    catch (IllegalStateException e) { check("seven".equals(e.getMessage()), "parallel throws the job's own failure"); }
    BlockingQueue<Object> got = new LinkedBlockingQueue<>();
    Workers.run(() -> 6 * 7, Runnable::run, got::add, got::add);
    check(Integer.valueOf(42).equals(got.poll(5, TimeUnit.SECONDS)), "run hands the result to done");
    Workers.run(() -> { throw new java.io.IOException("disk"); }, Runnable::run, got::add, got::add);
    Object f = got.poll(5, TimeUnit.SECONDS);
    check(f instanceof java.io.IOException, "run hands a failure to failed");
    // Latest: only the newest answer is delivered
    ExecutorService edt = Executors.newSingleThreadExecutor();
    Workers.Latest latest = new Workers.Latest(edt);
    List<Integer> shown = Collections.synchronizedList(new ArrayList<>());
    CountDownLatch slow = new CountDownLatch(1);
    latest.run(() -> { try { slow.await(); } catch (InterruptedException e) { /* superseded */ } return 1; }, shown::add);
    latest.run(() -> 2, shown::add);
    Thread.sleep(200); slow.countDown(); Thread.sleep(200);
    edt.submit(() -> { }).get();
    check(shown.equals(Collections.singletonList(2)), "Latest drops an answer the game has moved past (" + shown + ")");
    latest.run(() -> { sleep(100); return 3; }, shown::add); latest.forget(); Thread.sleep(300); edt.submit(() -> { }).get();
    check(!shown.contains(3), "forget drops what is on its way");
    edt.shutdown();

    // --- ReplayCache
    Toy toy = new Toy();
    ReplayCache<List<String>> rc = new ReplayCache<>(toy, 10);
    List<String> rec = new ArrayList<>(); for (int i = 0; i < 95; i++) rec.add("s" + i);
    check(rc.last(rec).equals(rec), "a cold replay gives the whole record");
    int cold = toy.applied.get();
    check(cold == 95, "a cold replay applies each step once (" + cold + ")");
    check(rc.kept() == 9, "a copy every 10 steps (" + rc.kept() + ")");
    rec.add("s95");
    List<String> s = rc.last(rec);
    check(s.equals(rec) && toy.applied.get() - cold == 6, "one more step replays from the nearest copy (" + (toy.applied.get() - cold) + " steps)");
    s.add("changed by caller");
    check(rc.at(rec, 90).size() == 90, "the caller's copy is its own");
    int before = toy.applied.get();
    List<String> undone = new ArrayList<>(rec.subList(0, 42)); undone.add("other");
    check(rc.last(undone).equals(undone), "a record that went another way replays correctly");
    check(toy.applied.get() - before == 3, "an undo replays only from the copy before it (" + (toy.applied.get() - before) + " steps)");
    check(rc.kept() == 4, "copies after the change are dropped (" + rc.kept() + " kept)");
    check(rc.at(rec, 0).isEmpty(), "step 0 is the start");
    // many workers at once
    rc.clear();
    List<List<String>> res = Workers.parallel(Arrays.asList(95, 50, 17, 96, 3, 60, 88, 95), n -> rc.at(rec, n));
    boolean same = true; int[] ns = {95, 50, 17, 96, 3, 60, 88, 95};
    for (int i = 0; i < ns.length; i++) same &= res.get(i).equals(rec.subList(0, ns[i]));
    check(same, "workers sharing one cache each get the right state");

    // --- HexTable
    AtomicInteger made = new AtomicInteger();
    HexTable<int[]> t = new HexTable<>(-2, 30, -2, 12, (c, r) -> { made.incrementAndGet(); return new int[] {c, r}; });
    check(made.get() == 33 * 15, "every hex of the range made up front (" + made.get() + ")");
    check(t.get(5, 7) == t.get(5, 7) && t.get(5, 7)[0] == 5 && t.get(5, 7)[1] == 7, "a lookup gives the one instance");
    check(t.get(-2, -2)[0] == -2 && t.inRange(30, 12) && !t.inRange(31, 0), "the range edges");
    Set<int[]> far = ConcurrentHashMap.newKeySet();
    Workers.parallel(in, x -> { far.add(t.get(100, 100)); return t.get(x % 30, x % 12); });
    check(far.size() == 1 && t.outside() == 1, "outside the range: still one instance from every thread");
    long t0 = System.nanoTime(); long sum = 0;
    for (int k = 0; k < 2_000_000; k++) sum += t.get(k % 26, k % 9)[0];
    long ms = (System.nanoTime() - t0) / 1_000_000;
    check(sum > 0, "two million lookups in " + ms + " ms");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
  static void sleep(int ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
}
