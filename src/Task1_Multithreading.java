/**
 * Lab Task 1: Introduction to Multithreading
 * Thread 1 (Runnable)        -> prints numbers 1..10
 * Thread 2 (extends Thread)  -> prints squares of 1..10
 */
public class Task1_Multithreading {

    // Way 1: implementing the Runnable interface
    static class NumberPrinter implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[Numbers] " + i);
                pause();
            }
        }
    }

    // Way 2: extending the Thread class
    static class SquarePrinter extends Thread {
        public SquarePrinter() {
            super("SquareThread");
        }

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[Squares] " + i + "^2 = " + (i * i));
                pause();
            }
        }
    }

    // Small random delay so the interleaving of the two threads is visible
    private static void pause() {
        try {
            Thread.sleep((long) (Math.random() * 100));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread numberThread = new Thread(new NumberPrinter(), "NumberThread");
        Thread squareThread = new SquarePrinter();

        numberThread.start();
        squareThread.start();

        // Wait for both threads to finish
        numberThread.join();
        squareThread.join();

        System.out.println("Both threads finished.");
    }
}