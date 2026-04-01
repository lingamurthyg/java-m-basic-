// =============================================================================
// RULE ID   : cr-java-0117
// RULE NAME : Missing Graceful Shutdown Hooks
// CATEGORY  : Runtime
// DESCRIPTION: Application lacks proper shutdown hooks to handle SIGTERM signals
//              sent by container orchestrators during scaling, updates, or restarts.
//              Without graceful shutdown handling, applications may lose in-flight
//              requests, corrupt data, or fail to release resources properly during
//              container lifecycle events.
// =============================================================================
package com.legacy.Runtime;

import java.sql.*;
import java.util.concurrent.*;
import java.io.*;

public class MissingGracefulShutdown {

    private static Connection dbConnection;
    private static ExecutorService workerPool;
    private static PrintWriter auditWriter;
    private static volatile boolean running = true;

    // VIOLATION cr-java-0117: Application starts resources with no shutdown hook registered
    public static void startApplication() throws Exception {
        // VIOLATION cr-java-0117: No Runtime.addShutdownHook() registered anywhere
        // Kubernetes sends SIGTERM → JVM terminates → resources abandoned mid-operation

        dbConnection = DriverManager.getConnection(
                "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS", "app", "pass");

        workerPool = Executors.newFixedThreadPool(20);

        auditWriter = new PrintWriter(new FileWriter("/var/log/legacyapp/audit.log", true));

        System.out.println("Application started — no SIGTERM handler registered.");
        processingLoop();
    }

    // VIOLATION cr-java-0117: Infinite processing loop with no cooperative cancellation
    private static void processingLoop() {
        while (running) { // VIOLATION cr-java-0117: no CancellationToken/interrupted() check on SIGTERM
            try {
                processNextBatch();
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                // VIOLATION cr-java-0117: InterruptedException swallowed — shutdown signal ignored
                System.out.println("Interrupted, but continuing anyway...");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void processNextBatch() throws SQLException {
        // Simulated batch work — in-flight transactions lost on SIGTERM
        Statement stmt = dbConnection.createStatement();
        stmt.executeUpdate("UPDATE ORDERS SET STATUS='PROCESSING' WHERE STATUS='PENDING'");
        stmt.close();
    }

    // VIOLATION cr-java-0117: Cleanup method exists but is never hooked to JVM shutdown
    public static void cleanup() {
        running = false;
        try {
            if (workerPool != null) {
                workerPool.shutdown();
                // VIOLATION cr-java-0117: awaitTermination never called — in-flight tasks dropped
            }
            if (dbConnection != null && !dbConnection.isClosed()) dbConnection.close();
            if (auditWriter != null) { auditWriter.flush(); auditWriter.close(); }
            System.out.println("Cleanup done — but this is never called on container SIGTERM.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // VIOLATION cr-java-0117: HTTP server with no drain period before shutdown
    public static void startHttpServer(int port) throws IOException {
        java.net.ServerSocket server = new java.net.ServerSocket(port);
        System.out.println("HTTP server on port " + port +
                " — no graceful drain on SIGTERM, active requests dropped.");
        // VIOLATION cr-java-0117: No shutdown hook to stop accepting and drain requests
        while (true) {
            java.net.Socket client = server.accept();
            new Thread(() -> {
                try {
                    Thread.sleep(2000); // simulated request processing
                    client.close();
                } catch (Exception e) { /* swallowed */ }
            }).start();
        }
    }

    // VIOLATION cr-java-0117: Main method with no signal handling
    public static void main(String[] args) throws Exception {
        // VIOLATION cr-java-0117: No Runtime.getRuntime().addShutdownHook(...)
        // VIOLATION cr-java-0117: No signal(SIGTERM) handler via sun.misc.Signal
        // VIOLATION cr-java-0117: No Spring SmartLifecycle / @PreDestroy / contextDestroyed
        startApplication();
    }
}
