import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Lab Task 3: Concurrent Data Structures
 * Part A: CopyOnWriteArrayList with writer and reader threads.
 * Part B: ConcurrentHashMap with threads updating shared counts.
 * No explicit synchronized blocks are used.
 */
public class Task3_ConcurrentDataStructures {

    public static void main(String[] args) throws InterruptedException {
        partA_CopyOnWriteList();
        System.out.println();
        partB_ConcurrentHashMap();
    }

    // ---------- Part A ----------
    static void partA_CopyOnWriteList() throws InterruptedException {
        System.out.println("=== Part A: CopyOnWriteArrayList ===");
        List<String> shared = new CopyOnWriteArrayList<>();

        Thread[] threads = new Thread[5];

        // 3 writer threads, each adds 5 items
        for (int w = 0; w < 3; w++) {
            final int id = w + 1;
            threads[w] = new Thread(() -> {
                for (int i = 1; i <= 5; i++) {
                    shared.add("W" + id + "-item" + i);
                    sleep(20);
                }
            }, "Writer-" + id);
        }

        // 2 reader threads iterate while writers are modifying (no ConcurrentModificationException)
        for (int r = 0; r < 2; r++) {
            final int id = r + 1;
            threads[3 + r] = new Thread(() -> {
                for (int round = 1; round <= 5; round++) {
                    int seen = 0;
                    for (String s : shared) { // snapshot iterator
                        seen++;
                    }
                    System.out.println("Reader-" + id + " round " + round + " saw " + seen + " items");
                    sleep(30);
                }
            }, "Reader-" + id);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("Final size: " + shared.size() + " (expected 15)");
        System.out.println("Contents: " + shared);
    }

    // ---------- Part B ----------
    static void partB_ConcurrentHashMap() throws InterruptedException {
        System.out.println("=== Part B: ConcurrentHashMap ===");
        Map<String, Integer> wordCount = new ConcurrentHashMap<>();
        String[] words = {"java", "thread", "lock", "atomic", "queue"};

        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            final int id = t + 1;
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    String word = words[i % words.length];
                    // merge() is atomic in ConcurrentHashMap
                    wordCount.merge(word, 1, Integer::sum);
                }
            }, "MapWriter-" + id);
            threads[t].start();
        }
        for (Thread t : threads) t.join();

        int total = 0;
        for (Map.Entry<String, Integer> e : wordCount.entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue());
            total += e.getValue();
        }
        System.out.println("Total updates: " + total + " (expected 4000)");
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}