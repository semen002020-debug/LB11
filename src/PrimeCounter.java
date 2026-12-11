import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PrimeCounter {
    public int countPrimes(int from, int to) {
        int count = 0;
        for (int number = from; number <= to; number++) {
            if (isPrime(number)) {
                count++;
            }
        }
        return count;
    }

    private boolean isPrime(int number) {
        if (number < 2) {
            return false;
        }

        // Достаточно искать делитель до корня: в паре множителей один всегда не больше корня.
        for (int divisor = 2; (long) divisor * divisor <= number; divisor++) {
            if (number % divisor == 0) {
                return false;
            }
        }
        return true;
    }

    public int countInParallel(int limit, int segmentsCount, int poolSize)
            throws InterruptedException, ExecutionException {
        // В Java 25 try с ресурсом закрывает пул и дожидается завершения его потоков.
        try (ExecutorService pool = Executors.newFixedThreadPool(poolSize)) {
            List<Future<Integer>> results = new ArrayList<>();

            for (int i = 0; i < segmentsCount; i++) {
                // Соседние отрезки стыкуются. Например, первый [1; 10000], второй [10001; 20000].
                int from = i * limit / segmentsCount + 1;
                int to = (i + 1) * limit / segmentsCount;
                // Callable возвращает количество простых чисел на своём отрезке.
                Callable<Integer> task = () -> countPrimes(from, to);
                results.add(pool.submit(task));
            }

            // Все задачи уже в пуле. get ждёт результат конкретной задачи и возвращает его.
            int total = 0;
            for (Future<Integer> result : results) {
                total += result.get();
            }
            return total;
        }
    }
}
