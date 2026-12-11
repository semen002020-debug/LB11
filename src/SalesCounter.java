import java.util.concurrent.atomic.AtomicInteger;

public class SalesCounter {
    private int sold;
    private final AtomicInteger atomicSold = new AtomicInteger();

    public void sellUnsafe() {
        // sold++ читает старое число, прибавляет 1 и записывает результат.
        // Два потока могут прочитать одно число и записать одинаковый результат.
        sold++;
    }

    public synchronized void sellSynchronized() {
        // Пока один поток выполняет этот метод, остальные ждут освобождения объекта.
        sold++;
    }

    public void sellAtomic() {
        // AtomicInteger выполняет всё прибавление как одну неделимую операцию.
        atomicSold.incrementAndGet();
    }

    public int getSold() {
        return sold;
    }

    public int getAtomicSold() {
        return atomicSold.get();
    }
}
