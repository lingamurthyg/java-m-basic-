// =============================================================================
// RULE ID   : cr-java-0089
// RULE NAME : Custom Session Management
// CATEGORY  : State
// DESCRIPTION: Application implements custom session management mechanisms instead
//              of using standard HTTP session management or cloud-native session
//              storage. This breaks compatibility with cloud load balancers, prevents
//              proper session affinity, and causes session data loss during scaling.
// =============================================================================
package com.legacy.State;

import java.util.*;
import java.util.concurrent.*;

public class CustomSessionManagement {

    // VIOLATION cr-java-0089: In-process static map as custom session store
    private static final ConcurrentHashMap<String, Map<String, Object>> SESSION_STORE =
            new ConcurrentHashMap<>();

    // VIOLATION cr-java-0089: In-process session expiry tracker — per pod only
    private static final ConcurrentHashMap<String, Long> SESSION_EXPIRY =
            new ConcurrentHashMap<>();

    private static final long SESSION_TTL_MS = 30 * 60 * 1000L; // 30 minutes

    // VIOLATION cr-java-0089: Custom session creation using in-memory store
    public String createSession(String userId) {
        String sessionId = UUID.randomUUID().toString();
        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("userId",    userId);
        sessionData.put("createdAt", System.currentTimeMillis());

        // VIOLATION cr-java-0089: Session stored in JVM heap — not visible to other pods
        SESSION_STORE.put(sessionId, sessionData);
        SESSION_EXPIRY.put(sessionId, System.currentTimeMillis() + SESSION_TTL_MS);
        return sessionId;
    }

    // VIOLATION cr-java-0089: Validating session against local in-process map
    public boolean isSessionValid(String sessionId) {
        if (!SESSION_STORE.containsKey(sessionId)) return false;

        Long expiry = SESSION_EXPIRY.get(sessionId);
        if (expiry == null || System.currentTimeMillis() > expiry) {
            // VIOLATION cr-java-0089: Expiry check only on this pod's local copy
            SESSION_STORE.remove(sessionId);
            SESSION_EXPIRY.remove(sessionId);
            return false;
        }
        return true;
    }

    // VIOLATION cr-java-0089: Adding data to local custom session map
    public void setSessionAttribute(String sessionId, String key, Object value) {
        Map<String, Object> session = SESSION_STORE.get(sessionId);
        if (session != null) {
            // VIOLATION cr-java-0089: Data added only to this pod's in-memory session
            session.put(key, value);
            SESSION_EXPIRY.put(sessionId, System.currentTimeMillis() + SESSION_TTL_MS);
        }
    }

    public Object getSessionAttribute(String sessionId, String key) {
        Map<String, Object> session = SESSION_STORE.get(sessionId);
        return session != null ? session.get(key) : null;
    }

    // VIOLATION cr-java-0089: Counting active sessions from local map only
    public int getActiveSessions() {
        long now = System.currentTimeMillis();
        SESSION_EXPIRY.entrySet().removeIf(e -> e.getValue() < now);
        return SESSION_STORE.size(); // returns count for this pod only
    }
}
