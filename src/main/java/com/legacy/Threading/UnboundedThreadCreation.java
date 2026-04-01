// =============================================================================
// RULE ID   : cr-java-0081
// RULE NAME : Unbounded Thread Creation
// CATEGORY  : Threading
// DESCRIPTION: Application creates threads without limits or proper resource
//              management, potentially leading to resource exhaustion. In cloud
//              environments with shared resources and container memory limits,
//              unbounded thread creation can cause out-of-memory errors and
//              container termination.
// =============================================================================
package com.legacy.Threading;

import java.util.*;

public class UnboundedThreadCreation {

    // VIOLATION cr-java-0081: New thread per incoming request — no pool, no limit
    public void handleRequests(List<String> requests) {
        for (String request : requests) {
            // VIOLATION cr-java-0081: Thread.start() for each item — unbounded creation
            Thread t = new Thread(() -> processRequest(request));
            t.start();
        }
        System.out.println("Started " + requests.size() + " threads — no upper bound.");
    }

    // VIOLATION cr-java-0081: New Thread per order — burst load causes OOM in containers
    public void processOrderBatch(List<Integer> orderIds) {
        List<Thread> threads = new ArrayList<>();
        for (int orderId : orderIds) {
            // VIOLATION cr-java-0081: One thread per order — thousands of concurrent threads possible
            Thread worker = new Thread(() -> {
                System.out.println("Processing order: " + orderId);
            });
            worker.setName("order-processor-" + orderId);
            worker.start();
            threads.add(worker);
        }
        // VIOLATION cr-java-0081: Joining all threads without timeout — can block indefinitely
        for (Thread t : threads) {
            try { t.join(); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }

    // VIOLATION cr-java-0081: Daemon thread spawned per user session — no cleanup
    public void startSessionMonitor(String sessionId) {
        // VIOLATION cr-java-0081: New daemon thread per session — unbounded as sessions grow
        Thread monitor = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60_000);
                    System.out.println("Monitoring session: " + sessionId);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        monitor.setDaemon(true);
        monitor.start(); // VIOLATION cr-java-0081: leaked thread — never cancelled explicitly
    }

    // VIOLATION cr-java-0081: Spawning thread inside a loop without rate limiting
    public void importData(List<String> dataLines) {
        for (String line : dataLines) {
            // VIOLATION cr-java-0081: No semaphore or rate limiter — can exhaust thread pool
            new Thread(() -> persistLine(line)).start();
        }
    }

    private void processRequest(String req) { System.out.println("Handling: " + req); }
    private void persistLine(String line)   { System.out.println("Persisting: " + line); }
}
