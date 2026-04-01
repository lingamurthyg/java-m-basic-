// =============================================================================
// RULE ID   : cr-java-0097
// RULE NAME : Missing Connection Timeouts
// CATEGORY  : Networking
// DESCRIPTION: Application creates network connections (HTTP, database, service calls)
//              without proper timeout configurations. In cloud environments with
//              variable network latency and potential service failures, missing
//              timeouts cause connections to hang indefinitely, exhausting connection
//              pools and degrading performance.
// =============================================================================
package com.legacy.Networking;

import java.io.*;
import java.net.*;
import java.sql.*;

public class MissingConnectionTimeouts {

    // VIOLATION cr-java-0097: HttpURLConnection with no connect or read timeout
    public String callExternalService(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        // VIOLATION cr-java-0097: No setConnectTimeout() — hangs indefinitely on network failure
        // VIOLATION cr-java-0097: No setReadTimeout() — hangs indefinitely if server stalls
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    // VIOLATION cr-java-0097: Socket with no timeout set
    public String readFromLegacySystem(String host, int port) throws IOException {
        // VIOLATION cr-java-0097: No setSoTimeout() — socket read blocks forever
        Socket socket = new Socket(host, port);
        // VIOLATION cr-java-0097: No connect timeout on Socket constructor variant
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
        String response = reader.readLine();
        socket.close();
        return response;
    }

    // VIOLATION cr-java-0097: JDBC connection without login or socket timeout
    public Connection getDatabaseConnection() throws SQLException {
        // VIOLATION cr-java-0097: No loginTimeout set — hangs if DB is unreachable
        return DriverManager.getConnection(
                "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS",
                "app_user", "P@ss!");
    }

    // VIOLATION cr-java-0097: No query timeout on Statement
    public ResultSet executeSlowQuery(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        // VIOLATION cr-java-0097: No stmt.setQueryTimeout() — long-running query blocks thread
        return stmt.executeQuery(
                "SELECT * FROM ORDERS o JOIN ORDER_ITEMS i ON o.ID = i.ORDER_ID");
    }

    // VIOLATION cr-java-0097: URL.openStream with no timeout — hangs on slow external resource
    public byte[] downloadResource(String resourceUrl) throws IOException {
        URL url = new URL(resourceUrl);
        // VIOLATION cr-java-0097: openStream uses default timeouts (infinite) — hangs in cloud
        try (InputStream is = url.openStream()) {
            return is.readAllBytes();
        }
    }

    // VIOLATION cr-java-0097: DatagramSocket with no timeout for UDP receive
    public byte[] receiveUdpResponse(int port) throws IOException {
        DatagramSocket socket = new DatagramSocket(port);
        // VIOLATION cr-java-0097: No socket.setSoTimeout() — UDP receive blocks forever
        byte[] buf = new byte[4096];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        socket.receive(packet);
        socket.close();
        return packet.getData();
    }
}
