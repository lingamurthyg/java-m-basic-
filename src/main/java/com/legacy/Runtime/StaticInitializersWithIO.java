// =============================================================================
// RULE ID   : cr-java-0105
// RULE NAME : Static Initializers with I/O
// CATEGORY  : Runtime
// DESCRIPTION: Application performs I/O operations (network calls, file system
//              access, database connections) in static initialization blocks or
//              class static initializers. These operations can fail in cloud
//              environments during class loading, causing application startup
//              failures with cryptic errors.
// =============================================================================
package com.legacy.Runtime;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class StaticInitializersWithIO {

    // VIOLATION cr-java-0105: Static block performing file I/O during class loading
    private static final Properties APP_CONFIG = new Properties();
    static {
        // VIOLATION cr-java-0105: File read in static initializer — fails at class-load time in cloud
        try (InputStream is = new FileInputStream("/opt/legacyapp/conf/application.properties")) {
            APP_CONFIG.load(is);
            System.out.println("Config loaded in static initializer.");
        } catch (IOException e) {
            // VIOLATION cr-java-0105: ExceptionInInitializerError wraps this — hard to diagnose
            throw new RuntimeException("Failed to load config at class load time", e);
        }
    }

    // VIOLATION cr-java-0105: Static block opening a JDBC connection at class load time
    private static Connection SHARED_DB_CONNECTION;
    static {
        // VIOLATION cr-java-0105: DB connection in static init — fails if DB unreachable at startup
        try {
            SHARED_DB_CONNECTION = DriverManager.getConnection(
                    "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS",
                    "app_user", "P@ss!");
            System.out.println("Static DB connection established.");
        } catch (SQLException e) {
            throw new RuntimeException("DB unavailable during class initialisation", e);
        }
    }

    // VIOLATION cr-java-0105: Static block making HTTP call to external service
    private static String EXTERNAL_SERVICE_TOKEN;
    static {
        // VIOLATION cr-java-0105: Network call in static init — cloud network may not be ready yet
        try {
            URL tokenUrl = new URL("https://auth.corp.internal/token");
            HttpURLConnection conn = (HttpURLConnection) tokenUrl.openConnection();
            conn.setRequestMethod("GET");
            // VIOLATION cr-java-0105: Blocking network I/O before application even starts
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()))) {
                EXTERNAL_SERVICE_TOKEN = br.readLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to fetch auth token at class load", e);
        }
    }

    // VIOLATION cr-java-0105: Static initializer reading from local registry/environment file
    private static final Map<String, String> FEATURE_FLAGS = new HashMap<>();
    static {
        // VIOLATION cr-java-0105: Local file read as feature flag source at class load
        File flagsFile = new File("/etc/legacyapp/feature-flags.conf");
        if (flagsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(flagsFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("=");
                    if (parts.length == 2) FEATURE_FLAGS.put(parts[0].trim(), parts[1].trim());
                }
            } catch (IOException e) {
                throw new RuntimeException("Feature flags file unreadable at startup", e);
            }
        }
    }

    public static String getConfigValue(String key) { return APP_CONFIG.getProperty(key); }
    public static boolean isFeatureEnabled(String flag) {
        return "true".equalsIgnoreCase(FEATURE_FLAGS.get(flag));
    }
}
