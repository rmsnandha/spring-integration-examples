package com.example.integration.services;

import com.example.integration.model.Order;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Order Service demonstrating business logic integration with Spring Integration
 * 
 * This service shows how to integrate business logic with messaging patterns:
 * 1. Service Activator methods for message processing
 * 2. Business logic with message headers
 * 3. Error handling in service methods
 * 4. State management in integration scenarios
 */
@Service
public class OrderService {

    private final Map<String, Order> orderRepository = new ConcurrentHashMap<>();
    private final Map<String, List<Order>> customerOrders = new ConcurrentHashMap<>();

    /**
     * BASIC ORDER PROCESSING
     */

    /**
     * Process a single order
     */
    @ServiceActivator(inputChannel = "orderProcessingChannel")
    public Order processOrder(Order order) {
        System.out.println("OrderService: Processing order " + order.getId());
        
        // Validate order
        validateOrder(order);
        
        // Calculate total
        BigDecimal total = order.getTotalAmount();
        System.out.println("Order total: " + total);
        
        // Update status
        order.setStatus(Order.OrderStatus.PROCESSING);
        
        // Store in repository
        orderRepository.put(order.getId(), order);
        
        // Add to customer orders
        customerOrders.computeIfAbsent(order.getCustomerId(), k -> new ArrayList<>()).add(order);
        
        System.out.println("OrderService: Order processed successfully " + order.getId());
        return order;
    }

    /**
     * VALIDATION SERVICE
     */

    /**
     * Validate order with detailed error messages
     */
    @ServiceActivator(inputChannel = "orderValidationChannel", outputChannel = "validatedOrderChannel")
    public Message<Order> validateOrder(Message<Order> message) {
        Order order = message.getPayload();
        List<String> validationErrors = new ArrayList<>();
        
        System.out.println("OrderService: Validating order " + order.getId());
        
        // Validate required fields
        if (order.getId() == null || order.getId().trim().isEmpty()) {
            validationErrors.add("Order ID is required");
        }
        
        if (order.getCustomerId() == null || order.getCustomerId().trim().isEmpty()) {
            validationErrors.add("Customer ID is required");
        }
        
        if (order.getProductName() == null || order.getProductName().trim().isEmpty()) {
            validationErrors.add("Product name is required");
        }
        
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            validationErrors.add("Quantity must be greater than 0");
        }
        
