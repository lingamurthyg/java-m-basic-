// =============================================================================
// RULE ID   : cr-java-0082
// RULE NAME : Custom Thread Pools
// CATEGORY  : Threading
// DESCRIPTION: Application implements custom thread pool configurations with
//              hard-coded sizes that don't adapt to cloud resource availability.
//              This prevents optimal resource utilization in cloud environments
//              where compute resources may vary dynamically.
// =============================================================================
package com.legacy.Threading;

import java.util.concurrent.*;

public class CustomThreadPools {

    // VIOLATION cr-java-0082: Fixed thread pool with hard-coded size — tuned for on-prem server
    private static final ExecutorService REQUEST_POOL =
            Executors.newFixedThreadPool(200); // VIOLATION cr-java-0082: 200 threads hard-coded

    // VIOLATION cr-java-0082: ThreadPoolExecutor with hard-coded core/max — not cloud-adaptive
    private static final ThreadPoolExecutor ORDER_PROCESSOR = new ThreadPoolExecutor(
            50,                          // VIOLATION cr-java-0082: core pool size — hard-coded
            200,                         // VIOLATION cr-java-0082: max pool size — hard-coded
            60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(500), // VIOLATION cr-java-0082: bounded queue size hard-coded
            Executors.defaultThreadFactory(),
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    // VIOLATION cr-java-0082: Scheduled pool with hard-coded thread count
    private static final ScheduledExecutorService SCHEDULER =
            Executors.newScheduledThreadPool(10); // VIOLATION cr-java-0082: 10 threads — not adaptive

    // VIOLATION cr-java-0082: Cached thread pool with hard-coded timeout
    private static final ExecutorService BATCH_POOL =
            Executors.newCachedThreadPool(); // VIOLATION cr-java-0082: unbounded cached pool

    public void submitRequest(Runnable task) {
        // VIOLATION cr-java-0082: Submitting to pool sized for specific server spec
        REQUEST_POOL.submit(task);
    }

    public void processOrder(Runnable orderTask) {
        ORDER_PROCESSOR.execute(orderTask);
    }

    // VIOLATION cr-java-0082: Manually setting thread pool parameters at runtime
    public void reconfigurePool(int newCoreSize, int newMaxSize) {
        // VIOLATION cr-java-0082: Runtime reconfiguration still uses hard-coded values
        ORDER_PROCESSOR.setCorePoolSize(newCoreSize);
        ORDER_PROCESSOR.setMaximumPoolSize(newMaxSize);
        System.out.println("Pool reconfigured: core=" + newCoreSize + ", max=" + newMaxSize);
    }

    // VIOLATION cr-java-0082: Single-thread executor — serialises work, not scalable in cloud
    private static final ExecutorService REPORT_EXECUTOR =
            Executors.newSingleThreadExecutor(); // VIOLATION cr-java-0082: single thread — bottleneck

    public void scheduleHealthCheck() {
        // VIOLATION cr-java-0082: Fixed schedule with hard-coded thread count of 10
        SCHEDULER.scheduleAtFixedRate(
                () -> System.out.println("Health check"),
                0, 30, TimeUnit.SECONDS);
    }

    public void logPoolStats() {
        System.out.println("Active threads: " + ORDER_PROCESSOR.getActiveCount());
        System.out.println("Pool size: " + ORDER_PROCESSOR.getPoolSize());
        System.out.println("Queue size: " + ORDER_PROCESSOR.getQueue().size());
    }
}
