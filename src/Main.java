import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("Задание 1. Печать из потоков");
            printFromThreads(5, 5);

            System.out.println("\nЗадание 2. Счётчик продаж");
            showSalesResults();

            System.out.println("\nЗадание 3. Подсчёт простых чисел");
            showPrimeResults();
        } catch (InterruptedException e) {
            // Если ожидание прервали, возвращаем признак прерывания главному потоку.
            Thread.currentThread().interrupt();
            System.out.println("Ожидание потоков прервано.");
        } catch (ExecutionException e) {
            System.out.println("Ошибка в задаче пула: " + e.getCause());
        }
    }

    private static void printFromThreads(int printersCount, int linesPerPrinter) throws InterruptedException {
        List<Thread> printers = new ArrayList<>();

        for (int i = 0; i < printersCount; i++) {
            Thread printer = new Thread(() -> printLines(linesPerPrinter), "printer-" + i);
            printers.add(printer);
            printer.start(); // start запускает работу в новом потоке.
        }

        // Все потоки уже запущены. Теперь ждём, пока каждый закончит печать.
        for (Thread printer : printers) {
            printer.join();
        }
    }

    private static void printLines(int linesCount) {
        String threadName = Thread.currentThread().getName();
        for (int line = 1; line <= linesCount; line++) {
            System.out.println("pharmacy#" + threadName + "#" + line);
            try {
                // Короткая пауза даёт другим потокам время напечатать свои строки.
                Thread.sleep(2);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static void showSalesResults() throws InterruptedException {
        int threadsCount = 4;
        int salesPerThread = 100_000;
        int expected = threadsCount * salesPerThread;
        SalesSimulation simulation = new SalesSimulation();

        int unsafe = simulation.countUnsafe(threadsCount, salesPerThread);
        // Гонка зависит от порядка работы потоков. Если результат совпал, пробуем ещё раз.
        for (int attempt = 2; attempt <= 5 && unsafe == expected; attempt++) {
            unsafe = simulation.countUnsafe(threadsCount, salesPerThread);
        }
        int synchronizedResult = simulation.countSynchronized(threadsCount, salesPerThread);
        int atomicResult = simulation.countAtomic(threadsCount, salesPerThread);

        System.out.println("Ожидаемое число продаж: " + expected);
        System.out.println("Без синхронизации: " + unsafe);
        System.out.println("С synchronized: " + synchronizedResult);
        System.out.println("С AtomicInteger: " + atomicResult);
        if (unsafe != expected) {
            System.out.println("Потеряно обновлений: " + (expected - unsafe));
        } else {
            System.out.println("В этом запуске значение без синхронизации совпало с эталоном.");
        }
    }

    private static void showPrimeResults() throws InterruptedException, ExecutionException {
        int limit = 80_000;
        int segmentsCount = 8;
        int poolSize = 8;
        PrimeCounter counter = new PrimeCounter();

        int parallel = counter.countInParallel(limit, segmentsCount, poolSize);
        // После возврата из countInParallel пул уже закрыт.
        System.out.println("Пул потоков завершил работу.");
        int sequential = counter.countPrimes(1, limit);

        System.out.println("Простых чисел от 1 до " + limit + " в пуле: " + parallel);
        System.out.println("Однопоточный подсчёт: " + sequential);
        System.out.println("Результаты совпали: " + (parallel == sequential ? "да" : "нет"));
    }
}
