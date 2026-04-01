// =============================================================================
// RULE ID   : cr-java-0073
// RULE NAME : Direct JDBC Connections
// CATEGORY  : Database
// DESCRIPTION: Application manages database connections directly through raw JDBC
//              without using connection pooling frameworks or cloud-managed connection
//              services. This prevents efficient resource utilization, proper connection
//              lifecycle management, and integration with cloud database pooling.
// =============================================================================
package com.legacy.Database;

import java.sql.*;

public class DirectJdbcConnections {

    // VIOLATION cr-java-0073: Hard-coded JDBC URL used with DriverManager directly
    private static final String JDBC_URL  = "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS";
    private static final String JDBC_USER = "app_user";
    private static final String JDBC_PASS = "P@ss!2024";

    // VIOLATION cr-java-0073: DriverManager.getConnection — no pooling, no cloud integration
    public void fetchOrderById(int orderId) throws SQLException {
        Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
        // VIOLATION cr-java-0073: Connection not in try-with-resources — potential leak
        PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM ORDERS WHERE ORDER_ID = ?");
        ps.setInt(1, orderId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            System.out.println("Order: " + rs.getString("ORDER_STATUS"));
        }
        rs.close(); ps.close(); conn.close(); // VIOLATION cr-java-0073: manual cleanup, no pool
    }

    // VIOLATION cr-java-0073: Class.forName driver registration — legacy JDBC pattern
    public Connection getLegacyConnection() throws Exception {
        Class.forName("oracle.jdbc.OracleDriver"); // VIOLATION cr-java-0073: legacy driver loading
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
    }

    // VIOLATION cr-java-0073: New connection per method — no reuse, no pool
    public int countOrders() throws SQLException {
        // VIOLATION cr-java-0073: Opens a fresh connection for a single count query
        Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM ORDERS");
        int count = rs.next() ? rs.getInt(1) : 0;
        rs.close(); stmt.close(); conn.close();
        return count;
    }

    // VIOLATION cr-java-0073: Manual transaction management on raw JDBC connection
    public void insertOrderWithManualTransaction(String orderData) throws SQLException {
        Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
        conn.setAutoCommit(false); // VIOLATION cr-java-0073: manual transaction on direct connection
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO ORDERS (DATA) VALUES (?)");
            ps.setString(1, orderData);
            ps.executeUpdate();
            conn.commit();
            ps.close();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.close();
        }
    }
}
