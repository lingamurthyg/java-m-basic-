// =============================================================================
// RULE ID   : cr-java-0066
// RULE NAME : Static Mutable Variables
// CATEGORY  : State
// DESCRIPTION: Application uses static variables to store mutable application state
//              that changes during runtime. In multi-instance cloud deployments, each
//              instance maintains separate static variable states, leading to data
//              inconsistency across the distributed system.
// =============================================================================
package com.legacy.State;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class StaticMutableVariables {

    // VIOLATION cr-java-0066: Static mutable counter — diverges per pod
    private static int requestCount = 0;

    // VIOLATION cr-java-0066: Static mutable Map storing per-instance state
    private static Map<String, Object> applicationCache = new HashMap<>();

    // VIOLATION cr-java-0066: Static mutable list accumulating data in memory
    private static List<String> activeUserIds = new ArrayList<>();

    // VIOLATION cr-java-0066: Static mutable flag — each pod has its own value
    private static boolean maintenanceModeActive = false;

    // VIOLATION cr-java-0066: Static mutable configuration values
    private static String currentEnvironmentName = "unknown";
    private static int maxConcurrentRequests   = 100;

    // VIOLATION cr-java-0066: Static AtomicInteger — correct for thread safety but NOT for multi-pod
    private static final AtomicInteger activeConnections = new AtomicInteger(0);

    public static void recordRequest(String userId) {
        // VIOLATION cr-java-0066: Incrementing static counter — independent per instance
        requestCount++;
        activeUserIds.add(userId);
    }

    public static void cacheValue(String key, Object value) {
        // VIOLATION cr-java-0066: Populating static HashMap as shared cache — not shared across pods
        applicationCache.put(key, value);
    }

    public static Object getCachedValue(String key) {
        return applicationCache.get(key);
    }

    public static void setMaintenanceMode(boolean active) {
        // VIOLATION cr-java-0066: Setting static flag — other pods remain unaware
        maintenanceModeActive = active;
        System.out.println("Maintenance mode set to: " + active + " on this instance only");
    }

    public static int getTotalRequestCount() {
        // VIOLATION cr-java-0066: Returns only this pod's count — misleadingly incomplete
        return requestCount;
    }

    public static void setEnvironment(String envName) {
        // VIOLATION cr-java-0066: Mutating static configuration field at runtime
        currentEnvironmentName = envName;
    }

    public static void registerConnection() {
        activeConnections.incrementAndGet();
    }

    public static void releaseConnection() {
        activeConnections.decrementAndGet();
    }
}
