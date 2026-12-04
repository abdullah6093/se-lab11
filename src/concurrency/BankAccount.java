package concurrency;

/**
 * A bank account that many threads can use at once. Every method holds the
 * account's lock, so the check and the update in withdraw happen together.
 */
public class BankAccount {

    private int balance;

    /** @param initial starting balance, at least 0 */
    public BankAccount(int initial) {
        if (initial < 0) {
            throw new IllegalArgumentException("initial balance must be >= 0");
        }
        this.balance = initial;
    }

    /**
     * @param amount amount to add, greater than 0
     * @return the balance after the deposit
     */
    public synchronized int deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        balance += amount;
        return balance;
    }

    /**
     * Takes money out only if there is enough.
     *
     * @param amount amount to take, greater than 0
     * @return the balance after the withdrawal, or -1 if the balance was too low
     *         (then nothing changes)
     */
    public synchronized int withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        if (amount > balance) {
            return -1;
        }
        balance -= amount;
        return balance;
    }

    public synchronized int getBalance() {
        return balance;
    }
}
