package com.example.integration.endpoints;

import com.example.integration.model.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.Filter;
import org.springframework.integration.annotation.Router;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.annotation.Transformer;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.router.ExpressionEvaluatingRouter;
import org.springframework.integration.router.RecipientListRouter;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * Configuration class demonstrating Message Endpoints in Spring Integration
 * 
 * Message Endpoints Demonstrated:
 * 1. Service Activator - Invokes business logic
 * 2. Router - Routes messages to different channels
 * 3. Filter - Filters messages based on criteria
 * 4. Transformer - Transforms message content
 * 5. Splitter - Splits single message into multiple
 * 6. Aggregator - Aggregates multiple messages into one
 */
@Configuration
@EnableIntegration
public class MessageEndpointsConfiguration {

    /**
     * SERVICE ACTIVATOR EXAMPLES
     * Service Activators invoke business logic on incoming messages
     */

    /**
     * Basic Service Activator for order processing
     * Processes incoming Order objects
     */
    @ServiceActivator(inputChannel = "orderProcessingChannel")
    @Bean
    public OrderProcessor orderProcessor() {
        return new OrderProcessor();
    }

    /**
     * Service Activator with method-level annotation
     * Validates orders before processing
     */
    @ServiceActivator(inputChannel = "orderValidationChannel", outputChannel = "validatedOrderChannel")
    public Order validateOrder(Order order) {
        System.out.println("Validating order: " + order.getId());
        
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Invalid quantity: " + order.getQuantity());
        }
        
        if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid price: " + order.getPrice());
        }
        
        order.setStatus(Order.OrderStatus.VALIDATED);
        System.out.println("Order validated successfully: " + order.getId());
        return order;
    }

    /**
     * ROUTER EXAMPLES
     * Routers direct messages to different channels based on content
     */

    /**
     * Expression-based router
     * Routes orders based on priority
     */
    @Bean
    @Router(inputChannel = "orderRoutingChannel")
    public ExpressionEvaluatingRouter priorityRouter() {
        ExpressionEvaluatingRouter router = new ExpressionEvaluatingRouter("payload.isPriorityOrder() ? 'priorityOrderChannel' : 'standardOrderChannel'");
        router.setDefaultOutputChannel(standardOrderChannel());
        return router;
    }

    /**
     * Method-level router for order value routing
     */
    @Router(inputChannel = "valueRoutingChannel")
    public String routeByValue(Order order) {
        BigDecimal total = order.getTotalAmount();
        
        if (total.compareTo(BigDecimal.valueOf(10000)) > 0) {
            return "vipOrderChannel";
        } else if (total.compareTo(BigDecimal.valueOf(1000)) > 0) {
            return "highValueOrderChannel";
        } else {
            return "standardOrderChannel";
        }
    }

    /**
     * Recipient List Router
     * Sends message to multiple channels
     */
    @Bean
    @Router(inputChannel = "broadcastChannel")
    public RecipientListRouter recipientListRouter(@Qualifier("auditChannel") MessageChannel auditChannel) {
        RecipientListRouter router = new RecipientListRouter();
        router.setChannels(Collections.singletonList(auditChannel));
        return router;
    }

    /**
     * FILTER EXAMPLES
     * Filters allow only certain messages to pass through
     */

    /**
     * Filter for high-value orders only
     */
    @Filter(inputChannel = "filterChannel", outputChannel = "highValueOrderChannel")
    public boolean highValueOrderFilter(Order order) {
        boolean isHighValue = order.isHighValue();
        System.out.println("Filtering order " + order.getId() + " - High value: " + isHighValue);
        return isHighValue;
    }

    /**
     * Filter for valid orders only
     */
    @Filter(inputChannel = "validationFilterChannel", outputChannel = "validOrderChannel")
    public boolean validOrderFilter(Order order) {
        boolean isValid = order.getQuantity() != null && order.getQuantity() > 0 
                         && order.getPrice() != null && order.getPrice().compareTo(BigDecimal.ZERO) > 0;
        
        if (!isValid) {
            System.out.println("Filtered out invalid order: " + order.getId());
        }
        return isValid;
    }

    /**
     * TRANSFORMER EXAMPLES
     * Transformers modify message content or structure
     */

    /**
     * Order to String transformer
     */
    @Transformer(inputChannel = "orderToStringChannel", outputChannel = "stringChannel")
    public String orderToString(Order order) {
        return String.format("Order[id=%s, customer=%s, product=%s, total=%s]",
                order.getId(), order.getCustomerId(), order.getProductName(), order.getTotalAmount());
    }

    /**
     * String to Order transformer with JSON parsing simulation
     */
    @Transformer(inputChannel = "stringToOrderChannel", outputChannel = "orderChannel")
    public Order stringToOrder(String orderString) {
        // Simplified transformation - in real scenario, use JSON parsing
        String[] parts = orderString.split(",");
        Order order = new Order();
        order.setId(parts[0]);
        order.setCustomerId(parts[1]);
        order.setProductName(parts[2]);
        order.setQuantity(Integer.parseInt(parts[3]));
        order.setPrice(new BigDecimal(parts[4]));
        return order;
    }

    /**
     * Header enricher transformer
     */
    @Transformer(inputChannel = "enrichChannel", outputChannel = "enrichedChannel")
    public Message<Order> enrichOrder(Order order) {
        return MessageBuilder.withPayload(order)
                .setHeader("timestamp", System.currentTimeMillis())
                .setHeader("source", "order-service")
                .setHeader("priority", order.isPriorityOrder() ? 10 : 5)
                .setHeader("customer-type", order.isHighValue() ? "VIP" : "STANDARD")
                .build();
    }

    /**
     * SPLITTER EXAMPLE
     * Splits order into individual line items (simplified)
     */
    @Bean
    @ServiceActivator(inputChannel = "splitterChannel")
    public OrderSplitter orderSplitter() {
        return new OrderSplitter();
    }

    /**
     * Channel definitions for routing
     */
    @Bean
    public MessageChannel standardOrderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel priorityOrderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel highValueOrderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel vipOrderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel validOrderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel validatedOrderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel stringChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel orderChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageChannel enrichedChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    /**
     * Inner class for order processing business logic
     */
    public static class OrderProcessor {
        public void processOrder(Order order) {
            System.out.println("Processing order: " + order);
            order.setStatus(Order.OrderStatus.PROCESSING);
            
            // Simulate processing delay
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            System.out.println("Order processed successfully: " + order.getId());
        }
    }

    /**
     * Inner class for order splitting logic
     */
    public static class OrderSplitter {
        public Collection<Order> splitOrder(Order order) {
            // Simplified splitting - in real scenario, split by line items
            System.out.println("Splitting order: " + order.getId());
            
            // For demo, create sub-orders based on quantity
            java.util.List<Order> subOrders = new java.util.ArrayList<>();
            for (int i = 0; i < order.getQuantity(); i++) {
                Order subOrder = new Order();
                subOrder.setId(order.getId() + "_" + (i + 1));
                subOrder.setCustomerId(order.getCustomerId());
                subOrder.setProductName(order.getProductName());
                subOrder.setQuantity(1);
                subOrder.setPrice(order.getPrice());
                subOrder.setPriority(order.getPriority());
                subOrders.add(subOrder);
            }
            
            System.out.println("Order split into " + subOrders.size() + " sub-orders");
            return subOrders;
        }
    }
} 