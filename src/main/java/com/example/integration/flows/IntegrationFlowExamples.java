package com.example.integration.flows;

import com.example.integration.model.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.dsl.*;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.http.dsl.Http;
import org.springframework.integration.jms.dsl.Jms;
import org.springframework.integration.mail.dsl.Mail;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;

import jakarta.jms.ConnectionFactory;
import javax.sql.DataSource;
import java.io.File;
import java.time.Duration;
import java.util.concurrent.Executors;

/**
 * Integration Flow Examples using Spring Integration DSL
 * 
 * The DSL (Domain Specific Language) provides a fluent API for defining
 * integration flows in a more readable and maintainable way.
 * 
 * Flow Patterns Demonstrated:
 * 1. Simple Linear Flow
 * 2. Conditional Routing Flow
 * 3. Scatter-Gather Flow
 * 4. Content-Based Router Flow
 * 5. File Processing Flow
 * 6. HTTP Integration Flow
 * 7. Database Integration Flow
 * 8. Error Handling Flow
 * 9. Aggregation Flow
 * 10. Parallel Processing Flow
 */
@Configuration
@EnableIntegration
public class IntegrationFlowExamples {

    /**
     * SIMPLE LINEAR FLOW
     * Basic flow: input -> transform -> filter -> output
     */
    @Bean
    public IntegrationFlow simpleOrderProcessingFlow() {
        return IntegrationFlow.from("simpleOrderInput")
                .transform(Order.class, order -> {
                    System.out.println("Processing order: " + order.getId());
                    order.setStatus(Order.OrderStatus.PROCESSING);
                    return order;
                })
                .filter(Order.class, Order::isHighValue)
                .handle(Order.class, (order, headers) -> {
                    System.out.println("High-value order processed: " + order.getId());
                    return null;
                })
                .get();
    }

    /**
     * CONDITIONAL ROUTING FLOW
     * Routes messages based on content using conditional logic
     */
    @Bean
    public IntegrationFlow conditionalRoutingFlow() {
        return IntegrationFlow.from("conditionalInput")
                .<Order, String>route(Order::getPriority, 
                    mapping -> mapping
                        .subFlowMapping("HIGH", sf -> sf
                            .channel("priorityProcessingChannel")
                            .handle((p, h) -> {
                                System.out.println("High priority processing: " + p);
                                return p;
                            }))
                        .subFlowMapping("URGENT", sf -> sf
                            .channel("urgentProcessingChannel")
                            .handle((p, h) -> {
                                System.out.println("Urgent processing: " + p);
                                return p;
                            }))
                        .defaultOutputToParentFlow())
                .channel("standardProcessingChannel")
                .handle((p, h) -> {
                    System.out.println("Standard processing: " + p);
                    return p;
                })
                .get();
    }

    /**
     * SCATTER-GATHER FLOW
     * Sends message to multiple processors and gathers results
     * 
     * NOTE: Temporarily disabled due to method resolution ambiguity in Spring Integration 6.x
     * The outputProcessor lambda causes ambiguous method matching with String class methods
     */
    /*
    @Bean
    public IntegrationFlow scatterGatherFlow() {
        return IntegrationFlow.from("scatterGatherInput")
                .scatterGather(
                    scatterer -> scatterer
                        .recipientFlow(f -> f.channel("validationProcessor"))
                        .recipientFlow(f -> f.channel("enrichmentProcessor"))
                        .recipientFlow(f -> f.channel("auditProcessor")),
                    gatherer -> gatherer
                        .releaseStrategy(group -> group.size() == 3)
                        .correlationStrategy(message -> message.getHeaders().get("correlationId"))
                        .outputProcessor(group -> {
                            System.out.println("Gathered " + group.size() + " results");
                            return group.getOne().getPayload();
                        }))
                .handle("resultHandler")
                .get();
    }
    */

    /**
     * CONTENT-BASED ROUTER FLOW
     * Routes based on message content with multiple conditions
     */
    @Bean
    public IntegrationFlow contentBasedRouterFlow() {
        return IntegrationFlow.from("routerInput")
                .<Order, String>route(order -> {
                    if (order.getTotalAmount().doubleValue() > 10000) {
                        return "vip";
                    } else if (order.getTotalAmount().doubleValue() > 1000) {
                        return "premium";
                    } else {
                        return "standard";
                    }
                }, mapping -> mapping
                    .channelMapping("vip", "vipOrderChannel")
                    .channelMapping("premium", "premiumOrderChannel")
                    .channelMapping("standard", "standardOrderChannel"))
                .get();
    }

