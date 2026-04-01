// =============================================================================
// RULE ID   : cr-java-0067
// RULE NAME : In-Memory Caching Without TTL
// CATEGORY  : State
// DESCRIPTION: Application implements in-memory caching mechanisms without
//              time-to-live (TTL) or expiration policies. This causes indefinite
//              memory growth, potential out-of-memory errors, and stale data
//              inconsistencies across multiple instances in cloud environments.
// =============================================================================
package com.legacy.State;

import java.util.*;
import java.util.concurrent.*;

public class InMemoryCachingNoTTL {

    // VIOLATION cr-java-0067: HashMap used as cache with no eviction or TTL
    private static final Map<String, Object> productCache = new HashMap<>();

    // VIOLATION cr-java-0067: ConcurrentHashMap cache — thread-safe but unbounded, no expiry
    private static final ConcurrentHashMap<String, String> userProfileCache =
            new ConcurrentHashMap<>();

    // VIOLATION cr-java-0067: Nested map used as two-level cache — no bounds
    private static final Map<String, Map<String, byte[]>> reportCache =
            new LinkedHashMap<>();

    public void cacheProduct(String productId, Object product) {
        // VIOLATION cr-java-0067: Items put into cache with no expiry — stale data across pods
        productCache.put(productId, product);
        System.out.println("Cached product: " + productId + " (no TTL)");
    }

    public Object getProduct(String productId) {
        return productCache.get(productId);
    }

    public void cacheUserProfile(String userId, String profileJson) {
        // VIOLATION cr-java-0067: ConcurrentHashMap.put with no expiry — grows without bound
        userProfileCache.put(userId, profileJson);
    }

    public String getUserProfile(String userId) {
        return userProfileCache.get(userId);
    }

    public void cacheReport(String reportType, String version, byte[] reportBytes) {
        // VIOLATION cr-java-0067: Nested cache with no size limit or eviction policy
        reportCache.computeIfAbsent(reportType, k -> new HashMap<>())
                   .put(version, reportBytes);
    }

    // VIOLATION cr-java-0067: loadOrCache pattern with permanent retention
    public Object loadOrCache(String key) {
        if (productCache.containsKey(key)) {
            return productCache.get(key); // returns stale data indefinitely
        }
        Object loaded = loadFromDatabase(key);
        productCache.put(key, loaded); // VIOLATION cr-java-0067: cached forever
        return loaded;
    }

    // VIOLATION cr-java-0067: All-or-nothing cache load populating unbounded map
    public void warmUpCache(List<String> allProductIds) {
        for (String id : allProductIds) {
            // VIOLATION cr-java-0067: Bulk loading into unbounded in-memory cache
            productCache.put(id, loadFromDatabase(id));
        }
        System.out.println("Loaded " + allProductIds.size() + " items into memory (no TTL).");
    }

    private Object loadFromDatabase(String key) { return "data_" + key; }
}
