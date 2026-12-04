package concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Task 4: client threads make random deposits and withdrawals on one account.
 * At the end the balance must equal the start plus every change that went through.
 */
public class BankSimulation {

    private static final int START = 1000;
    private static final int CLIENTS = 4;
    private static final int TRANSACTIONS = 5;

    public static void main(String[] args) throws InterruptedException {
        final BankAccount account = new BankAccount(START);
        // net change of all clients, AtomicInteger so no lock is needed for it
        final AtomicInteger netChange = new AtomicInteger();
        List<Thread> clients = new ArrayList<>();

        for (int c = 1; c <= CLIENTS; c++) {
            clients.add(new Thread(new Runnable() {
                @Override
                public void run() {
                    String me = Thread.currentThread().getName();
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    for (int i = 0; i < TRANSACTIONS; i++) {
                        int amount = rnd.nextInt(1, 11) * 50;
                        boolean isDeposit = rnd.nextBoolean();
                        // print inside the same lock so the log is in the real order
                        synchronized (account) {
                            if (isDeposit) {
                                int after = account.deposit(amount);
                                netChange.addAndGet(amount);
                                System.out.printf("%s deposit  %4d -> balance %d%n", me, amount, after);
                            } else {
                                int after = account.withdraw(amount);
                                if (after >= 0) {
                                    netChange.addAndGet(-amount);
                                    System.out.printf("%s withdraw %4d -> balance %d%n", me, amount, after);
                                } else {
                                    System.out.printf("%s withdraw %4d -> refused, not enough money%n", me, amount);
                                }
                            }
                        }
                        try {
                            Thread.sleep(rnd.nextInt(1, 10)); // let other clients get a turn
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                }
            }, "client-" + c));
        }

        for (Thread t : clients) {
            t.start();
        }
        for (Thread t : clients) {
            t.join();
        }
        int expected = START + netChange.get();
        System.out.println("final balance " + account.getBalance() + ", expected " + START + " + ("
                + netChange.get() + ") = " + expected);
        System.out.println(account.getBalance() == expected ? "balance is correct" : "balance is WRONG");
    }
}
