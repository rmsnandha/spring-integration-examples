package com.example.integration.config;

import org.apache.activemq.artemis.jms.client.ActiveMQJMSConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.QueueChannel;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.integration.config.GlobalChannelInterceptor;
import org.springframework.integration.handler.LoggingHandler;
import org.springframework.integration.support.channel.HeaderChannelRegistry;
import org.springframework.integration.support.locks.DefaultLockRegistry;
import org.springframework.integration.support.locks.LockRegistry;
import org.springframework.integration.transformer.HeaderEnricher;
import org.springframework.integration.transformer.support.HeaderValueMessageProcessor;
import org.springframework.integration.transformer.support.StaticHeaderValueMessageProcessor;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.SubscribableChannel;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.integration.support.MessageBuilder;

import jakarta.jms.ConnectionFactory;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive Integration Configuration
 * 
 * This configuration class demonstrates:
 * 1. Channel Configuration
 * 2. Global Interceptors
 * 3. Error Handling Configuration
 * 4. JMS Configuration
 * 5. Database Configuration
 * 6. Task Executor Configuration
 * 7. Retry Configuration
 * 8. Lock Registry Configuration
 * 9. Header Enrichment Configuration
 * 10. Monitoring and Logging Configuration
 */
@Configuration
@EnableIntegration
@EnableRetry
@EnableAsync
@EnableScheduling
public class IntegrationConfig {

    /**
     * CHANNEL CONFIGURATION
     */

    @Bean("orderProcessingChannel")
    public MessageChannel orderProcessingChannel() {
        return new DirectChannel();
    }

    @Bean("orderValidationChannel")
    public MessageChannel orderValidationChannel() {
        return new DirectChannel();
    }

    // Note: validatedOrderChannel is defined in MessageEndpointsConfiguration.java

    @Bean("orderRoutingChannel")
    public MessageChannel orderRoutingChannel() {
        return new DirectChannel();
    }

    @Bean("valueRoutingChannel")
    public MessageChannel valueRoutingChannel() {
        return new DirectChannel();
    }

    @Bean("filterChannel")
    public MessageChannel filterChannel() {
        return new DirectChannel();
    }

    @Bean("validationFilterChannel")
    public MessageChannel validationFilterChannel() {
        return new DirectChannel();
    }

    @Bean("orderToStringChannel")
    public MessageChannel orderToStringChannel() {
        return new DirectChannel();
    }

    @Bean("stringToOrderChannel")
    public MessageChannel stringToOrderChannel() {
        return new DirectChannel();
    }

    @Bean("enrichChannel")
    public MessageChannel enrichChannel() {
        return new DirectChannel();
    }

    @Bean("splitterChannel")
    public MessageChannel splitterChannel() {
        return new DirectChannel();
    }

    @Bean("broadcastChannel")
    public MessageChannel broadcastChannel() {
        return new PublishSubscribeChannel();
    }

    @Bean("fileInputChannel")
    public MessageChannel fileInputChannel() {
        return new DirectChannel();
    }

    @Bean("fileOutputChannel")
    public MessageChannel fileOutputChannel() {
        return new DirectChannel();
    }

    @Bean("csvInputChannel")
    public MessageChannel csvInputChannel() {
        return new DirectChannel();
    }

    @Bean("jsonFileOutputChannel")
    public MessageChannel jsonFileOutputChannel() {
        return new DirectChannel();
    }

    @Bean("httpOutboundChannel")
    public MessageChannel httpOutboundChannel() {
        return new DirectChannel();
    }

    @Bean("jmsOutboundChannel")
    public MessageChannel jmsOutboundChannel() {
        return new DirectChannel();
    }

    @Bean("jmsInputChannel")
    public MessageChannel jmsInputChannel() {
        return new DirectChannel();
    }

    @Bean("databaseInputChannel")
    public MessageChannel databaseInputChannel() {
        return new DirectChannel();
    }

    @Bean("databasePersistChannel")
    public MessageChannel databasePersistChannel() {
        return new DirectChannel();
    }

    @Bean("emailInputChannel")
    public MessageChannel emailInputChannel() {
        return new DirectChannel();
    }

    @Bean("emailOutputChannel")
    public MessageChannel emailOutputChannel() {
        return new DirectChannel();
    }

    @Bean("orderFileChannel")
    public MessageChannel orderFileChannel() {
        return new DirectChannel();
    }

    @Bean("auditLogChannel")
    public MessageChannel auditLogChannel() {
        return new DirectChannel();
    }

