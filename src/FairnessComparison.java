import java.util.concurrent.locks.ReentrantLock;

public class FairnessComparison {
    public static void testFairness(boolean fair) throws InterruptedException {
        System.out.println("\n" + (fair ? "FAIR" : "NON-FAIR") + " режим:");
        System.out.println("=".repeat(50));

        ReentrantLock lock = new ReentrantLock(fair);

        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            final int id = i;
            threads[i] = new Thread(() -> {
                for (int k = 0; k < 3; k++) {
                    lock.lock();
                    try {
                        System.out.printf("%s получил блокировку (итерация %d)%n", Thread.currentThread().getName(), k);
                        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    } finally {
                        lock.unlock();
                    }
                    // Маленькая пауза, чтобы дать шанс другим потокам запросить lock
                    try { Thread.sleep(10 + (int)(Math.random() * 40)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            }, "Worker-" + i);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
    }

    public static void main(String[] args) throws InterruptedException {
        testFairness(false);
        Thread.sleep(1000);
        testFairness(true);
    }
}
