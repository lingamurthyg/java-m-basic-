// =============================================================================
// RULE ID   : cr-java-0099
// RULE NAME : Synchronous Blocking Operations
// CATEGORY  : Memory
// DESCRIPTION: Application performs synchronous blocking I/O operations for network
//              calls, database queries, or file operations without using asynchronous
//              patterns. This reduces application throughput and prevents efficient
//              resource utilization in cloud environments where high concurrency
//              is essential.
// =============================================================================
package com.legacy.Memory;

import java.io.*;
import java.net.*;
import java.sql.*;

public class SynchronousBlockingOperations {

    // VIOLATION cr-java-0099: Synchronous HTTP GET — blocks calling thread
    public String fetchUserProfile(String userId) throws IOException {
        URL url = new URL("https://api.internal.corp/users/" + userId);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        // VIOLATION cr-java-0099: getInputStream() blocks until full response received
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    // VIOLATION cr-java-0099: Blocking database call without async pattern
    public String getOrderDetails(int orderId) throws SQLException {
        // VIOLATION cr-java-0099: Blocking JDBC call on request thread
        try (Connection conn = DriverManager.getConnection(
                     "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS", "app", "pass");
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DATA FROM ORDERS WHERE ID = ?")) {
            ps.setInt(1, orderId);
            // VIOLATION cr-java-0099: executeQuery blocks thread until DB responds
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("DATA") : null;
        }
    }

    // VIOLATION cr-java-0099: Blocking file read on request-handling thread
    public byte[] readReportBlocking(String reportPath) throws IOException {
        // VIOLATION cr-java-0099: readAllBytes is fully blocking — thread consumed during I/O
        return java.nio.file.Files.readAllBytes(
                java.nio.file.Paths.get(reportPath));
    }

    // VIOLATION cr-java-0099: Sequential blocking HTTP calls to multiple services
    public String aggregateServiceData(String orderId) throws IOException {
        // VIOLATION cr-java-0099: Three sequential blocking calls — each waits for previous
        String order     = fetchUserProfile("order-svc/orders/" + orderId);    // blocks
        String inventory = fetchUserProfile("inventory-svc/stock/" + orderId); // blocks
        String payment   = fetchUserProfile("payment-svc/status/" + orderId);  // blocks
        return order + "|" + inventory + "|" + payment;
    }

    // VIOLATION cr-java-0099: Synchronized method compounds blocking — holds lock during I/O
    public synchronized String getCachedOrFetch(String key) throws IOException {
        // VIOLATION cr-java-0099: synchronized + blocking network call — all threads serialised
        return fetchUserProfile(key);
    }

    // VIOLATION cr-java-0099: Thread.sleep used as polling instead of event-driven pattern
    public String pollForResult(String jobId) throws Exception {
        String result = null;
        // VIOLATION cr-java-0099: Busy-wait polling blocks thread for up to 60 seconds
        for (int i = 0; i < 60 && result == null; i++) {
            result = fetchUserProfile("jobs/" + jobId + "/status");
            if ("PENDING".equals(result)) {
                Thread.sleep(1000); // VIOLATION cr-java-0099: blocking sleep on request thread
                result = null;
            }
        }
        return result;
    }
}
