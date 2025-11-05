package com.example.integration.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain model representing an Order
 * Used throughout Spring Integration examples
 */
public class Order {
    
    @JsonProperty("id")
    private String id;
    
    @JsonProperty("customerId")
    private String customerId;
    
    @JsonProperty("productName")
    private String productName;
    
    @JsonProperty("quantity")
    private Integer quantity;
    
    @JsonProperty("price")
    private BigDecimal price;
    
    @JsonProperty("status")
    private OrderStatus status;
    
    @JsonProperty("orderDate")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderDate;
    
    @JsonProperty("priority")
    private String priority;

    // Default constructor
    public Order() {
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.NEW;
    }

    // Constructor with required fields
    public Order(String id, String customerId, String productName, Integer quantity, BigDecimal price) {
        this();
        this.id = id;
        this.customerId = customerId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    // Helper methods
    public BigDecimal getTotalAmount() {
        return price != null && quantity != null ? 
            price.multiply(BigDecimal.valueOf(quantity)) : BigDecimal.ZERO;
    }

    public boolean isHighValue() {
        return getTotalAmount().compareTo(BigDecimal.valueOf(1000)) > 0;
    }

    public boolean isPriorityOrder() {
        return "HIGH".equalsIgnoreCase(priority) || "URGENT".equalsIgnoreCase(priority);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", customerId='" + customerId + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", status=" + status +
                ", orderDate=" + orderDate +
                ", priority='" + priority + '\'' +
                ", totalAmount=" + getTotalAmount() +
                '}';
    }

    public enum OrderStatus {
        NEW, VALIDATED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }
} 