    /**
     * FILE PROCESSING FLOW
     * Complete file processing pipeline with error handling
     */
    @Bean
    public IntegrationFlow fileProcessingFlow() {
        return IntegrationFlow
                .from(Files.inboundAdapter(new File("./input"))
                        .patternFilter("*.json")
                        .autoCreateDirectory(true),
                    e -> e.poller(Pollers.fixedDelay(Duration.ofSeconds(5))))
                .transform(File.class, file -> {
                    // Simulate file content processing
                    System.out.println("Processing file: " + file.getName());
                    return file.getName();
                })
                .filter(String.class, filename -> filename.contains("order"))
                .enrichHeaders(h -> h.header("processedTime", System.currentTimeMillis()))
                .wireTap("auditChannel")
                .handle(Files.outboundAdapter(new File("./processed"))
                        .autoCreateDirectory(true))
                .get();
    }

    /**
     * HTTP INTEGRATION FLOW
     * HTTP request/response processing with transformation
     */
    @Bean
    public IntegrationFlow httpIntegrationFlow() {
        return IntegrationFlow
                .from(Http.inboundGateway("/api/orders")
                        .requestMapping(m -> m.methods(org.springframework.http.HttpMethod.POST))
                        .requestPayloadType(Order.class))
                .transform(Order.class, order -> {
                    order.setStatus(Order.OrderStatus.VALIDATED);
                    return order;
                })
                .filter(Order.class, order -> order.getQuantity() > 0)
                .enrichHeaders(h -> h.header("processedBy", "http-flow"))
                .handle(Order.class, (order, headers) -> {
                    System.out.println("HTTP processed order: " + order.getId());
                    return MessageBuilder.withPayload("Order processed successfully")
                            .setHeader("orderId", order.getId())
                            .build();
                })
                .get();
    }

    /**
     * DATABASE INTEGRATION FLOW
     * Database polling and processing flow
     * 
     * NOTE: JDBC DSL was removed in Spring Integration 6.x
     * Use JdbcPollingChannelAdapter and JdbcMessageHandler beans instead
     * (See ChannelAdapterExamples.java for programmatic approach)
     */
    // Commented out - JDBC DSL not available in Spring Integration 6.x
    /*
    @Bean
    public IntegrationFlow databaseIntegrationFlow(DataSource dataSource) {
        return IntegrationFlow
                .from(Jdbc.inboundChannelAdapter(dataSource)
                        .query("SELECT * FROM orders WHERE status = 'NEW'")
                        .updateSql("UPDATE orders SET status = 'PROCESSING' WHERE id = :id"),
                    e -> e.poller(Pollers.fixedDelay(Duration.ofSeconds(30))))
                .transform("payload[id]") // Extract ID from result set
                .filter(String.class, id -> id != null && !id.isEmpty())
                .enrich(e -> e.requestChannel("orderEnrichmentChannel")
                        .propertyExpression("customer", "payload.customerId"))
                .handle(Jdbc.outboundChannelAdapter(dataSource)
                        .update("UPDATE orders SET status = 'COMPLETED' WHERE id = :payload"))
                .get();
    }
    */

    /**
     * ERROR HANDLING FLOW
     * Comprehensive error handling with retry and dead letter queue
     */
    @Bean
    public IntegrationFlow errorHandlingFlow() {
        org.springframework.integration.handler.advice.RequestHandlerRetryAdvice retryAdvice = 
            new org.springframework.integration.handler.advice.RequestHandlerRetryAdvice();
        retryAdvice.setRetryTemplate(retryTemplate());
        
        return IntegrationFlow.from("errorProneInput")
                .handle(Order.class, (order, headers) -> {
                    // Simulate processing that might fail
                    if (order.getQuantity() < 0) {
                        throw new IllegalArgumentException("Invalid quantity: " + order.getQuantity());
                    }
                    return order;
                }, e -> e.advice(retryAdvice))
                .get();
    }

    /**
     * ERROR RECOVERY FLOW
     * Handles errors from the main processing flow
     */
    @Bean
    public IntegrationFlow errorRecoveryFlow() {
        return IntegrationFlow.from("errorChannel")
                .transform(org.springframework.messaging.support.ErrorMessage.class, 
                    errorMessage -> {
                        System.err.println("Error occurred: " + errorMessage.getPayload().getMessage());
                        return errorMessage.getOriginalMessage();
                    })
                .channel("deadLetterChannel")
                .get();
    }

    /**
     * AGGREGATION FLOW
     * Aggregates multiple related messages into single message
     */
    @Bean
    public IntegrationFlow aggregationFlow() {
        return IntegrationFlow.from("aggregationInput")
                .aggregate(a -> a
                    .correlationExpression("headers['customerId']")
                    .releaseExpression("size() == 5 || timeout")
                    .groupTimeout(10000L) // 10 seconds in milliseconds
                    .sendPartialResultOnExpiry(true))
                .transform(java.util.List.class, orders -> {
                    System.out.println("Aggregated " + orders.size() + " orders");
                    return orders;
                })
                .handle(java.util.List.class, (orders, headers) -> {
                    System.out.println("Batch order processor handling: " + orders.size() + " orders");
                    return null;
                })
                .get();
    }

