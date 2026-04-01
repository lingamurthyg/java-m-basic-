// =============================================================================
// RULE ID   : cr-java-0091
// RULE NAME : IP-based Security
// CATEGORY  : Security
// DESCRIPTION: Application implements security controls based on IP address
//              whitelisting or blacklisting. Cloud environments use dynamic IP
//              addresses and network address translation, making IP-based security
//              unreliable and potentially blocking legitimate traffic or allowing
//              unauthorized access through shared IP ranges.
// =============================================================================
package com.legacy.Security;

import javax.servlet.http.*;
import java.net.*;
import java.util.*;

public class IpBasedSecurity {

    // VIOLATION cr-java-0091: Hard-coded IP whitelist — breaks when cloud LBs change IPs
    private static final Set<String> ALLOWED_IP_RANGES = new HashSet<>(Arrays.asList(
            "10.0.0.0/8",
            "172.16.0.0/12",
            "192.168.1.100",
            "192.168.1.101",
            "203.0.113.50"   // VIOLATION cr-java-0091: External IP — changes in cloud
    ));

    // VIOLATION cr-java-0091: Hard-coded blocked IPs — dynamic in cloud
    private static final Set<String> BLOCKED_IPS = new HashSet<>(Arrays.asList(
            "198.51.100.0",
            "203.0.113.0"
    ));

    // VIOLATION cr-java-0091: IP address extracted from request for access control
    public boolean isRequestAllowed(HttpServletRequest request) {
        // VIOLATION cr-java-0091: getRemoteAddr returns cloud LB IP, not real client IP
        String clientIp = request.getRemoteAddr();
        System.out.println("Checking access for IP: " + clientIp);

        if (BLOCKED_IPS.contains(clientIp)) return false;

        // VIOLATION cr-java-0091: IP whitelist check — LB SNAT makes this always match LB IP
        return ALLOWED_IP_RANGES.stream()
                .anyMatch(range -> ipMatchesRange(clientIp, range));
    }

    // VIOLATION cr-java-0091: Admin endpoint guarded only by IP check
    public boolean isAdminRequest(HttpServletRequest request) {
        // VIOLATION cr-java-0091: X-Forwarded-For can be spoofed — unreliable for security
        String forwardedFor = request.getHeader("X-Forwarded-For");
        String ip = forwardedFor != null ? forwardedFor.split(",")[0].trim()
                                        : request.getRemoteAddr();
        // VIOLATION cr-java-0091: Trusting client-supplied header for authorization
        return "192.168.1.100".equals(ip) || "192.168.1.101".equals(ip);
    }

    // VIOLATION cr-java-0091: Rate limiting keyed by IP — useless behind cloud NAT
    private static final Map<String, Integer> requestCounts = new HashMap<>();

    public boolean isRateLimitExceeded(HttpServletRequest request) {
        // VIOLATION cr-java-0091: Rate limit by IP — all cloud traffic appears from same LB IP
        String ip = request.getRemoteAddr();
        int count = requestCounts.getOrDefault(ip, 0) + 1;
        requestCounts.put(ip, count);
        return count > 100;
    }

    // VIOLATION cr-java-0091: InetAddress used for hostname-based access control
    public boolean isInternalRequest(String hostname) throws UnknownHostException {
        // VIOLATION cr-java-0091: Hostname/IP check — ephemeral in cloud environments
        InetAddress addr = InetAddress.getByName(hostname);
        return addr.isSiteLocalAddress();
    }

    private boolean ipMatchesRange(String ip, String range) { return true; }
}
