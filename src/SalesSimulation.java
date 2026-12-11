import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class SalesSimulation {
    public int countUnsafe(int threadsCount, int salesPerThread) throws InterruptedException {
        SalesCounter counter = new SalesCounter();
        runWorkers(threadsCount, salesPerThread, counter::sellUnsafe);
        return counter.getSold();
    }

    public int countSynchronized(int threadsCount, int salesPerThread) throws InterruptedException {
        SalesCounter counter = new SalesCounter();
        runWorkers(threadsCount, salesPerThread, counter::sellSynchronized);
        return counter.getSold();
    }

    public int countAtomic(int threadsCount, int salesPerThread) throws InterruptedException {
        SalesCounter counter = new SalesCounter();
        runWorkers(threadsCount, salesPerThread, counter::sellAtomic);
        return counter.getAtomicSold();
    }

    private void runWorkers(int threadsCount, int salesPerThread, Runnable sell) throws InterruptedException {
        // Каждый поток ждёт сигнала к началу продаж. У всех один общий счётчик.
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Thread> workers = new ArrayList<>();

        for (int i = 0; i < threadsCount; i++) {
            Thread worker = new Thread(() -> {
                try {
                    startSignal.await();
                    for (int sale = 0; sale < salesPerThread; sale++) {
                        sell.run(); // Вызываем один из трёх способов увеличить счётчик.
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "seller-" + i);
            workers.add(worker);
            worker.start();
        }

        startSignal.countDown(); // После этого все работники могут начать продажи.
        for (Thread worker : workers) {
            worker.join(); // Число продаж читаем после завершения всех работников.
        }
    }
}
