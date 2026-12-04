/**
 * Lab Task 2: Thread Synchronization
 * Three threads each increment a shared counter 100 times.
 * The synchronized version always ends at 300.
 * An unsynchronized version is included (with a larger loop) to show a race condition.
 */
public class Task2_ThreadSynchronization {

    // Thread-safe counter
    static class SafeCounter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public synchronized int getCount() {
            return count;
        }
    }

    // NOT thread-safe: count++ is read-modify-write, so updates can be lost
    static class UnsafeCounter {
        private int count = 0;

        public void increment() {
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    interface Incrementable {
        void increment();
    }

    static void runThreads(Incrementable counter, int threads, int perThread) throws InterruptedException {
        Thread[] workers = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < perThread; j++) {
                    counter.increment();
                }
            }, "Worker-" + (i + 1));
            workers[i].start();
        }
        for (Thread t : workers) {
            t.join();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Required task: 3 threads x 100 increments, synchronized
        SafeCounter safe = new SafeCounter();
        runThreads(safe::increment, 3, 100);
        System.out.println("Synchronized counter (3 x 100): " + safe.getCount()
                + (safe.getCount() == 300 ? "  -> correct" : "  -> WRONG"));

        // Demonstration of the race condition (larger loop makes it visible)
        UnsafeCounter unsafe = new UnsafeCounter();
        runThreads(unsafe::increment, 3, 100_000);
        System.out.println("Unsynchronized counter (3 x 100000, expected 300000): " + unsafe.getCount());

        SafeCounter safeBig = new SafeCounter();
        runThreads(safeBig::increment, 3, 100_000);
        System.out.println("Synchronized counter   (3 x 100000, expected 300000): " + safeBig.getCount());
    }
}