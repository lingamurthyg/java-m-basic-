// =============================================================================
// RULE ID   : cr-java-0116
// RULE NAME : Heavy Coupling to Stateful Middleware
// CATEGORY  : Runtime
// DESCRIPTION: Application is tightly integrated with stateful middleware clustering
//              features like JBoss cluster state replication, WebSphere distributed
//              session management, or other application server-specific state sharing
//              mechanisms that don't translate to cloud-native architectures.
// =============================================================================
package com.legacy.Runtime;

import javax.servlet.http.*;
import javax.naming.*;
import java.io.Serializable;
import java.util.*;

public class HeavyCouplingStatefulMiddleware {

    // VIOLATION cr-java-0116: HttpSession with sticky session assumption for multi-step workflow
    public void startCheckoutWorkflow(HttpServletRequest request,
                                      String cartId, String userId) {
        HttpSession session = request.getSession(true);
        // VIOLATION cr-java-0116: Workflow state accumulated in session across multiple requests
        session.setAttribute("checkoutCartId",    cartId);
        session.setAttribute("checkoutUserId",    userId);
        session.setAttribute("checkoutStep",      1);
        session.setAttribute("checkoutStartTime", System.currentTimeMillis());
        // VIOLATION cr-java-0116: All subsequent requests MUST reach same pod — sticky session required
        System.out.println("Checkout workflow started — sticky session required for pod: " +
                request.getServerName());
    }

    // VIOLATION cr-java-0116: Reading accumulated session state across request chain
    public void advanceCheckoutStep(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new IllegalStateException(
                    "Session lost — request routed to different pod, workflow broken.");
        }
        // VIOLATION cr-java-0116: Multi-step state relies on sticky session affinity
        int step = (Integer) session.getAttribute("checkoutStep");
        session.setAttribute("checkoutStep", step + 1);
        System.out.println("Advanced checkout to step: " + (step + 1));
    }

    // VIOLATION cr-java-0116: JBoss/WildFly cluster-specific JNDI for distributed cache
    public Object lookupClusterCache(String key) throws NamingException {
        InitialContext ctx = new InitialContext();
        // VIOLATION cr-java-0116: JBoss-specific JNDI path for cluster state cache
        Object cache = ctx.lookup("java:jboss/infinispan/cache/web/" + key);
        return cache;
    }

    // VIOLATION cr-java-0116: WebSphere-specific distributed session attribute
    public void storeInDistributedSession(HttpSession session,
                                           String key, Serializable value) {
        // VIOLATION cr-java-0116: setAttribute with Serializable — assumes WAS session replication
        session.setAttribute(key, value);
        // VIOLATION cr-java-0116: WAS distributes this via internal replication — not cloud-native
        System.out.println("Value stored in WebSphere distributed session: " + key);
    }

    // VIOLATION cr-java-0116: Singleton holding cluster-wide state via middleware
    private static final Map<String, Object> clusterStateMap =
            Collections.synchronizedMap(new HashMap<>());

    public void syncClusterState(String key, Object value) {
        // VIOLATION cr-java-0116: In-memory map treated as cluster-shared — only local in cloud
        clusterStateMap.put(key, value);
        System.out.println("Cluster state updated (local pod only, not replicated): " + key);
    }

    // VIOLATION cr-java-0116: Session invalidation expected to propagate to cluster
    public void logoutUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            // VIOLATION cr-java-0116: Invalidating session on one pod — other pods unaware
            session.invalidate();
            System.out.println("Session invalidated on this pod only — token still valid elsewhere.");
        }
    }

    // VIOLATION cr-java-0116: Timer task managed by middleware cluster singleton
    public void startClusteredBatchJob() {
        // VIOLATION cr-java-0116: Assumes only one pod runs this — relies on EJB timer cluster singleton
        System.out.println("Starting clustered batch — expects EJB/WAS cluster singleton guarantee.");
        // In cloud with multiple replicas, every pod would run this independently
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                System.out.println("Batch executing on pod — may run N times in cloud.");
            }
        }, 0, 30_000L);
    }
}
