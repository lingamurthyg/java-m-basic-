// =============================================================================
// RULE ID   : cr-java-0077
// RULE NAME : Hard-coded Ports
// CATEGORY  : Configuration
// DESCRIPTION: Application contains hard-coded port numbers for services, databases,
//              or inter-service communication. This prevents dynamic port assignment
//              required by container orchestration platforms and cloud service
//              discovery mechanisms.
// =============================================================================
package com.legacy.Configuration;

import java.net.*;
import java.io.*;

public class HardCodedPorts {

    // VIOLATION cr-java-0077: Port numbers hard-coded as integer constants
    private static final int HTTP_PORT      = 8080;
    private static final int HTTPS_PORT     = 8443;
    private static final int DATABASE_PORT  = 1521;  // Oracle
    private static final int REDIS_PORT     = 6379;
    private static final int RABBITMQ_PORT  = 5672;
    private static final int METRICS_PORT   = 9090;

    // VIOLATION cr-java-0077: ServerSocket binding to fixed port — conflicts in multi-pod
    public void startHttpListener() throws IOException {
        ServerSocket server = new ServerSocket(HTTP_PORT);
        System.out.println("Listening on fixed port: " + HTTP_PORT);
        server.close();
    }

    // VIOLATION cr-java-0077: Socket connecting to hard-coded remote port
    public void connectToDatabase(String dbHost) throws IOException {
        // VIOLATION cr-java-0077: Port 1521 hard-coded — conflicts with cloud DB port remapping
        Socket sock = new Socket(dbHost, DATABASE_PORT);
        System.out.println("Connected to DB at " + dbHost + ":" + DATABASE_PORT);
        sock.close();
    }

    // VIOLATION cr-java-0077: Building connection string with hard-coded port
    public String buildRedisConnectionString(String redisHost) {
        // VIOLATION cr-java-0077: Redis port constant — cannot be overridden at deploy time
        return redisHost + ":" + REDIS_PORT;
    }

    // VIOLATION cr-java-0077: Admin endpoint bound to fixed management port
    public void startManagementEndpoint() throws IOException {
        // VIOLATION cr-java-0077: Hard-coded admin port — conflicts with container port mapping
        ServerSocket adminSocket = new ServerSocket(9999);
        System.out.println("Management endpoint on port 9999");
        adminSocket.close();
    }

    // VIOLATION cr-java-0077: Service URL constructed with hard-coded port
    public String getServiceUrl(String host, String service) {
        // VIOLATION cr-java-0077: Each service has a hard-coded port — breaks service mesh
        int port = switch (service) {
            case "payment"   -> 8081;
            case "inventory" -> 8082;
            case "auth"      -> 8083;
            default          -> 8080;
        };
        return "http://" + host + ":" + port + "/" + service;
    }
}
