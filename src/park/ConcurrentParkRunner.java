package park;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * ConcurrentParkRunner - runs several attractions at the same time (Part 8,
 * Module 6) instead of one after another.
 *
 * Work is handed to a pool of worker threads rather than creating a Thread per
 * attraction by hand. {@code invokeAll} blocks until every attraction task has
 * finished, after which the park-wide total can be reported safely. The shared
 * park-wide tally lives in an {@link java.util.concurrent.atomic.AtomicLong} and
 * the distinct-visitor set is a concurrent set, so concurrent updates cannot
 * corrupt the shared count.
 *
 * @author ywang225
 * @version 1.0
 */
public class ConcurrentParkRunner {

    /**
     * Runs the given attractions concurrently, each for the requested number of
     * cycles, and updates the park-wide tally as visitors are served.
     *
     * @param park        the park whose tally is updated
     * @param attractions attractions to run at the same time
     * @param cyclesEach  cycles each attraction should perform
     * @return the final park-wide total of visitors served
     */
    public long runConcurrently(Park park, List<Attraction> attractions, int cyclesEach) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(2, attractions.size()));
        List<Callable<Integer>> tasks = new ArrayList<>();

        for (Attraction attraction : attractions) {
            tasks.add(() -> {
                int servedByThisAttraction = 0;
                for (int cycle = 0; cycle < cyclesEach; cycle++) {
                    List<Visitor> served = attraction.runCycle();
                    for (Visitor v : served) {
                        park.noteServed(v);
                        servedByThisAttraction++;
                    }
                    // Small pause so the attractions visibly overlap rather than
                    // one finishing completely before the next starts.
                    Thread.sleep(50);
                }
                return servedByThisAttraction;
            });
        }

        try {
            // invokeAll waits until every task has completed.
            List<Future<Integer>> futures = pool.invokeAll(tasks);
            for (Future<Integer> future : futures) {
                future.get(); // surface any failure that occurred inside a task
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  [Concurrency] Waiting was interrupted: " + e.getMessage());
        } catch (ExecutionException e) {
            System.out.println("  [Concurrency] A task failed: " + e.getMessage());
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                }
            } catch (InterruptedException e) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        return park.getTotalServed();
    }
}
