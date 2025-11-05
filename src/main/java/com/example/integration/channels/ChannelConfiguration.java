package com.example.integration.channels;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.ExecutorChannel;
import org.springframework.integration.channel.PriorityChannel;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.integration.channel.QueueChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.support.channel.BeanFactoryChannelResolver;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.PollableChannel;
import org.springframework.messaging.SubscribableChannel;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Comparator;

/**
 * Configuration class demonstrating different types of Message Channels in Spring Integration
 * 
 * Channel Types Demonstrated:
 * 1. DirectChannel - Point-to-Point, synchronous
 * 2. QueueChannel - Point-to-Point, asynchronous, buffered
 * 3. PublishSubscribeChannel - Publish-Subscribe pattern
 * 4. PriorityChannel - Message prioritization
 * 5. ExecutorChannel - Asynchronous execution with thread pool
 */
@Configuration
@EnableIntegration
public class ChannelConfiguration {

    /**
     * DirectChannel - Default channel type in Spring Integration
     * - Point-to-Point semantic
     * - Synchronous message delivery
     * - Single subscriber receives each message
     * - Load balancing when multiple subscribers
     */
    @Bean
    public MessageChannel directChannel() {
        return new DirectChannel();
    }

    /**
     * QueueChannel - Buffered Point-to-Point channel
     * - Asynchronous message delivery
     * - Messages stored in queue until consumed
     * - Single subscriber receives each message
     * - Useful for decoupling producer and consumer
     */
    @Bean
    public PollableChannel queueChannel() {
        return new QueueChannel(100); // Capacity of 100 messages
    }

    /**
     * PublishSubscribeChannel - Broadcast channel
     * - Publish-Subscribe semantic
     * - All subscribers receive every message
     * - Synchronous by default
     * - Useful for event notification patterns
     */
    @Bean
    public SubscribableChannel publishSubscribeChannel() {
        return new PublishSubscribeChannel();
    }

    /**
     * Asynchronous PublishSubscribeChannel with TaskExecutor
     * - All subscribers receive messages asynchronously
     * - Non-blocking message publishing
     */
    @Bean
    public SubscribableChannel asyncPublishSubscribeChannel() {
        return new PublishSubscribeChannel(taskExecutor());
    }

    /**
     * PriorityChannel - Messages ordered by priority
     * - Messages consumed based on priority comparator
     * - Higher priority messages processed first
     * - Useful for critical message processing
     */
    @Bean
    public PollableChannel priorityChannel() {
        return new PriorityChannel(50, messageComparator());
    }

    /**
     * ExecutorChannel - Asynchronous point-to-point with thread pool
     * - Each message handled in separate thread
     * - Non-blocking message sending
     * - Configurable thread pool
     */
    @Bean
    public MessageChannel executorChannel() {
        return new ExecutorChannel(taskExecutor());
    }

    /**
     * TaskExecutor for asynchronous channels
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("integration-");
        executor.initialize();
        return executor;
    }

    /**
     * Message priority comparator for PriorityChannel
     * Orders messages based on priority header
     */
    private Comparator<org.springframework.messaging.Message<?>> messageComparator() {
        return (msg1, msg2) -> {
            Integer priority1 = (Integer) msg1.getHeaders().get("priority");
            Integer priority2 = (Integer) msg2.getHeaders().get("priority");
            
            // Default priority is 0 if not specified
            priority1 = priority1 != null ? priority1 : 0;
            priority2 = priority2 != null ? priority2 : 0;
            
            // Higher priority values are processed first
            return Integer.compare(priority2, priority1);
        };
    }

    /**
     * BeanFactoryChannelResolver for dynamic channel resolution
     * Allows channels to be resolved by name at runtime
     */
    @Bean
    public BeanFactoryChannelResolver channelResolver() {
        return new BeanFactoryChannelResolver();
    }

    /**
     * Error handling channel
     * Used for processing failed messages
     */
    @Bean
    public MessageChannel errorChannel() {
        return new DirectChannel();
    }

    /**
     * Audit channel for message tracking
     * All important messages sent to this channel for auditing
     */
    @Bean
    public SubscribableChannel auditChannel() {
        return new PublishSubscribeChannel();
    }

    /**
     * Dead letter channel for undeliverable messages
     * Messages that cannot be processed are sent here
     */
    @Bean
    public PollableChannel deadLetterChannel() {
        return new QueueChannel();
    }
} 