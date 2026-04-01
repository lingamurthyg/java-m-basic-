// =============================================================================
// RULE ID   : cr-java-0083
// RULE NAME : Thread Local Storage
// CATEGORY  : Threading
// DESCRIPTION: Application uses ThreadLocal variables for storing request-scoped
//              or user-specific data. In cloud application servers with thread
//              pooling, ThreadLocal variables can cause memory leaks and data
//              corruption when threads are reused across different requests or
//              user sessions.
// =============================================================================
package com.legacy.Threading;

public class ThreadLocalStorage {

    // VIOLATION cr-java-0083: ThreadLocal for request context — leaked on thread reuse
    private static final ThreadLocal<String> CURRENT_USER =
            new ThreadLocal<>();

    // VIOLATION cr-java-0083: ThreadLocal for transaction context — stale data risk
    private static final ThreadLocal<String> TRANSACTION_ID =
            new ThreadLocal<>();

    // VIOLATION cr-java-0083: ThreadLocal holding JDBC connection — connection leak
    private static final ThreadLocal<java.sql.Connection> DB_CONNECTION =
            new ThreadLocal<>();

    // VIOLATION cr-java-0083: ThreadLocal for tenant context in multi-tenant app
    private static final ThreadLocal<String> TENANT_ID =
            new ThreadLocal<>();

    // VIOLATION cr-java-0083: InheritableThreadLocal propagates stale parent state to child threads
    private static final InheritableThreadLocal<String> INHERITED_CONTEXT =
            new InheritableThreadLocal<>();

    // VIOLATION cr-java-0083: Setting ThreadLocal without guarantee of remove() on exit
    public void setRequestContext(String userId, String txId, String tenantId) {
        CURRENT_USER.set(userId);      // VIOLATION cr-java-0083: set without paired remove()
        TRANSACTION_ID.set(txId);
        TENANT_ID.set(tenantId);
        System.out.println("Request context set for user: " + userId);
    }

    public String getCurrentUser() {
        // VIOLATION cr-java-0083: Reading ThreadLocal — may return stale value from previous request
        return CURRENT_USER.get();
    }

    public String getTransactionId() {
        return TRANSACTION_ID.get();
    }

    // VIOLATION cr-java-0083: ThreadLocal connection opened but remove() not always called
    public java.sql.Connection getOrOpenConnection() throws java.sql.SQLException {
        if (DB_CONNECTION.get() == null) {
            // VIOLATION cr-java-0083: Connection stored in ThreadLocal — leaks when thread reused
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                    "jdbc:oracle:thin:@db.corp.internal:1521:ORDERS",
                    "app_user", "pass");
            DB_CONNECTION.set(conn);
        }
        return DB_CONNECTION.get();
    }

    // VIOLATION cr-java-0083: clearContext may not be called on exception paths
    public void clearContext() {
        CURRENT_USER.remove();
        TRANSACTION_ID.remove();
        TENANT_ID.remove();
        // VIOLATION cr-java-0083: DB_CONNECTION not closed before remove — resource leak
        DB_CONNECTION.remove();
    }

    // VIOLATION cr-java-0083: InheritableThreadLocal passes stale parent context to async tasks
    public void propagateContextToChildThread() {
        INHERITED_CONTEXT.set("parent-trace-id-12345");
        new Thread(() -> {
            // VIOLATION cr-java-0083: Child inherits parent's stale trace context
            System.out.println("Child thread sees: " + INHERITED_CONTEXT.get());
        }).start();
    }
}