    @Bean("errorFileChannel")
    public MessageChannel errorFileChannel() {
        return new DirectChannel();
    }

    @Bean("metricsChannel")
    public MessageChannel metricsChannel() {
        return new DirectChannel();
    }

    @Bean("notificationChannel")
    public MessageChannel notificationChannel() {
        return new DirectChannel();
    }

    @Bean("archiveChannel")
    public MessageChannel archiveChannel() {
        return new DirectChannel();
    }

    /**
     * ASYNC CHANNELS WITH QUEUE
     */

    @Bean("asyncOrderProcessingChannel")
    public MessageChannel asyncOrderProcessingChannel() {
        return new QueueChannel(100);
    }

    @Bean("aggregatorInputChannel")
    public MessageChannel aggregatorInputChannel() {
        return new DirectChannel();
    }

    @Bean("aggregatedOrderChannel")
    public MessageChannel aggregatedOrderChannel() {
        return new DirectChannel();
    }

    @Bean("batchProcessingChannel")
    public MessageChannel batchProcessingChannel() {
        return new DirectChannel();
    }

    @Bean("retryableChannel")
    public MessageChannel retryableChannel() {
        return new DirectChannel();
    }

    @Bean("retryResultChannel")
    public MessageChannel retryResultChannel() {
        return new DirectChannel();
    }

    @Bean("orderErrorChannel")
    public MessageChannel orderErrorChannel() {
        return new DirectChannel();
    }

    @Bean("customHeaderChannel")
    public MessageChannel customHeaderChannel() {
        return new DirectChannel();
    }

    @Bean("enrichedOrderChannel")
    public MessageChannel enrichedOrderChannel() {
        return new DirectChannel();
    }

    @Bean("riskyOrderChannel")
    public MessageChannel riskyOrderChannel() {
        return new DirectChannel();
    }

    @Bean("orderEnrichmentChannel")
    public MessageChannel orderEnrichmentChannel() {
        return new DirectChannel();
    }

    @Bean("analyticsChannel")
    public MessageChannel analyticsChannel() {
        return new DirectChannel();
    }

    @Bean("reportingChannel")
    public MessageChannel reportingChannel() {
        return new DirectChannel();
    }

    @Bean("reportResultChannel")
    public MessageChannel reportResultChannel() {
        return new DirectChannel();
    }

    @Bean("externalSystemChannel")
    public MessageChannel externalSystemChannel() {
        return new DirectChannel();
    }

    @Bean("crmChannel")
    public MessageChannel crmChannel() {
        return new DirectChannel();
    }

    @Bean("erpChannel")
    public MessageChannel erpChannel() {
        return new DirectChannel();
    }

    @Bean("erpResponseChannel")
    public MessageChannel erpResponseChannel() {
        return new DirectChannel();
    }

    @Bean("paymentChannel")
    public MessageChannel paymentChannel() {
        return new DirectChannel();
    }

    @Bean("paymentResultChannel")
    public MessageChannel paymentResultChannel() {
        return new DirectChannel();
    }

    @Bean("shippingChannel")
    public MessageChannel shippingChannel() {
        return new DirectChannel();
    }

    /**
     * ERROR HANDLING CONFIGURATION
     * Note: auditChannel, errorChannel, and deadLetterChannel are defined in ChannelConfiguration.java
     */

    /**
     * TASK EXECUTOR CONFIGURATION
     */

