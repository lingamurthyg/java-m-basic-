// =============================================================================
// RULE ID   : cr-java-0080
// RULE NAME : Multicast Dependencies
// CATEGORY  : Networking
// DESCRIPTION: Application depends on IP multicast for communication or service
//              discovery. Most cloud environments and container networking
//              configurations do not support IP multicast, causing complete
//              communication failures and service discovery breakdowns.
// =============================================================================
package com.legacy.Networking;

import java.io.*;
import java.net.*;

public class MulticastDependencies {

    // VIOLATION cr-java-0080: Multicast group address — not routed in most cloud VPCs
    private static final String MULTICAST_GROUP = "230.0.0.1";
    private static final int    MULTICAST_PORT  = 4446;

    // VIOLATION cr-java-0080: MulticastSocket joining a multicast group for service discovery
    public void joinClusterDiscovery() throws IOException {
        // VIOLATION cr-java-0080: MulticastSocket — blocked in cloud container networking
        MulticastSocket socket = new MulticastSocket(MULTICAST_PORT);
        InetAddress group = InetAddress.getByName(MULTICAST_GROUP);

        // VIOLATION cr-java-0080: joinGroup — multicast not supported in AWS/Azure/GCP VPCs
        socket.joinGroup(group);
        System.out.println("Joined multicast group: " + MULTICAST_GROUP);

        byte[] buf = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        socket.receive(packet); // VIOLATION cr-java-0080: blocking multicast receive
        String message = new String(packet.getData(), 0, packet.getLength());
        System.out.println("Cluster node discovered: " + message);
        socket.leaveGroup(group);
        socket.close();
    }

    // VIOLATION cr-java-0080: Broadcasting node presence via multicast
    public void announceServicePresence(String serviceInfo) throws IOException {
        // VIOLATION cr-java-0080: MulticastSocket send — peers in cloud will not receive
        try (MulticastSocket socket = new MulticastSocket()) {
            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
            byte[] buf = serviceInfo.getBytes();
            DatagramPacket packet = new DatagramPacket(
                    buf, buf.length, group, MULTICAST_PORT);
            socket.setTimeToLive(4);
            socket.send(packet); // VIOLATION cr-java-0080: multicast announcement fails in cloud
            System.out.println("Service presence announced via multicast.");
        }
    }

    // VIOLATION cr-java-0080: Cluster heartbeat using multicast
    public void startClusterHeartbeat() throws IOException {
        MulticastSocket heartbeatSocket = new MulticastSocket(MULTICAST_PORT + 1);
        InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
        heartbeatSocket.joinGroup(group); // VIOLATION cr-java-0080: multicast heartbeat group

        // VIOLATION cr-java-0080: Continuous multicast receive loop — never works in cloud
        byte[] buf = new byte[256];
        while (true) {
            DatagramPacket pkt = new DatagramPacket(buf, buf.length);
            heartbeatSocket.receive(pkt);
            String heartbeat = new String(pkt.getData(), 0, pkt.getLength());
            System.out.println("Heartbeat from: " + pkt.getAddress() + " -> " + heartbeat);
        }
    }

    // VIOLATION cr-java-0080: TTL-scoped multicast for subnet-local discovery
    public void discoverLocalNodes() throws IOException {
        // VIOLATION cr-java-0080: Even subnet-scoped multicast (TTL=1) blocked in cloud VPCs
        try (MulticastSocket socket = new MulticastSocket()) {
            socket.setTimeToLive(1);
            InetAddress group = InetAddress.getByName("224.0.0.251"); // mDNS group
            byte[] query = "DISCOVER_NODES".getBytes();
            socket.send(new DatagramPacket(query, query.length, group, 5353));
        }
    }
}
