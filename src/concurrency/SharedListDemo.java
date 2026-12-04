package concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Task 3: writer threads add to a shared CopyOnWriteArrayList while reader threads
 * iterate over it. No synchronized blocks are needed.
 */
public class SharedListDemo {

    private static final int WRITERS = 3;
    private static final int READERS = 2;
    private static final int ITEMS_PER_WRITER = 5;

    public static void main(String[] args) throws InterruptedException {
        final List<String> shared = new CopyOnWriteArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (int w = 1; w <= WRITERS; w++) {
            final String name = "W" + w;
            threads.add(new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int i = 1; i <= ITEMS_PER_WRITER; i++) {
                        shared.add(name + "-" + i);
                        sleep(3);
                    }
                }
            }, "writer-" + w));
        }

        for (int r = 1; r <= READERS; r++) {
            threads.add(new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int pass = 1; pass <= 3; pass++) {
                        // the iterator walks a snapshot, so writers cant break it
                        int seen = 0;
                        for (String item : shared) {
                            seen++;
                        }
                        System.out.println(Thread.currentThread().getName() + " pass " + pass
                                + " read " + seen + " items");
                        sleep(5);
                    }
                }
            }, "reader-" + r));
        }

        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("final list: " + shared);
        System.out.println("size " + shared.size() + ", expected " + (WRITERS * ITEMS_PER_WRITER));
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
