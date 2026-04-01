// =============================================================================
// RULE ID   : cr-java-0098
// RULE NAME : Resource Leaks
// CATEGORY  : Memory
// DESCRIPTION: Application fails to properly close resources like database
//              connections, file handles, network sockets, or input streams.
//              In cloud containers with strict resource limits, unclosed resources
//              accumulate and eventually exhaust available system resources,
//              causing application failures.
// =============================================================================
package com.legacy.Memory;

import java.io.*;
import java.net.*;
import java.sql.*;

public class ResourceLeaks {

    // VIOLATION cr-java-0098: Connection opened but never closed on exception path
    public String queryOrderStatus(int orderId) throws SQLException {
        Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS", "app", "pass");
        // VIOLATION cr-java-0098: No try-with-resources — conn leaks if query throws
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(
                "SELECT STATUS FROM ORDERS WHERE ID = " + orderId);
        String status = rs.next() ? rs.getString("STATUS") : null;
        // VIOLATION cr-java-0098: rs, stmt, conn all closed manually — exception skips close()
        rs.close();
        stmt.close();
        conn.close();
        return status;
    }

    // VIOLATION cr-java-0098: FileInputStream opened but never closed
    public byte[] readConfigFile(String path) throws IOException {
        FileInputStream fis = new FileInputStream(path);
        // VIOLATION cr-java-0098: No try-with-resources — file handle leaks on exception
        byte[] data = fis.readAllBytes();
        fis.close();
        return data;
    }

    // VIOLATION cr-java-0098: Socket opened without try-with-resources
    public String callLegacyService(String host, int port, String request) throws IOException {
        Socket socket = new Socket(host, port);
        // VIOLATION cr-java-0098: Socket leaks if exception thrown during IO
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
        out.println(request);
        String response = in.readLine();
        socket.close(); // VIOLATION cr-java-0098: skipped if exception occurs above
        return response;
    }

    // VIOLATION cr-java-0098: PreparedStatement opened inside loop, never closed
    public void bulkInsert(Connection conn, List<String> items) throws SQLException {
        for (String item : items) {
            // VIOLATION cr-java-0098: New PreparedStatement per iteration, never closed
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO ITEMS (DATA) VALUES (?)");
            ps.setString(1, item);
            ps.executeUpdate();
            // VIOLATION cr-java-0098: ps.close() missing — statement handle leaks each iteration
        }
    }

    // VIOLATION cr-java-0098: InputStream from URL not closed on error path
    public String fetchExternalContent(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        InputStream is = url.openStream(); // VIOLATION cr-java-0098: not in try-with-resources
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        is.close(); // VIOLATION cr-java-0098: skipped if readLine() throws
        return sb.toString();
    }

    private List<String> items = new java.util.ArrayList<>();
}
