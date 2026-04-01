// =============================================================================
// RULE ID   : cr-java-0103
// RULE NAME : JMS Queue Dependencies
// CATEGORY  : Messaging
// DESCRIPTION: Application relies on Java Message Service (JMS) for asynchronous
//              messaging, which assumes traditional message brokers and doesn't map
//              well to cloud-native messaging services like AWS SQS, Azure Service
//              Bus, or Google Pub/Sub.
// =============================================================================
package com.legacy.Messaging;

import javax.jms.*;
import javax.naming.*;

public class JmsQueueDependencies {

    // VIOLATION cr-java-0103: Hard-coded JNDI names for JMS resources — app-server specific
    private static final String CONNECTION_FACTORY_JNDI = "java:comp/env/jms/OrderConnectionFactory";
    private static final String ORDER_QUEUE_JNDI        = "java:comp/env/jms/OrderQueue";
    private static final String DLQ_JNDI                = "java:comp/env/jms/DeadLetterQueue";

    // VIOLATION cr-java-0103: JNDI lookup for JMS ConnectionFactory — assumes local app server
    public void sendOrderMessage(String orderJson) throws Exception {
        InitialContext ctx = new InitialContext();

        // VIOLATION cr-java-0103: JNDI lookup — requires JBoss/WebLogic/WebSphere JMS provider
        ConnectionFactory factory = (ConnectionFactory) ctx.lookup(CONNECTION_FACTORY_JNDI);
        Queue queue = (Queue) ctx.lookup(ORDER_QUEUE_JNDI);

        // VIOLATION cr-java-0103: JMS Connection created from local broker — not cloud-native
        try (Connection conn = factory.createConnection();
             Session session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE)) {

            MessageProducer producer = session.createProducer(queue);
            TextMessage message = session.createTextMessage(orderJson);
            message.setStringProperty("messageType", "NEW_ORDER");
            message.setJMSDeliveryMode(DeliveryMode.PERSISTENT);

            // VIOLATION cr-java-0103: JMS send — tightly coupled to local message broker
            producer.send(message);
            System.out.println("Order sent to JMS queue: " + ORDER_QUEUE_JNDI);
        }
    }

    // VIOLATION cr-java-0103: Synchronous JMS receive — blocking dequeue from local broker
    public String receiveNextOrder(long timeoutMs) throws Exception {
        InitialContext ctx = new InitialContext();
        ConnectionFactory factory = (ConnectionFactory) ctx.lookup(CONNECTION_FACTORY_JNDI);
        Queue queue = (Queue) ctx.lookup(ORDER_QUEUE_JNDI);

        try (Connection conn = factory.createConnection();
             Session session = conn.createSession(false, Session.CLIENT_ACKNOWLEDGE)) {

            conn.start();
            MessageConsumer consumer = session.createConsumer(queue);
            // VIOLATION cr-java-0103: Blocking receive on JMS queue — not cloud-native async pattern
            Message msg = consumer.receive(timeoutMs);
            if (msg instanceof TextMessage) {
                msg.acknowledge();
                return ((TextMessage) msg).getText();
            }
        }
        return null;
    }

    // VIOLATION cr-java-0103: JMS MessageListener — asynchronous consumer tied to local broker
    public void registerMessageListener() throws Exception {
        InitialContext ctx = new InitialContext();
        ConnectionFactory factory = (ConnectionFactory) ctx.lookup(CONNECTION_FACTORY_JNDI);
        Queue queue = (Queue) ctx.lookup(ORDER_QUEUE_JNDI);

        Connection conn = factory.createConnection();
        Session session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE);
        MessageConsumer consumer = session.createConsumer(queue);

        // VIOLATION cr-java-0103: JMS MessageListener — assumes persistent local broker connection
        consumer.setMessageListener(message -> {
            try {
                if (message instanceof TextMessage) {
                    System.out.println("JMS received: " + ((TextMessage) message).getText());
                }
            } catch (JMSException e) {
                e.printStackTrace();
            }
        });
        conn.start();
    }

    // VIOLATION cr-java-0103: JMS topic publish — assumes traditional pub-sub broker
    public void publishOrderEvent(String eventJson) throws Exception {
        InitialContext ctx = new InitialContext();
        ConnectionFactory factory = (ConnectionFactory) ctx.lookup(CONNECTION_FACTORY_JNDI);
        // VIOLATION cr-java-0103: JMS Topic — local broker pub/sub, not cloud-native event bus
        Topic topic = (Topic) ctx.lookup("java:comp/env/jms/OrderEventsTopic");

        try (Connection conn = factory.createConnection();
             Session session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
            MessageProducer producer = session.createProducer(topic);
            producer.send(session.createTextMessage(eventJson));
        }
    }
}
