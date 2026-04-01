// =============================================================================
// RULE ID   : cr-java-0069
// RULE NAME : Hard-coded Database Credentials
// CATEGORY  : Configuration
// DESCRIPTION: Application contains database connection strings, usernames, or
//              passwords directly embedded in source code or compiled binaries.
//              This creates security vulnerabilities, prevents environment-specific
//              configuration, and violates security best practices for cloud.
// =============================================================================
package com.legacy.Configuration;

import java.sql.*;

public class HardCodedDatabaseCredentials {

    // VIOLATION cr-java-0069: JDBC URL with host, port, and DB name hard-coded
    private static final String DB_URL  = "jdbc:oracle:thin:@prod-db.corp.internal:1521:ORDERSDB";

    // VIOLATION cr-java-0069: Credentials embedded as source code constants
    private static final String DB_USER = "app_user";
    private static final String DB_PASS = "P@ssw0rd#2024!";

    // VIOLATION cr-java-0069: Secondary read replica also hard-coded
    private static final String READ_URL  = "jdbc:mysql://readonly.corp.internal:3306/orders?useSSL=false";
    private static final String READ_USER = "readonly_svc";
    private static final String READ_PASS = "readonly_secret_123";

    public Connection getConnection() throws SQLException {
        // VIOLATION cr-java-0069: DriverManager.getConnection using hard-coded creds
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public Connection getReadConnection() throws SQLException {
        // VIOLATION cr-java-0069: Second hard-coded credential pair
        return DriverManager.getConnection(READ_URL, READ_USER, READ_PASS);
    }

    public void initializeDataSource() {
        // VIOLATION cr-java-0069: Properties object built with inline credential literals
        java.util.Properties props = new java.util.Properties();
        props.setProperty("user",     "app_user");
        props.setProperty("password", "P@ssw0rd#2024!");
        props.setProperty("url",      "jdbc:postgresql://db.corp.internal:5432/orders");
        System.out.println("DataSource initialised with embedded credentials.");
    }

    public Connection getReportingConnection() throws SQLException {
        // VIOLATION cr-java-0069: Third credential set — reporting DB, inline in method
        String url  = "jdbc:sqlserver://reporting.corp.internal:1433;databaseName=Reports";
        String user = "reports_user";
        String pass = "Reports$ecret!99";
        return DriverManager.getConnection(url, user, pass);
    }
}
