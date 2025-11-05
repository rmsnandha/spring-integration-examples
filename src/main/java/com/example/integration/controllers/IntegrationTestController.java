package com.example.integration.controllers;

import com.example.integration.gateways.MessagingGateways;
import com.example.integration.model.Order;
import com.example.integration.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;

/**
 * REST Controller for testing Spring Integration flows
 * 
 * This controller provides HTTP endpoints to test various integration patterns:
 * 1. Gateway Testing
 * 2. Channel Testing
 * 3. Flow Testing
 * 4. Error Handling Testing
 * 5. Batch Processing Testing
 */
@RestController
@RequestMapping("/api/integration")
@CrossOrigin(origins = "*")
public class IntegrationTestController {

    @Autowired
    private MessagingGateways messagingGateways;

    @Autowired
    private OrderService orderService;

    @Autowired
    private MessageChannel simpleOrderInput;

    @Autowired
    private MessageChannel conditionalInput;

    @Autowired
    private MessageChannel routerInput;

    @Autowired
    private MessageChannel aggregationInput;

    @Autowired
    private MessageChannel batchInput;

    /**
     * BASIC GATEWAY TESTING
     */

    @PostMapping("/order/process")
    public ResponseEntity<String> processOrder(@RequestBody Order order) {
        try {
            messagingGateways.processOrder(order);
            return ResponseEntity.ok("Order sent for processing: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing order: " + e.getMessage());
        }
    }

