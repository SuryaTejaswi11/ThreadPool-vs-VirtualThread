import java.util.concurrent.*;
import java.time.Duration;
import java.time.Instant;

public class threadPoolComparison {

    public static void main(String[] args) throws Exception {
        int taskCount = 1000;

        // Simple task simulate IO/blocking work with 10ms sleep
        Runnable task = () -> {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        // ------------------------------
        // Run tasks on Virtual Threads
        // ------------------------------
        Instant startVirtual = Instant.now();
        try (ExecutorService virtualExecutor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            for (int i = 0; i < taskCount; i++) {
                virtualExecutor.submit(task);
            }
        }
        // try-with-resources ensures shutdown & wait for completion
        Instant endVirtual = Instant.now();
        long virtualMs =
                Duration.between(startVirtual, endVirtual).toMillis();
        System.out.println("Virtual Threads time: " + virtualMs + " ms");

        // ----------------------------------------------------
        // Run tasks using CompletableFuture + Fixed Thread Pool
        // ----------------------------------------------------
        Instant startFixed = Instant.now();
        ExecutorService fixedPool =
                Executors.newFixedThreadPool(10); // 10 OS threads

        CompletableFuture<?>[] futures =
                new CompletableFuture[taskCount];

        for (int i = 0; i < taskCount; i++) {
            futures[i] =
                    CompletableFuture.runAsync(task, fixedPool);
        }

        CompletableFuture.allOf(futures).join(); // wait for all tasks
        fixedPool.shutdown();

        Instant endFixed = Instant.now();
        long fixedMs =
                Duration.between(startFixed, endFixed).toMillis();
        System.out.println("Fixed Thread Pool time: " + fixedMs + " ms");

        // Summary
        System.out.println("\nSummary:");
        System.out.println(" Tasks: " + taskCount);
        System.out.println(" Virtual threads: " + virtualMs + " ms");
        System.out.println(" Fixed pool (10 threads): " + fixedMs +"ms");
}
}