    /**
     * PARALLEL PROCESSING FLOW
     * Processes messages in parallel using executor
     */
    @Bean
    public IntegrationFlow parallelProcessingFlow() {
        return IntegrationFlow.from("parallelInput")
                .channel(c -> c.executor(Executors.newFixedThreadPool(10)))
                .transform(Order.class, order -> {
                    // Simulate processing time
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    System.out.println("Processed by thread: " + Thread.currentThread().getName());
                    return order;
                })
                .handle(Order.class, (order, headers) -> {
                    System.out.println("Parallel processor completed for order: " + order.getId());
                    return null;
                })
                .get();
    }

    /**
     * PUBLISH-SUBSCRIBE FLOW
     * Publishes message to multiple subscribers
     */
    @Bean
    public IntegrationFlow publishSubscribeFlow() {
        return IntegrationFlow.from("publishInput")
                .publishSubscribeChannel(c -> c
                    .subscribe(f -> f
                        .handle(Order.class, (order, headers) -> {
                            System.out.println("Audit service: " + order.getId());
                            return null;
                        }))
                    .subscribe(f -> f
                        .filter(Order.class, Order::isHighValue)
                        .handle(Order.class, (order, headers) -> {
                            System.out.println("Alert service: High-value order " + order.getId());
                            return null;
                        }))
                    .subscribe(f -> f
                        .transform(Order.class, Order::toString)
                        .handle(String.class, (orderStr, headers) -> {
                            System.out.println("Log service: " + orderStr);
                            return null;
                        })))
                .get();
    }

    /**
     * JMS INTEGRATION FLOW
     * JMS message processing with transformation
     * 
     * NOTE: Commented out - requires running Artemis/JMS broker
     * To enable: Start an Artemis broker and uncomment this method
     */
    /*
    @Bean
    public IntegrationFlow jmsIntegrationFlow(ConnectionFactory connectionFactory) {
        return IntegrationFlow
                .from(Jms.messageDrivenChannelAdapter(connectionFactory)
                        .destination("order.queue"))
                .transform(String.class, message -> {
                    System.out.println("Received JMS message: " + message);
                    return message;
                })
                .filter(String.class, message -> !message.isEmpty())
                .handle(Jms.outboundAdapter(connectionFactory)
                        .destination("processed.queue"))
                .get();
    }
    */

    /**
     * EMAIL PROCESSING FLOW
     * Email processing with attachment handling
     * 
     * NOTE: Commented out - requires email credentials
     * To enable: Configure email credentials and uncomment this method
     */
    /*
    @Bean
    public IntegrationFlow emailProcessingFlow() {
        return IntegrationFlow
                .from(Mail.imapInboundAdapter("imap://user:pass@host/INBOX")
                        .shouldMarkMessagesAsRead(true),
                    e -> e.poller(Pollers.fixedDelay(Duration.ofMinutes(5))))
                .transform(jakarta.mail.Message.class, message -> {
                    try {
                        return message.getContent().toString();
                    } catch (Exception e) {
                        return "Error reading email content";
                    }
                })
                .filter(String.class, content -> content.contains("order"))
                .handle(String.class, (content, headers) -> {
                    System.out.println("Email processor handling content: " + content.substring(0, Math.min(50, content.length())));
                    return null;
                })
                .get();
    }
    */

    /**
     * BATCH PROCESSING FLOW
     * Processes messages in batches
     */
    @Bean
    public IntegrationFlow batchProcessingFlow() {
        return IntegrationFlow.from("batchInput")
                .aggregate(a -> a
                    .correlationExpression("1") // Group all messages
                    .releaseExpression("size() >= 10 || timeout")
                    .groupTimeout(30000L)) // 30 seconds in milliseconds
                .transform(java.util.List.class, batch -> {
                    System.out.println("Processing batch of " + batch.size() + " items");
                    // Process batch
                    return "Batch processed: " + batch.size() + " items";
                })
                .handle(String.class, (result, headers) -> {
                    System.out.println("Batch result handler: " + result);
                    return null;
                })
                .get();
    }

    /**
     * Helper method for retry template
     */
    private org.springframework.retry.support.RetryTemplate retryTemplate() {
        org.springframework.retry.support.RetryTemplate retryTemplate = new org.springframework.retry.support.RetryTemplate();
        org.springframework.retry.policy.SimpleRetryPolicy retryPolicy = new org.springframework.retry.policy.SimpleRetryPolicy();
        retryPolicy.setMaxAttempts(3);
        retryTemplate.setRetryPolicy(retryPolicy);
        return retryTemplate;
    }
} 