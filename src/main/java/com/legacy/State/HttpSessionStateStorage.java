// =============================================================================
// RULE ID   : cr-java-0065
// RULE NAME : HTTP Session State Storage
// CATEGORY  : State
// DESCRIPTION: Application stores critical application state or user data in HTTP
//              session objects, creating server affinity and preventing horizontal
//              scaling. Session-based state storage violates cloud-native stateless
//              principles and causes data loss when instances are terminated.
// =============================================================================
package com.legacy.State;

import javax.servlet.http.*;
import java.util.*;

public class HttpSessionStateStorage extends HttpServlet {

    // VIOLATION cr-java-0065: Storing entire shopping cart in HttpSession
    public void addToCart(HttpServletRequest request, String productId, int qty) {
        HttpSession session = request.getSession(true);
        // VIOLATION cr-java-0065: Cart state stored in in-process session — server-sticky
        @SuppressWarnings("unchecked")
        Map<String, Integer> cart =
                (Map<String, Integer>) session.getAttribute("shoppingCart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("shoppingCart", cart);
        }
        cart.put(productId, cart.getOrDefault(productId, 0) + qty);
    }

    // VIOLATION cr-java-0065: Accumulating multi-step wizard state in HttpSession
    public void saveWizardStep(HttpServletRequest request, int step, Object stepData) {
        HttpSession session = request.getSession(true);
        // VIOLATION cr-java-0065: Multi-page form state accumulated in session — lost on failover
        session.setAttribute("wizardStep_" + step, stepData);
        session.setAttribute("currentStep", step);
    }

    public Object getWizardStep(HttpServletRequest request, int step) {
        // VIOLATION cr-java-0065: Reading wizard state from in-process session
        return request.getSession(false) != null
                ? request.getSession(false).getAttribute("wizardStep_" + step)
                : null;
    }

    // VIOLATION cr-java-0065: Storing authenticated user object in session
    public void storeAuthenticatedUser(HttpServletRequest request, Object userProfile) {
        HttpSession session = request.getSession(true);
        // VIOLATION cr-java-0065: Full user object in session — not shared across instances
        session.setAttribute("authenticatedUser", userProfile);
        session.setAttribute("loginTime", new Date());
        session.setAttribute("permissions", loadUserPermissions(userProfile));
    }

    // VIOLATION cr-java-0065: Using session as temporary report cache
    public void cacheReportResults(HttpServletRequest request,
                                   String reportKey, List<?> results) {
        HttpSession session = request.getSession(true);
        // VIOLATION cr-java-0065: Large result set cached in session memory — per-instance
        session.setAttribute("reportCache_" + reportKey, results);
        session.setAttribute("reportCacheTime_" + reportKey, System.currentTimeMillis());
    }

    private Object loadUserPermissions(Object user) { return new ArrayList<>(); }
}
