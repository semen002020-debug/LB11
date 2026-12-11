import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PharmacyTest {
    @Test
    void synchronizedCounterCountsAllSales() throws InterruptedException {
        assertEquals(400_000, new SalesSimulation().countSynchronized(4, 100_000));
    }

    @Test
    void atomicCounterCountsAllSales() throws InterruptedException {
        assertEquals(400_000, new SalesSimulation().countAtomic(4, 100_000));
    }

    @Test
    void countsPrimesInRange() {
        PrimeCounter counter = new PrimeCounter();
        // 1 не простое число. В диапазоне до 10 есть только 2, 3, 5 и 7.
        assertEquals(4, counter.countPrimes(1, 10));
        assertEquals(0, counter.countPrimes(14, 16));
    }

    @Test
    void parallelCountMatchesSequentialCount() throws Exception {
        PrimeCounter counter = new PrimeCounter();

        assertEquals(counter.countPrimes(1, 80_000), counter.countInParallel(80_000, 8, 8));
    }

    @Test
    void includesEndOfRangeWhenSegmentsHaveDifferentLengths() throws Exception {
        // 103 делится на отрезки разной длины. Последнее число 103 — простое.
        assertEquals(27, new PrimeCounter().countInParallel(103, 8, 8));
    }
}
