import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lab Task 4: Simulation of Bank Transaction System
 * Multiple client threads perform random deposits and withdrawals on one account.
 * Account uses synchronized methods; AtomicInteger counters independently track
 * the totals so the final balance can be verified.
 */
public class Task4_BankTransactionSystem {

    static class BankAccount {
        private int balance;

        public BankAccount(int initialBalance) {
            this.balance = initialBalance;
        }

        public synchronized void deposit(int amount) {
            balance += amount;
        }

        // Returns true if the withdrawal succeeded (no overdraft allowed)
        public synchronized boolean withdraw(int amount) {
            if (amount <= balance) {
                balance -= amount;
                return true;
            }
            return false;
        }

        public synchronized int getBalance() {
            return balance;
        }
    }

    static class Client implements Runnable {
        private final BankAccount account;
        private final int transactions;
        private final AtomicInteger totalDeposited;
        private final AtomicInteger totalWithdrawn;
        private final AtomicInteger failedWithdrawals;
        private final Random random = new Random();

        Client(BankAccount account, int transactions, AtomicInteger totalDeposited,
               AtomicInteger totalWithdrawn, AtomicInteger failedWithdrawals) {
            this.account = account;
            this.transactions = transactions;
            this.totalDeposited = totalDeposited;
            this.totalWithdrawn = totalWithdrawn;
            this.failedWithdrawals = failedWithdrawals;
        }

        @Override
        public void run() {
            String name = Thread.currentThread().getName();
            for (int i = 0; i < transactions; i++) {
                int amount = random.nextInt(500) + 1; // 1..500
                if (random.nextBoolean()) {
                    account.deposit(amount);
                    totalDeposited.addAndGet(amount);
                    System.out.println(name + " deposited " + amount);
                } else {
                    if (account.withdraw(amount)) {
                        totalWithdrawn.addAndGet(amount);
                        System.out.println(name + " withdrew " + amount);
                    } else {
                        failedWithdrawals.incrementAndGet();
                        System.out.println(name + " FAILED to withdraw " + amount + " (insufficient funds)");
                    }
                }
                try {
                    Thread.sleep(random.nextInt(10));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int initialBalance = 1000;
        final int numClients = 5;
        final int transactionsPerClient = 20;

        BankAccount account = new BankAccount(initialBalance);
        AtomicInteger totalDeposited = new AtomicInteger();
        AtomicInteger totalWithdrawn = new AtomicInteger();
        AtomicInteger failedWithdrawals = new AtomicInteger();

        Thread[] clients = new Thread[numClients];
        for (int i = 0; i < numClients; i++) {
            clients[i] = new Thread(
                    new Client(account, transactionsPerClient, totalDeposited, totalWithdrawn, failedWithdrawals),
                    "Client-" + (i + 1));
            clients[i].start();
        }
        for (Thread t : clients) t.join();

        int expected = initialBalance + totalDeposited.get() - totalWithdrawn.get();
        System.out.println("\n========== SUMMARY ==========");
        System.out.println("Initial balance    : " + initialBalance);
        System.out.println("Total deposited    : " + totalDeposited.get());
        System.out.println("Total withdrawn    : " + totalWithdrawn.get());
        System.out.println("Failed withdrawals : " + failedWithdrawals.get());
        System.out.println("Expected balance   : " + expected);
        System.out.println("Actual balance     : " + account.getBalance());
        System.out.println(expected == account.getBalance() ? "Balance is accurate." : "MISMATCH - race condition!");
    }
}