package concurrency;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Task 1: two threads run at the same time. One prints the numbers 1 to 10,
 * the other prints their squares.
 */
public class NumbersAndSquares {

    // way 1: extend Thread and override run()
    static class NumberThread extends Thread {
        NumberThread() {
            super("numbers");
        }

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println(getName() + ": " + i);
                pause();
            }
        }
    }

    // way 2: implement Runnable and pass it to a Thread
    static class SquareTask implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println(Thread.currentThread().getName() + ": " + i + "^2 = " + (i * i));
                pause();
            }
        }
    }

    // small random sleep so the threads interleave diffrently every run
    private static void pause() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(5, 20));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread numbers = new NumberThread();
        Thread squares = new Thread(new SquareTask(), "squares");
        numbers.start();
        squares.start();
        numbers.join();
        squares.join();
        System.out.println("both threads finished");
    }
}
