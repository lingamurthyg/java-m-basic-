// =============================================================================
// RULE ID   : cr-java-0085
// RULE NAME : EJB 2.x Usage
// CATEGORY  : LegacyFramework
// DESCRIPTION: Application uses Enterprise JavaBeans 2.x which has heavy container
//              dependencies, complex deployment requirements, and poor cloud
//              compatibility. EJB 2.x containers require significant resources and
//              have architectural patterns that don't align with cloud-native
//              microservices approaches.
// =============================================================================
package com.legacy.LegacyFramework;

import javax.ejb.*;
import javax.naming.*;
import java.rmi.*;

public class Ejb2xUsage {

    // VIOLATION cr-java-0085: EJBHome interface — EJB 2.x remote home factory
    public interface OrderServiceHome extends EJBHome {
        // VIOLATION cr-java-0085: create() on Home interface is EJB 2.x lifecycle pattern
        OrderServiceRemote create() throws CreateException, RemoteException;
        OrderServiceRemote findByPrimaryKey(Integer orderId)
                throws FinderException, RemoteException;
    }

    // VIOLATION cr-java-0085: EJBObject — EJB 2.x remote business interface
    public interface OrderServiceRemote extends EJBObject {
        String getOrderStatus(int orderId) throws RemoteException;
        boolean placeOrder(String orderData) throws RemoteException;
    }

    // VIOLATION cr-java-0085: EJBLocalHome — EJB 2.x local home interface
    public interface OrderServiceLocalHome extends EJBLocalHome {
        OrderServiceLocal create() throws CreateException;
    }

    // VIOLATION cr-java-0085: EJBLocalObject — EJB 2.x local business interface
    public interface OrderServiceLocal extends EJBLocalObject {
        String getOrderStatus(int orderId);
    }

    // VIOLATION cr-java-0085: SessionBean implementing EJB 2.x lifecycle callbacks
    public static class OrderServiceBean implements SessionBean {
        private SessionContext sessionContext;

        // VIOLATION cr-java-0085: ejbCreate is EJB 2.x container lifecycle method
        public void ejbCreate() throws CreateException {
            System.out.println("EJB 2.x: ejbCreate called");
        }

        // VIOLATION cr-java-0085: ejbRemove is EJB 2.x container lifecycle method
        @Override
        public void ejbRemove() {
            System.out.println("EJB 2.x: ejbRemove called");
        }

        // VIOLATION cr-java-0085: ejbActivate/ejbPassivate are EJB 2.x passivation hooks
        @Override public void ejbActivate()  { System.out.println("EJB activated"); }
        @Override public void ejbPassivate() { System.out.println("EJB passivated"); }

        @Override
        public void setSessionContext(SessionContext ctx) {
            // VIOLATION cr-java-0085: SessionContext injection is EJB 2.x container coupling
            this.sessionContext = ctx;
        }

        public String getOrderStatus(int orderId) {
            return "PENDING";
        }
    }

    // VIOLATION cr-java-0085: JNDI lookup for EJB 2.x Home interface
    public OrderServiceRemote lookupOrderService() throws Exception {
        InitialContext ctx = new InitialContext();
        // VIOLATION cr-java-0085: java:comp/env JNDI EJB lookup — container-specific
        OrderServiceHome home = (OrderServiceHome)
                ctx.lookup("java:comp/env/ejb/OrderService");
        return home.create(); // VIOLATION cr-java-0085: EJB 2.x Home.create() pattern
    }
}
