// =============================================================================
// RULE ID   : cr-java-0079
// RULE NAME : Direct Socket Programming
// CATEGORY  : Networking
// DESCRIPTION: Application implements low-level socket programming for network
//              communication instead of using higher-level protocols and cloud
//              networking services. This bypasses cloud networking features like
//              load balancing, service mesh, and managed networking capabilities.
// =============================================================================
package com.legacy.Networking;

import java.io.*;
import java.net.*;

public class DirectSocketProgramming {

    // VIOLATION cr-java-0079: Hard-coded host and port for raw socket connection
    private static final String LEGACY_HOST = "legacy-processor.corp.internal";
    private static final int    LEGACY_PORT = 9000;

    // VIOLATION cr-java-0079: ServerSocket binding to fixed port — bypasses cloud LB
    public void startSocketServer() throws IOException {
        // VIOLATION cr-java-0079: Raw ServerSocket does not work behind cloud load balancers
        ServerSocket serverSocket = new ServerSocket(LEGACY_PORT);
        System.out.println("Raw socket server listening on port " + LEGACY_PORT);

        Socket client = serverSocket.accept(); // VIOLATION cr-java-0079: blocking accept
        try (BufferedReader in  = new BufferedReader(
                     new InputStreamReader(client.getInputStream()));
             PrintWriter   out = new PrintWriter(client.getOutputStream(), true)) {
            String message = in.readLine();
            System.out.println("Received: " + message);
            out.println("ACK:" + message);
        }
        serverSocket.close();
    }

    // VIOLATION cr-java-0079: Raw Socket client connecting to fixed host:port
    public String sendMessage(String payload) throws IOException {
        // VIOLATION cr-java-0079: Direct TCP socket bypasses service mesh and service discovery
        try (Socket socket = new Socket(LEGACY_HOST, LEGACY_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()))) {
            out.println(payload);
            return in.readLine();
        }
    }

    // VIOLATION cr-java-0079: UDP socket — unreliable behind cloud NAT
    public void sendUdpPacket(String message, String host, int port) throws IOException {
        // VIOLATION cr-java-0079: DatagramSocket — UDP bypasses cloud networking features
        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] buf  = message.getBytes();
            InetAddress addr = InetAddress.getByName(host);
            DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, port);
            socket.send(packet); // VIOLATION cr-java-0079: UDP send with no cloud LB support
        }
    }

    // VIOLATION cr-java-0079: Persistent socket connection held as instance state
    private Socket persistentConnection;

    public void openPersistentConnection() throws IOException {
        // VIOLATION cr-java-0079: Long-lived raw TCP socket — not cloud-portable
        persistentConnection = new Socket(LEGACY_HOST, LEGACY_PORT);
        persistentConnection.setKeepAlive(true);
        persistentConnection.setSoTimeout(30_000);
        System.out.println("Persistent socket open to " + LEGACY_HOST + ":" + LEGACY_PORT);
    }

    public void sendOnPersistentConnection(String data) throws IOException {
        PrintWriter out = new PrintWriter(
                persistentConnection.getOutputStream(), true);
        // VIOLATION cr-java-0079: Writing to raw socket stream — no retry, no LB
        out.println(data);
    }
}
