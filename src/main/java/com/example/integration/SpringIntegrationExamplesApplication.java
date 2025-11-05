package com.example.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.config.EnableIntegration;

/**
 * Main Spring Boot Application class for Spring Integration Examples
 * 
 * This application demonstrates various Spring Integration patterns including:
 * - Message Channels (Point-to-Point, Publish-Subscribe)
 * - Message Endpoints (Service Activator, Router, Filter, Transformer)
 * - Messaging Gateways
 * - Channel Adapters (File, HTTP, JMS, Database)
 * - Message Routers and Splitters
 * - Message Aggregators and Correlation
 * - Integration Flows using DSL
 * - Error Handling
 * - Message Store and Claim Check patterns
 */
@SpringBootApplication
@EnableIntegration
@IntegrationComponentScan(basePackages = "com.example.integration")
public class SpringIntegrationExamplesApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringIntegrationExamplesApplication.class, args);
        System.out.println("\n=== Spring Integration Examples Application Started ===");
        System.out.println("Available endpoints:");
        System.out.println("- File Integration: Check input/output folders");
        System.out.println("- HTTP Integration: POST to http://localhost:8080/api/process");
        System.out.println("- Web Controller: http://localhost:8080/demo");
        System.out.println("- H2 Console: http://localhost:8080/h2-console");
        System.out.println("=========================================================\n");
    }
} 