        if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            validationErrors.add("Price must be greater than 0");
        }
        
        // Build response message
        if (validationErrors.isEmpty()) {
            order.setStatus(Order.OrderStatus.VALIDATED);
            System.out.println("OrderService: Order validation successful " + order.getId());
            
            return MessageBuilder.withPayload(order)
                    .setHeader("validation-status", "SUCCESS")
                    .setHeader("validation-timestamp", LocalDateTime.now())
                    .build();
        } else {
            System.err.println("OrderService: Order validation failed " + order.getId() + ": " + validationErrors);
            
            return MessageBuilder.withPayload(order)
                    .setHeader("validation-status", "FAILED")
                    .setHeader("validation-errors", validationErrors)
                    .setHeader("validation-timestamp", LocalDateTime.now())
                    .build();
        }
    }

    /**
     * ENRICHMENT SERVICE
     */

    /**
     * Enrich order with additional information
     */
    @ServiceActivator(inputChannel = "orderEnrichmentChannel")
    public Message<Order> enrichOrder(Order order) {
        System.out.println("OrderService: Enriching order " + order.getId());
        
        // Add customer information (simulated)
        String customerType = determineCustomerType(order.getCustomerId());
        
        // Add discount based on customer type
        BigDecimal discount = calculateDiscount(order, customerType);
        
        // Add estimated delivery date
        LocalDateTime estimatedDelivery = calculateEstimatedDelivery(order);
        
        return MessageBuilder.withPayload(order)
                .setHeader("customer-type", customerType)
                .setHeader("discount", discount)
                .setHeader("estimated-delivery", estimatedDelivery)
                .setHeader("enriched-by", "OrderService")
                .setHeader("enrichment-timestamp", LocalDateTime.now())
                .build();
    }

    /**
     * BATCH PROCESSING
     */

    /**
     * Process multiple orders in batch
     */
    @ServiceActivator(inputChannel = "batchProcessingChannel")
    public List<Order> processBatchOrders(List<Order> orders) {
        System.out.println("OrderService: Processing batch of " + orders.size() + " orders");
        
        List<Order> processedOrders = new ArrayList<>();
        
        for (Order order : orders) {
            try {
                Order processedOrder = processOrder(order);
                processedOrders.add(processedOrder);
            } catch (Exception e) {
                System.err.println("Failed to process order " + order.getId() + ": " + e.getMessage());
                order.setStatus(Order.OrderStatus.CANCELLED);
                processedOrders.add(order);
            }
        }
        
        System.out.println("OrderService: Batch processing completed. Processed: " + processedOrders.size());
        return processedOrders;
    }

    /**
     * AGGREGATION SERVICE
     */

    /**
     * Aggregate orders by customer
     */
    @ServiceActivator(inputChannel = "orderAggregationChannel")
    public Map<String, Object> aggregateOrdersByCustomer(List<Order> orders) {
        System.out.println("OrderService: Aggregating " + orders.size() + " orders");
        
        Map<String, List<Order>> customerOrderMap = new HashMap<>();
        BigDecimal totalValue = BigDecimal.ZERO;
        int totalQuantity = 0;
        
        for (Order order : orders) {
            customerOrderMap.computeIfAbsent(order.getCustomerId(), k -> new ArrayList<>()).add(order);
            totalValue = totalValue.add(order.getTotalAmount());
            totalQuantity += order.getQuantity();
        }
        
        Map<String, Object> aggregationResult = new HashMap<>();
        aggregationResult.put("customerOrders", customerOrderMap);
        aggregationResult.put("totalValue", totalValue);
        aggregationResult.put("totalQuantity", totalQuantity);
        aggregationResult.put("customerCount", customerOrderMap.size());
        aggregationResult.put("aggregationTimestamp", LocalDateTime.now());
        
        System.out.println("OrderService: Aggregation completed - " + customerOrderMap.size() + " customers, total value: " + totalValue);
        return aggregationResult;
    }

    /**
     * ANALYTICS SERVICE
     */

    /**
     * Generate order analytics
     */
    @ServiceActivator(inputChannel = "analyticsChannel")
    public Map<String, Object> generateOrderAnalytics(Order order) {
        System.out.println("OrderService: Generating analytics for order " + order.getId());
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("orderId", order.getId());
        analytics.put("orderValue", order.getTotalAmount());
        analytics.put("isHighValue", order.isHighValue());
        analytics.put("isPriority", order.isPriorityOrder());
        analytics.put("customerOrderCount", getCustomerOrderCount(order.getCustomerId()));
        analytics.put("timestamp", LocalDateTime.now());
        
        return analytics;
    }

    /**
     * ERROR HANDLING SERVICE
     */

    /**
     * Handle order processing errors
     */
    @ServiceActivator(inputChannel = "orderErrorChannel")
    public void handleOrderError(Message<?> errorMessage) {
        System.err.println("OrderService: Handling order error");
        
        Throwable error = (Throwable) errorMessage.getPayload();
        Object originalPayload = errorMessage.getHeaders().get("originalPayload");
        
        System.err.println("Error: " + error.getMessage());
        
        if (originalPayload instanceof Order) {
            Order order = (Order) originalPayload;
            order.setStatus(Order.OrderStatus.CANCELLED);
            System.err.println("Order " + order.getId() + " marked as cancelled due to error");
        }
        
        // Log error for analysis
        logError(error, originalPayload);
    }

    /**
     * AUDIT SERVICE
     */

    /**
     * Audit order operations
     */
    @ServiceActivator(inputChannel = "auditChannel")
    public void auditOrder(Message<Order> message) {
        Order order = message.getPayload();
        String action = (String) message.getHeaders().getOrDefault("audit-action", "UNKNOWN");
        
        System.out.println("AUDIT: " + action + " - Order: " + order.getId() + 
                          " Customer: " + order.getCustomerId() + 
                          " Value: " + order.getTotalAmount() + 
                          " Timestamp: " + LocalDateTime.now());
    }

    /**
     * HELPER METHODS
     */

    private void validateOrder(Order order) {
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Invalid quantity: " + order.getQuantity());
        }
        
        if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid price: " + order.getPrice());
        }
    }

    private String determineCustomerType(String customerId) {
        // Simulate customer type determination
        List<Order> orders = customerOrders.getOrDefault(customerId, new ArrayList<>());
        if (orders.size() > 10) {
            return "VIP";
        } else if (orders.size() > 5) {
            return "PREMIUM";
        } else {
            return "STANDARD";
        }
    }

    private BigDecimal calculateDiscount(Order order, String customerType) {
        switch (customerType) {
            case "VIP":
                return order.getTotalAmount().multiply(BigDecimal.valueOf(0.15)); // 15% discount
            case "PREMIUM":
                return order.getTotalAmount().multiply(BigDecimal.valueOf(0.10)); // 10% discount
            default:
                return BigDecimal.ZERO;
        }
    }

    private LocalDateTime calculateEstimatedDelivery(Order order) {
        if (order.isPriorityOrder()) {
            return LocalDateTime.now().plusDays(1);
        } else {
            return LocalDateTime.now().plusDays(3);
        }
    }

    private int getCustomerOrderCount(String customerId) {
        return customerOrders.getOrDefault(customerId, new ArrayList<>()).size();
    }

    private void logError(Throwable error, Object payload) {
        // Simulate error logging
        System.err.println("ERROR LOG: " + LocalDateTime.now() + " - " + error.getClass().getSimpleName() + 
                          ": " + error.getMessage() + " | Payload: " + payload);
    }

    /**
     * UTILITY METHODS
     */

    public List<Order> getAllOrders() {
        return new ArrayList<>(orderRepository.values());
    }

    public Order getOrder(String orderId) {
        return orderRepository.get(orderId);
    }

    public List<Order> getCustomerOrders(String customerId) {
        return customerOrders.getOrDefault(customerId, new ArrayList<>());
    }

    public void clearRepository() {
        orderRepository.clear();
        customerOrders.clear();
    }
} 