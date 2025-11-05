package com.example.integration.gateways;

import com.example.integration.model.Order;
import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;

import java.util.Map;
import java.util.concurrent.Future;

/**
 * Messaging Gateways provide a simple way to send messages to integration flows
 * without requiring knowledge of the underlying Spring Integration infrastructure
 * 
 * Gateway Patterns Demonstrated:
 * 1. Simple Gateway - Basic message sending
 * 2. Request-Reply Gateway - Synchronous communication
 * 3. Asynchronous Gateway - Non-blocking communication using Future
 * 4. Header Enrichment Gateway - Adding headers to messages
 * 5. Multiple Channel Gateway - Different methods for different channels
 */
@MessagingGateway(name = "messagingGateways")
public interface MessagingGateways {

    /**
     * SIMPLE GATEWAY
     * Fire-and-forget pattern - sends message without waiting for response
     */
    @Gateway(requestChannel = "orderProcessingChannel")
    void processOrder(Order order);

    /**
     * REQUEST-REPLY GATEWAY
     * Synchronous communication - waits for response
     */
    @Gateway(requestChannel = "orderValidationChannel", replyChannel = "validatedOrderChannel")
    Order validateOrder(Order order);

    /**
     * ASYNCHRONOUS GATEWAY
     * Non-blocking communication using Future
     */
    @Gateway(requestChannel = "asyncOrderProcessingChannel")
    Future<Order> processOrderAsync(Order order);

    /**
     * HEADER ENRICHMENT GATEWAY
     * Adds custom headers to the message
     */
    @Gateway(requestChannel = "enrichedOrderChannel")
    void processOrderWithHeaders(
        @Payload Order order,
        @Header("priority") String priority,
        @Header("source") String source
    );

    /**
     * GATEWAY WITH EXPRESSION
     * Uses SpEL expression for dynamic channel routing
     */
    @Gateway(requestChannel = "orderRoutingChannel")
    void routeOrder(@Payload Order order, @Header("routingKey") String routingKey);

    /**
     * TIMEOUT GATEWAY
     * Specifies timeout for request-reply operations
     */
    @Gateway(requestChannel = "orderProcessingChannel", replyTimeout = 5000)
    Order processOrderWithTimeout(Order order);

    /**
     * ERROR HANDLING GATEWAY
     * Specifies error channel for failed messages
     */
    @Gateway(requestChannel = "riskyOrderChannel")
    Order processRiskyOrder(Order order);

    /**
     * CUSTOM HEADERS GATEWAY
     * Demonstrates multiple header annotations
     */
    @Gateway(requestChannel = "customHeaderChannel")
    void processOrderWithCustomHeaders(
        @Payload Order order,
        @Header("processing-timestamp") long processingTimestamp,
        @Header("correlation-id") String correlationId,
        @Header("customer-type") String customerType,
        @Header Map<String, Object> customHeaders
    );

    /**
     * TRANSFORMATION GATEWAY
     * Sends to transformer channel for message transformation
     */
    @Gateway(requestChannel = "orderToStringChannel", replyChannel = "stringChannel")
    String convertOrderToString(Order order);

    /**
     * FILTERING GATEWAY
     * Sends to filter channel - only valid orders pass through
     */
    @Gateway(requestChannel = "validationFilterChannel", replyChannel = "validOrderChannel")
    Order filterValidOrder(Order order);

    /**
     * SPLITTER GATEWAY
     * Sends order to splitter channel to break it into sub-orders
     */
    @Gateway(requestChannel = "splitterChannel")
    void splitOrder(Order order);

    /**
     * AGGREGATOR GATEWAY
     * Sends to aggregator channel for message aggregation
     */
    @Gateway(requestChannel = "aggregatorInputChannel", replyChannel = "aggregatedOrderChannel")
    Order aggregateOrders(Order order);

    /**
     * FILE GATEWAY
     * Sends message to file processing channel
     */
    @Gateway(requestChannel = "fileOutputChannel")
    void writeOrderToFile(Order order);

    /**
     * HTTP GATEWAY
     * Sends message to HTTP outbound channel
     */
    @Gateway(requestChannel = "httpOutboundChannel")
    String sendHttpRequest(@Payload String jsonPayload, @Header("http-url") String url);

    /**
     * JMS GATEWAY
     * Sends message to JMS channel
     */
    @Gateway(requestChannel = "jmsOutboundChannel")
    void sendJmsMessage(@Payload Order order, @Header("jms-destination") String destination);

    /**
     * DATABASE GATEWAY
     * Sends order to database persistence channel
     */
    @Gateway(requestChannel = "databasePersistChannel")
    void persistOrder(Order order);

    /**
     * AUDIT GATEWAY
     * Sends message to audit channel for logging/tracking
     */
    @Gateway(requestChannel = "auditChannel")
    void auditOrder(@Payload Order order, @Header("audit-action") String action);

    /**
     * NOTIFICATION GATEWAY
     * Sends notifications via multiple channels
     */
    @Gateway(requestChannel = "notificationChannel")
    void sendNotification(
        @Payload String message,
        @Header("notification-type") String type,
        @Header("recipient") String recipient
    );

    /**
     * BATCH PROCESSING GATEWAY
     * Sends multiple orders for batch processing
     */
    @Gateway(requestChannel = "batchProcessingChannel")
    void processBatchOrders(java.util.List<Order> orders);

    /**
     * RETRY GATEWAY
     * Sends to channel with retry capabilities
     */
    @Gateway(requestChannel = "retryableChannel", replyChannel = "retryResultChannel")
    Order processWithRetry(Order order);

    /**
     * DEAD LETTER GATEWAY
     * Sends failed messages to dead letter channel
     */
    @Gateway(requestChannel = "deadLetterChannel")
    void sendToDeadLetter(@Payload Object failedMessage, @Header("error-cause") String cause);
}

/**
 * Additional gateway interface for specialized operations
 */
@MessagingGateway(name = "orderAnalyticsGateway")
interface OrderAnalyticsGateway {

    /**
     * Analytics processing gateway
     */
    @Gateway(requestChannel = "analyticsChannel")
    void processAnalytics(@Payload Order order, @Header("analytics-type") String type);

    /**
     * Reporting gateway
     */
    @Gateway(requestChannel = "reportingChannel", replyChannel = "reportResultChannel")
    Map<String, Object> generateReport(@Header("report-type") String reportType);

    /**
     * Real-time metrics gateway
     */
    @Gateway(requestChannel = "metricsChannel")
    void updateMetrics(@Payload Order order, @Header("metric-type") String metricType);
}

/**
 * Gateway for external system integration
 */
@MessagingGateway(name = "externalSystemGateway", defaultRequestChannel = "externalSystemChannel")
interface ExternalSystemGateway {

    /**
     * CRM system integration
     */
    @Gateway(requestChannel = "crmChannel")
    void updateCrmSystem(@Payload Order order, @Header("crm-operation") String operation);

    /**
     * ERP system integration
     */
    @Gateway(requestChannel = "erpChannel", replyChannel = "erpResponseChannel")
    String syncWithErpSystem(Order order);

    /**
     * Payment system integration
     */
    @Gateway(requestChannel = "paymentChannel", replyChannel = "paymentResultChannel")
    Map<String, Object> processPayment(
        @Payload Order order,
        @Header("payment-method") String paymentMethod,
        @Header("amount") String amount
    );

    /**
     * Shipping system integration
     */
    @Gateway(requestChannel = "shippingChannel")
    void createShipment(@Payload Order order, @Header("shipping-address") String address);
} 