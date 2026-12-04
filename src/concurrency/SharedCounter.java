package concurrency;

/**
 * Task 2: three threads increment one shared counter 100 times each.
 * increment() is synchronized, so the final value is always 300.
 *
 * Usage: java concurrency.SharedCounter [timesPerThread]
 */
public class SharedCounter {

    private static final int THREADS = 3;

    private int count = 0;

    /** Adds 1 to the counter while holding this object's lock. */
    public synchronized void increment() {
        count++;
    }

    // same thing without the lock, only here to show the race condition
    // count++ is read, add, write so two threads can read the same old value
    public void unsafeIncrement() {
        count++;
    }

    public synchronized int get() {
        return count;
    }

    /**
     * Starts THREADS threads that each increment a new counter `times` times and waits for them.
     *
     * @param times increments per thread, at least 0
     * @param synced true to use increment(), false to use unsafeIncrement()
     * @return the final counter value
     */
    static int runThreads(final int times, final boolean synced) throws InterruptedException {
        final SharedCounter counter = new SharedCounter();
        Thread[] threads = new Thread[THREADS];
        for (int t = 0; t < THREADS; t++) {
            threads[t] = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < times; i++) {
                        if (synced) {
                            counter.increment();
                        } else {
                            counter.unsafeIncrement();
                        }
                    }
                }
            });
            threads[t].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return counter.get();
    }

    public static void main(String[] args) throws InterruptedException {
        int times = args.length > 0 ? Integer.parseInt(args[0]) : 100;
        int expected = THREADS * times;
        System.out.println(THREADS + " threads x " + times + " increments, expected " + expected);
        System.out.println("without synchronized: " + runThreads(times, false));
        System.out.println("with synchronized:    " + runThreads(times, true));
    }
}