    @PostMapping("/order/validate")
    public ResponseEntity<Order> validateOrder(@RequestBody Order order) {
        try {
            Order validatedOrder = messagingGateways.validateOrder(order);
            return ResponseEntity.ok(validatedOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/order/process-async")
    public ResponseEntity<String> processOrderAsync(@RequestBody Order order) {
        try {
            Future<Order> future = messagingGateways.processOrderAsync(order);
            return ResponseEntity.ok("Order sent for async processing: " + order.getId() + 
                                   ". Check status later.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing order: " + e.getMessage());
        }
    }

    @PostMapping("/order/with-headers")
    public ResponseEntity<String> processOrderWithHeaders(
            @RequestBody Order order,
            @RequestParam(defaultValue = "NORMAL") String priority,
            @RequestParam(defaultValue = "REST-API") String source) {
        try {
            messagingGateways.processOrderWithHeaders(order, priority, source);
            return ResponseEntity.ok("Order processed with headers: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing order: " + e.getMessage());
        }
    }

    /**
     * TRANSFORMATION TESTING
     */

    @PostMapping("/order/convert-to-string")
    public ResponseEntity<String> convertOrderToString(@RequestBody Order order) {
        try {
            String result = messagingGateways.convertOrderToString(order);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error converting order: " + e.getMessage());
        }
    }

    /**
     * FILTERING TESTING
     */

    @PostMapping("/order/filter-valid")
    public ResponseEntity<Order> filterValidOrder(@RequestBody Order order) {
        try {
            Order filteredOrder = messagingGateways.filterValidOrder(order);
            return ResponseEntity.ok(filteredOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * ROUTING TESTING
     */

    @PostMapping("/order/route")
    public ResponseEntity<String> routeOrder(
            @RequestBody Order order,
            @RequestParam String routingKey) {
        try {
            messagingGateways.routeOrder(order, routingKey);
            return ResponseEntity.ok("Order routed successfully: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error routing order: " + e.getMessage());
        }
    }

    /**
     * FLOW TESTING
     */

    @PostMapping("/flow/simple")
    public ResponseEntity<String> testSimpleFlow(@RequestBody Order order) {
        try {
            simpleOrderInput.send(MessageBuilder.withPayload(order).build());
            return ResponseEntity.ok("Order sent to simple flow: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error in simple flow: " + e.getMessage());
        }
    }

    @PostMapping("/flow/conditional")
    public ResponseEntity<String> testConditionalFlow(@RequestBody Order order) {
        try {
            conditionalInput.send(MessageBuilder.withPayload(order).build());
            return ResponseEntity.ok("Order sent to conditional flow: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error in conditional flow: " + e.getMessage());
        }
    }

    @PostMapping("/flow/router")
    public ResponseEntity<String> testRouterFlow(@RequestBody Order order) {
        try {
            routerInput.send(MessageBuilder.withPayload(order).build());
            return ResponseEntity.ok("Order sent to router flow: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error in router flow: " + e.getMessage());
        }
    }

    /**
     * BATCH PROCESSING TESTING
     */

    @PostMapping("/batch/process")
    public ResponseEntity<String> processBatchOrders(@RequestBody List<Order> orders) {
        try {
            messagingGateways.processBatchOrders(orders);
            return ResponseEntity.ok("Batch of " + orders.size() + " orders sent for processing");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing batch: " + e.getMessage());
        }
    }

    @PostMapping("/aggregation/test")
    public ResponseEntity<String> testAggregation(@RequestBody List<Order> orders) {
        try {
            for (Order order : orders) {
                aggregationInput.send(MessageBuilder.withPayload(order)
                    .setHeader("customerId", order.getCustomerId())
                    .build());
            }
            return ResponseEntity.ok("Orders sent for aggregation: " + orders.size());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error in aggregation: " + e.getMessage());
        }
    }

    /**
     * ERROR HANDLING TESTING
     */

    @PostMapping("/error/risky-order")
    public ResponseEntity<String> processRiskyOrder(@RequestBody Order order) {
        try {
            // Intentionally make order risky by setting invalid quantity
            order.setQuantity(-1);
            Order result = messagingGateways.processRiskyOrder(order);
            return ResponseEntity.ok("Risky order processed: " + result.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Expected error occurred: " + e.getMessage());
        }
    }

    /**
     * FILE PROCESSING TESTING
     */

    @PostMapping("/file/write-order")
    public ResponseEntity<String> writeOrderToFile(@RequestBody Order order) {
        try {
            messagingGateways.writeOrderToFile(order);
            return ResponseEntity.ok("Order written to file: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error writing to file: " + e.getMessage());
        }
    }

    /**
     * DATABASE TESTING
     */

    @PostMapping("/database/persist")
    public ResponseEntity<String> persistOrder(@RequestBody Order order) {
        try {
            messagingGateways.persistOrder(order);
            return ResponseEntity.ok("Order persisted to database: " + order.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error persisting order: " + e.getMessage());
        }
    }

    /**
     * AUDIT TESTING
     */

    @PostMapping("/audit")
    public ResponseEntity<String> auditOrder(
            @RequestBody Order order,
            @RequestParam String action) {
        try {
            messagingGateways.auditOrder(order, action);
            return ResponseEntity.ok("Order audited: " + order.getId() + " - " + action);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error auditing order: " + e.getMessage());
        }
    }

    /**
     * SAMPLE DATA GENERATION
     */

    @GetMapping("/sample/order")
    public ResponseEntity<Order> generateSampleOrder() {
        Order order = new Order();
        order.setId("ORD-" + UUID.randomUUID().toString().substring(0, 8));
        order.setCustomerId("CUST-" + (new Random().nextInt(1000) + 1));
        order.setProductName("Product-" + (new Random().nextInt(100) + 1));
        order.setQuantity(new Random().nextInt(10) + 1);
        order.setPrice(BigDecimal.valueOf(new Random().nextDouble() * 1000 + 10).setScale(2, BigDecimal.ROUND_HALF_UP));
        
        String[] priorities = {"LOW", "NORMAL", "HIGH", "URGENT"};
        order.setPriority(priorities[new Random().nextInt(priorities.length)]);
        
        return ResponseEntity.ok(order);
    }

    @GetMapping("/sample/orders/{count}")
    public ResponseEntity<List<Order>> generateSampleOrders(@PathVariable int count) {
        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            orders.add(generateSampleOrder().getBody());
        }
        return ResponseEntity.ok(orders);
    }

    /**
     * STATUS AND MONITORING
     */

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getIntegrationStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("totalOrders", orderService.getAllOrders().size());
        status.put("timestamp", new Date());
        status.put("status", "RUNNING");
        
        return ResponseEntity.ok(status);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<Order> getOrder(@PathVariable String orderId) {
        Order order = orderService.getOrder(orderId);
        if (order != null) {
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/customer/{customerId}/orders")
    public ResponseEntity<List<Order>> getCustomerOrders(@PathVariable String customerId) {
        return ResponseEntity.ok(orderService.getCustomerOrders(customerId));
    }

    @DeleteMapping("/orders/clear")
    public ResponseEntity<String> clearOrders() {
        orderService.clearRepository();
        return ResponseEntity.ok("All orders cleared");
    }

    /**
     * TESTING UTILITIES
     */

    @PostMapping("/test/load")
    public ResponseEntity<String> loadTest(
            @RequestParam(defaultValue = "100") int orderCount,
            @RequestParam(defaultValue = "simple") String flow) {
        
        try {
            for (int i = 0; i < orderCount; i++) {
                Order order = generateSampleOrder().getBody();
                
                switch (flow) {
                    case "simple":
                        messagingGateways.processOrder(order);
                        break;
                    case "validation":
                        messagingGateways.validateOrder(order);
                        break;
                    case "async":
                        messagingGateways.processOrderAsync(order);
                        break;
                    default:
                        messagingGateways.processOrder(order);
                }
                
                // Small delay to avoid overwhelming the system
                Thread.sleep(10);
            }
            
            return ResponseEntity.ok("Load test completed: " + orderCount + " orders processed via " + flow + " flow");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Load test failed: " + e.getMessage());
        }
    }
} 