    @Bean("integrationTaskExecutor")
    public TaskExecutor integrationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("integration-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    /**
     * JMS CONFIGURATION
     * 
     * NOTE: Commented out - requires running Artemis/JMS broker
     * To enable: Start an Artemis broker and uncomment this method
     */

    /*
    @Bean
    public ConnectionFactory connectionFactory() throws Exception {
        ActiveMQJMSConnectionFactory connectionFactory = 
            new ActiveMQJMSConnectionFactory("vm://0");
        return connectionFactory;
    }
    */

    /**
     * DATABASE CONFIGURATION
     */

    @Bean
    public DataSource dataSource() {
        org.springframework.boot.jdbc.DataSourceBuilder<?> dataSourceBuilder = 
            org.springframework.boot.jdbc.DataSourceBuilder.create();
        dataSourceBuilder.driverClassName("org.h2.Driver");
        dataSourceBuilder.url("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        dataSourceBuilder.username("sa");
        dataSourceBuilder.password("");
        return dataSourceBuilder.build();
    }

    /**
     * LOCK REGISTRY FOR DISTRIBUTED PROCESSING
     */

    @Bean
    public LockRegistry lockRegistry() {
        return new DefaultLockRegistry();
    }

    /**
     * GLOBAL CHANNEL INTERCEPTORS
     * 
     * Custom logging interceptor for all channels
     */

    @Bean
    @GlobalChannelInterceptor(patterns = "*Channel")
    public ChannelInterceptor loggingInterceptor() {
        return new ChannelInterceptor() {
            @Override
            public org.springframework.messaging.Message<?> preSend(
                    org.springframework.messaging.Message<?> message, 
                    MessageChannel channel) {
                System.out.println("INTERCEPTOR: Message sent to channel - " + 
                    (channel instanceof DirectChannel ? "DirectChannel" : channel.getClass().getSimpleName()));
                return message;
            }
        };
    }

    @Bean("loggingChannel")
    public MessageChannel loggingChannel() {
        return new DirectChannel();
    }

    @Bean
    public LoggingHandler loggingHandler() {
        LoggingHandler loggingHandler = new LoggingHandler("INFO");
        loggingHandler.setLoggerName("INTEGRATION");
        return loggingHandler;
    }

    /**
     * HEADER ENRICHER CONFIGURATION
     */

    @Bean
    public HeaderEnricher headerEnricher() {
        Map<String, HeaderValueMessageProcessor<String>> headersToAdd = new HashMap<>();
        headersToAdd.put("processing-time", new StaticHeaderValueMessageProcessor<>(String.valueOf(System.currentTimeMillis())));
        headersToAdd.put("source", new StaticHeaderValueMessageProcessor<>("integration-flow"));
        
        HeaderEnricher enricher = new HeaderEnricher(headersToAdd);
        return enricher;
    }

    /**
     * MONITORING CONFIGURATION
     */

    @Bean("monitoringChannel")
    public MessageChannel monitoringChannel() {
        return new PublishSubscribeChannel();
    }

    /**
     * SPECIALIZED CHANNELS FOR FLOW EXAMPLES
     */

    @Bean("simpleOrderInput")
    public MessageChannel simpleOrderInput() {
        return new DirectChannel();
    }

    @Bean("conditionalInput")
    public MessageChannel conditionalInput() {
        return new DirectChannel();
    }

    @Bean("scatterGatherInput")
    public MessageChannel scatterGatherInput() {
        return new DirectChannel();
    }

    @Bean("routerInput")
    public MessageChannel routerInput() {
        return new DirectChannel();
    }

    // Note: vipOrderChannel is defined in MessageEndpointsConfiguration.java

    @Bean("premiumOrderChannel")
    public MessageChannel premiumOrderChannel() {
        return new DirectChannel();
    }

    @Bean("priorityProcessingChannel")
    public MessageChannel priorityProcessingChannel() {
        return new DirectChannel();
    }

    @Bean("urgentProcessingChannel")
    public MessageChannel urgentProcessingChannel() {
        return new DirectChannel();
    }

    @Bean("standardProcessingChannel")
    public MessageChannel standardProcessingChannel() {
        return new DirectChannel();
    }

    @Bean("validationProcessor")
    public MessageChannel validationProcessor() {
        return new DirectChannel();
    }

    @Bean("enrichmentProcessor")
    public MessageChannel enrichmentProcessor() {
        return new DirectChannel();
    }

    @Bean("auditProcessor")
    public MessageChannel auditProcessor() {
        return new DirectChannel();
    }

    @Bean("errorProneInput")
    public MessageChannel errorProneInput() {
        return new DirectChannel();
    }

    @Bean("aggregationInput")
    public MessageChannel aggregationInput() {
        return new DirectChannel();
    }

    @Bean("parallelInput")
    public MessageChannel parallelInput() {
        return new DirectChannel();
    }

    @Bean("publishInput")
    public MessageChannel publishInput() {
        return new DirectChannel();
    }

    @Bean("batchInput")
    public MessageChannel batchInput() {
        return new DirectChannel();
    }

    @Bean("orderAggregationChannel")
    public MessageChannel orderAggregationChannel() {
        return new DirectChannel();
    }

    /**
     * INTEGRATION MONITORING BEAN
     */

    @Bean
    public IntegrationMonitor integrationMonitor() {
        return new IntegrationMonitor();
    }

    /**
     * Inner class for integration monitoring
     */
    public static class IntegrationMonitor {
        public void logMessage(Object payload) {
            System.out.println("MONITOR: Processing message - " + payload.getClass().getSimpleName());
        }
    }
} 