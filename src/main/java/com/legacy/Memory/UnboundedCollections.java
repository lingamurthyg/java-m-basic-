// =============================================================================
// RULE ID   : cr-java-0096
// RULE NAME : Unbounded Collections
// CATEGORY  : Memory
// DESCRIPTION: Application uses collections (Lists, Maps, Sets) without size limits
//              or proper bounds checking, allowing unlimited growth that can consume
//              all available memory. In cloud containers with memory limits, this
//              causes out-of-memory errors and container termination.
// =============================================================================
package com.legacy.Memory;

import java.util.*;
import java.util.concurrent.*;

public class UnboundedCollections {

    // VIOLATION cr-java-0096: Unbounded static List accumulating events — grows forever
    private static final List<Map<String, Object>> auditEventLog = new ArrayList<>();

    // VIOLATION cr-java-0096: Unbounded ConcurrentHashMap as session store
    private static final ConcurrentHashMap<String, Object> sessionStore =
            new ConcurrentHashMap<>();

    // VIOLATION cr-java-0096: Unbounded queue for processing backlog
    private static final Queue<String> processingQueue = new LinkedList<>();

    // VIOLATION cr-java-0096: Adding to unbounded list with no eviction
    public void recordAuditEvent(String userId, String action) {
        Map<String, Object> event = new HashMap<>();
        event.put("user",      userId);
        event.put("action",    action);
        event.put("timestamp", System.currentTimeMillis());
        // VIOLATION cr-java-0096: No size check before add — OOM when audit volume is high
        auditEventLog.add(event);
    }

    // VIOLATION cr-java-0096: Loading entire database result set into memory
    public List<Map<String, Object>> loadAllOrders(java.sql.Connection conn)
            throws java.sql.SQLException {
        List<Map<String, Object>> allOrders = new ArrayList<>();
        java.sql.Statement stmt = conn.createStatement();
        java.sql.ResultSet rs = stmt.executeQuery("SELECT * FROM ORDERS");
        // VIOLATION cr-java-0096: No LIMIT clause, no streaming — full table loaded into list
        while (rs.next()) {
            Map<String, Object> row = new HashMap<>();
            row.put("id",     rs.getInt("ORDER_ID"));
            row.put("status", rs.getString("STATUS"));
            allOrders.add(row);
        }
        return allOrders; // potentially millions of rows in memory
    }

    // VIOLATION cr-java-0096: Accumulating metrics in unbounded map
    public void recordMetric(String key, long value) {
        // VIOLATION cr-java-0096: Map grows as unique metric keys increase — no eviction
        sessionStore.put(key + "_" + System.currentTimeMillis(), value);
    }

    // VIOLATION cr-java-0096: Enqueuing work items with no back-pressure
    public void enqueueWork(String item) {
        // VIOLATION cr-java-0096: LinkedList queue has no capacity limit — OOM under burst load
        processingQueue.offer(item);
        System.out.println("Queue depth: " + processingQueue.size());
    }

    // VIOLATION cr-java-0096: Concatenating strings into ever-growing StringBuilder
    public String buildLargeReport(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            // VIOLATION cr-java-0096: No maximum report size check — sb grows without bound
            sb.append(item).append("\n");
        }
        return sb.toString();
    }
}
