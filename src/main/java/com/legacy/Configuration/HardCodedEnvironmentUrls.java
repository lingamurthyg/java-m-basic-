// =============================================================================
// RULE ID   : cr-java-0071
// RULE NAME : Hard-coded Environment URLs
// CATEGORY  : Configuration
// DESCRIPTION: Application contains hard-coded URLs pointing to environment-specific
//              endpoints (dev, staging, production databases, services, or APIs).
//              This prevents application portability across cloud environments and
//              requires code changes for each deployment target.
// =============================================================================
package com.legacy.Configuration;

import java.net.*;
import java.io.*;

public class HardCodedEnvironmentUrls {

    // VIOLATION cr-java-0071: Production service URLs hard-coded as constants
    private static final String PAYMENT_SERVICE_URL   = "http://payment-svc.prod.corp.internal:8080/api";
    private static final String INVENTORY_SERVICE_URL = "http://inventory.prod.corp.internal:8081/api/v1";
    private static final String AUTH_SERVICE_URL      = "https://auth.prod.corp.internal/oauth2/token";
    private static final String REPORT_SERVICE_URL    = "http://reports.prod.corp.internal:9090/generate";

    // VIOLATION cr-java-0071: Hard-coded external partner API URL
    private static final String EXTERNAL_PARTNER_API  = "https://api.partner-corp.com/v2/orders";

    public String processPayment(String orderJson) throws IOException {
        // VIOLATION cr-java-0071: Using hard-coded production URL — breaks in dev/staging/cloud
        URL url = new URL(PAYMENT_SERVICE_URL + "/process");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        return url.toString();
    }

    public String checkInventory(String productId) throws IOException {
        // VIOLATION cr-java-0071: Hard-coded internal URL — not resolvable in Kubernetes pods
        URL url = new URL(INVENTORY_SERVICE_URL + "/stock/" + productId);
        return url.toString();
    }

    public String getAuthToken(String clientId, String secret) throws IOException {
        // VIOLATION cr-java-0071: Hard-coded auth server URL
        URL url = new URL(AUTH_SERVICE_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        return "token";
    }

    // VIOLATION cr-java-0071: Environment-specific URL chosen by string comparison
    public String resolveServiceUrl(String serviceName, String environment) {
        if ("production".equals(environment)) {
            return "http://" + serviceName + ".prod.corp.internal:8080";
        } else if ("staging".equals(environment)) {
            return "http://" + serviceName + ".stage.corp.internal:8080";
        } else {
            return "http://localhost:8080"; // VIOLATION cr-java-0071: fallback to localhost
        }
    }

    public void notifyPartner(String payload) throws IOException {
        // VIOLATION cr-java-0071: Hard-coded external partner URL in business logic
        URL url = new URL(EXTERNAL_PARTNER_API + "/notify");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
    }
}
