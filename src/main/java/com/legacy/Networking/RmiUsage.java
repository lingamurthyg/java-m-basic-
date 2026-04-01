// =============================================================================
// RULE ID   : cr-java-0078
// RULE NAME : RMI Usage
// CATEGORY  : Networking
// DESCRIPTION: Application uses Java Remote Method Invocation (RMI) for distributed
//              communication. RMI has poor compatibility with cloud load balancers,
//              NAT, and firewall configurations typical in cloud environments, and
//              doesn't integrate with cloud-native service discovery patterns.
// =============================================================================
package com.legacy.Networking;

import java.rmi.*;
import java.rmi.registry.*;
import java.rmi.server.*;

public class RmiUsage {

    // VIOLATION cr-java-0078: Remote interface extending java.rmi.Remote
    public interface OrderService extends Remote {
        String getOrder(int orderId) throws RemoteException;
        boolean placeOrder(String orderData) throws RemoteException;
    }

    // VIOLATION cr-java-0078: UnicastRemoteObject — RMI server object requiring fixed port
    public static class OrderServiceImpl extends UnicastRemoteObject
            implements OrderService {

        // VIOLATION cr-java-0078: Hard-coded RMI export port — conflicts with cloud NAT/LB
        public OrderServiceImpl() throws RemoteException {
            super(4444);
        }

        @Override
        public String getOrder(int orderId) throws RemoteException {
            return "{\"orderId\": " + orderId + ", \"status\": \"PENDING\"}";
        }

        @Override
        public boolean placeOrder(String orderData) throws RemoteException {
            System.out.println("Order placed via RMI: " + orderData);
            return true;
        }
    }

    // VIOLATION cr-java-0078: Creating RMI registry on fixed port
    public void startRmiServer() throws Exception {
        // VIOLATION cr-java-0078: LocateRegistry.createRegistry on fixed port — blocked by cloud LB
        Registry registry = LocateRegistry.createRegistry(1099);
        OrderServiceImpl service = new OrderServiceImpl();
        // VIOLATION cr-java-0078: Naming.rebind registers object in RMI registry
        Naming.rebind("rmi://localhost:1099/OrderService", service);
        System.out.println("RMI OrderService bound on port 1099");
    }

    // VIOLATION cr-java-0078: RMI client lookup — assumes registry reachable at fixed host:port
    public OrderService lookupOrderService(String host) throws Exception {
        // VIOLATION cr-java-0078: Naming.lookup — RMI client connecting to fixed host:port
        return (OrderService) Naming.lookup("rmi://" + host + ":1099/OrderService");
    }

    // VIOLATION cr-java-0078: LocateRegistry.getRegistry — connects to remote RMI registry
    public void invokeRemoteMethod(String registryHost) throws Exception {
        // VIOLATION cr-java-0078: getRegistry bypasses cloud-native service discovery
        Registry registry = LocateRegistry.getRegistry(registryHost, 1099);
        OrderService svc = (OrderService) registry.lookup("OrderService");
        System.out.println("Remote order: " + svc.getOrder(42));
    }
}
