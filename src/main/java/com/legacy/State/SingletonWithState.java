// =============================================================================
// RULE ID   : cr-java-0068
// RULE NAME : Singleton Pattern with State
// CATEGORY  : State
// DESCRIPTION: Application implements singleton design pattern with mutable internal
//              state, which breaks the pattern's contract in multi-instance cloud
//              deployments. Each instance creates its own singleton, leading to
//              multiple instances with different states.
// =============================================================================
package com.legacy.State;

import java.util.*;
import java.util.concurrent.*;

public class SingletonWithState {

    // VIOLATION cr-java-0068: Classic DCL singleton with mutable state fields
    private static volatile SingletonWithState instance;

    // VIOLATION cr-java-0068: Mutable state fields — diverge per pod
    private final Map<String, String> runtimeConfig = new ConcurrentHashMap<>();
    private final List<String> activeFeatureFlags  = new ArrayList<>();
    private int  activeRequestCount = 0;
    private long lastActivityTime   = System.currentTimeMillis();

    private SingletonWithState() {
        runtimeConfig.put("maxRetries", "3");
        runtimeConfig.put("timeoutMs",  "5000");
    }

    // VIOLATION cr-java-0068: getInstance — each cloud pod creates its own "singleton"
    public static SingletonWithState getInstance() {
        if (instance == null) {
            synchronized (SingletonWithState.class) {
                if (instance == null) {
                    instance = new SingletonWithState();
                }
            }
        }
        return instance;
    }

    // VIOLATION cr-java-0068: Mutating singleton state — unsynchronised across pods
    public void setConfig(String key, String value) {
        runtimeConfig.put(key, value);
        System.out.println("Config set on this pod's singleton: " + key + "=" + value);
    }

    public String getConfig(String key) {
        return runtimeConfig.get(key);
    }

    // VIOLATION cr-java-0068: Feature flag state mutated per instance
    public void enableFeature(String featureName) {
        activeFeatureFlags.add(featureName);
    }

    public boolean isFeatureEnabled(String featureName) {
        return activeFeatureFlags.contains(featureName);
    }

    // VIOLATION cr-java-0068: Request counter on singleton — per-instance only
    public synchronized void incrementRequestCount() {
        activeRequestCount++;
        lastActivityTime = System.currentTimeMillis();
    }

    public synchronized int getActiveRequestCount() {
        return activeRequestCount; // reports only this pod's count
    }

    public synchronized long getLastActivityTime() {
        return lastActivityTime;
    }
}
