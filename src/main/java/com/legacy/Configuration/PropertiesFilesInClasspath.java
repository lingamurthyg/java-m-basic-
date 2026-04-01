// =============================================================================
// RULE ID   : cr-java-0070
// RULE NAME : Properties Files in Classpath
// CATEGORY  : Configuration
// DESCRIPTION: Application packages configuration properties files within the
//              application classpath, making them immutable at runtime and preventing
//              environment-specific configuration changes. This violates cloud-native
//              externalized configuration principles.
// =============================================================================
package com.legacy.Configuration;

import java.io.*;
import java.util.Properties;

public class PropertiesFilesInClasspath {

    private static final Properties appProps  = new Properties();
    private static final Properties dbProps   = new Properties();

    static {
        // VIOLATION cr-java-0070: Loading config from classpath-bundled properties file
        try (InputStream is = PropertiesFilesInClasspath.class
                .getResourceAsStream("/config/application.properties")) {
            if (is != null) appProps.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load classpath properties", e);
        }

        // VIOLATION cr-java-0070: DB config also bundled in classpath — immutable at deploy time
        try (InputStream is = PropertiesFilesInClasspath.class
                .getResourceAsStream("/config/database.properties")) {
            if (is != null) dbProps.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load DB properties", e);
        }
    }

    // VIOLATION cr-java-0070: Reading classpath property — no runtime override possible
    public String getServiceEndpoint(String serviceName) {
        return appProps.getProperty("service." + serviceName + ".url");
    }

    // VIOLATION cr-java-0070: Database config read from bundled classpath properties
    public String getDatabaseUrl() {
        return dbProps.getProperty("db.url");
    }

    public String getDatabaseUser() {
        return dbProps.getProperty("db.username");
    }

    // VIOLATION cr-java-0070: Feature flags loaded from bundled properties — can't change without redeploy
    public boolean isFeatureEnabled(String featureName) {
        String val = appProps.getProperty("feature." + featureName + ".enabled", "false");
        return Boolean.parseBoolean(val);
    }

    // VIOLATION cr-java-0070: getClassLoader resource — environment config embedded in JAR
    public Properties loadEnvironmentConfig(String env) throws IOException {
        Properties envProps = new Properties();
        String resource = "/config/env/" + env + ".properties";
        // VIOLATION cr-java-0070: Environment-specific file embedded in classpath — not externalized
        try (InputStream is = getClass().getResourceAsStream(resource)) {
            if (is == null) throw new IOException("Environment config not found: " + resource);
            envProps.load(is);
        }
        return envProps;
    }
}
