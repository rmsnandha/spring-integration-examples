package com.example.integration.adapters;

import com.example.integration.model.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.InboundChannelAdapter;
import org.springframework.integration.annotation.Poller;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.file.FileReadingMessageSource;
import org.springframework.integration.file.FileWritingMessageHandler;
import org.springframework.integration.file.filters.SimplePatternFileListFilter;
import org.springframework.integration.file.support.FileExistsMode;
import org.springframework.integration.http.outbound.HttpRequestExecutingMessageHandler;
import org.springframework.integration.jdbc.JdbcPollingChannelAdapter;
import org.springframework.integration.jdbc.JdbcMessageHandler;
import org.springframework.integration.jms.JmsMessageDrivenEndpoint;
import org.springframework.integration.jms.JmsSendingMessageHandler;
import org.springframework.integration.mail.ImapMailReceiver;
import org.springframework.integration.mail.MailReceivingMessageSource;
import org.springframework.integration.mail.MailSendingMessageHandler;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageHandler;
import org.springframework.web.client.RestTemplate;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import jakarta.jms.ConnectionFactory;
import javax.sql.DataSource;
import java.io.File;
import java.util.Properties;

/**
 * Configuration class demonstrating Channel Adapters in Spring Integration
 * 
 * Channel Adapters connect external systems to message channels:
 * 1. Inbound Channel Adapters - Bring data into integration flows
 * 2. Outbound Channel Adapters - Send data to external systems
 * 
 * Adapter Types Demonstrated:
 * 1. File Adapters - File system integration
 * 2. HTTP Adapters - REST API integration
 * 3. JMS Adapters - Message queue integration
 * 4. Database Adapters - Database integration
 * 5. Mail Adapters - Email integration
 */
@Configuration
@EnableIntegration
public class ChannelAdapterExamples {

    /**
     * FILE ADAPTERS
     */

    /**
     * File Inbound Channel Adapter
     * Polls directory for new files and sends them to a channel
     */
    @Bean
    @InboundChannelAdapter(value = "fileInputChannel", poller = @Poller(fixedDelay = "5000"))
    public MessageSource<File> fileInboundAdapter() {
        FileReadingMessageSource source = new FileReadingMessageSource();
        source.setDirectory(new File("./input"));
        source.setFilter(new SimplePatternFileListFilter("*.txt"));
        source.setAutoCreateDirectory(true);
        return source;
    }

    /**
     * File Outbound Channel Adapter
     * Writes messages to files in specified directory
     */
    @Bean
    @ServiceActivator(inputChannel = "fileOutputChannel")
    public MessageHandler fileOutboundAdapter() {
        FileWritingMessageHandler handler = new FileWritingMessageHandler(new File("./output"));
        handler.setFileExistsMode(FileExistsMode.APPEND);
        handler.setAppendNewLine(true);
        handler.setExpectReply(false);
        handler.setAutoCreateDirectory(true);
        return handler;
    }

    /**
     * CSV File Processor
     * Reads CSV files and converts to Order objects
     */
    @Bean
    @InboundChannelAdapter(value = "csvInputChannel", poller = @Poller(fixedDelay = "10000"))
    public MessageSource<File> csvFileInboundAdapter() {
        FileReadingMessageSource source = new FileReadingMessageSource();
        source.setDirectory(new File("./csv-input"));
        source.setFilter(new SimplePatternFileListFilter("*.csv"));
        source.setAutoCreateDirectory(true);
        return source;
    }

    /**
     * JSON File Outbound Adapter
     * Writes Order objects as JSON files
     */
    @Bean
    @ServiceActivator(inputChannel = "jsonFileOutputChannel")
    public MessageHandler jsonFileOutboundAdapter() {
        FileWritingMessageHandler handler = new FileWritingMessageHandler(new File("./json-output"));
        handler.setFileNameGenerator(message -> {
            Order order = (Order) message.getPayload();
            return "order_" + order.getId() + ".json";
        });
        handler.setAutoCreateDirectory(true);
        return handler;
    }

    /**
     * HTTP ADAPTERS
     */

    /**
     * HTTP Outbound Gateway
     * Sends HTTP requests to external REST APIs
     */
    @Bean
    @ServiceActivator(inputChannel = "httpOutboundChannel")
    public MessageHandler httpOutboundAdapter() {
        HttpRequestExecutingMessageHandler handler = 
            new HttpRequestExecutingMessageHandler("http://localhost:8080/api/external", restTemplate());
        handler.setHttpMethod(org.springframework.http.HttpMethod.POST);
        handler.setExpectedResponseType(String.class);
        return handler;
    }

    /**
     * REST Template for HTTP operations
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * JMS ADAPTERS
     * 
     * NOTE: Commented out - requires running Artemis/JMS broker
     * To enable: Start an Artemis broker and uncomment these methods
     */

    /**
     * JMS Outbound Channel Adapter
     * Sends messages to JMS queues
     */
    /*
    @Bean
    @ServiceActivator(inputChannel = "jmsOutboundChannel")
    public MessageHandler jmsOutboundAdapter(ConnectionFactory connectionFactory) {
        org.springframework.jms.core.JmsTemplate jmsTemplate = 
            new org.springframework.jms.core.JmsTemplate(connectionFactory);
        JmsSendingMessageHandler handler = new JmsSendingMessageHandler(jmsTemplate);
        handler.setDestinationName("order.queue");
        return handler;
    }
    */

    /**
     * JMS Inbound Channel Adapter
     * Receives messages from JMS queues
     */
    /*
    @Bean
    public JmsMessageDrivenEndpoint jmsInboundAdapter(ConnectionFactory connectionFactory) {
        org.springframework.jms.listener.SimpleMessageListenerContainer container = 
            new org.springframework.jms.listener.SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setDestinationName("incoming.queue");
        
        JmsMessageDrivenEndpoint endpoint = new JmsMessageDrivenEndpoint(container, 
            new org.springframework.integration.jms.ChannelPublishingJmsMessageListener());
        endpoint.setOutputChannelName("jmsInputChannel");
        return endpoint;
    }
    */

    /**
     * DATABASE ADAPTERS
     */

    /**
     * JDBC Inbound Channel Adapter
     * Polls database for new records
     * 
     * NOTE: Commented out - has SQL parameter mapping issues in Spring Integration 6.x
     * Enable after configuring proper SQL parameter binding
     */
    /*
    @Bean
    @InboundChannelAdapter(value = "databaseInputChannel", poller = @Poller(fixedDelay = "30000"))
    public MessageSource<Object> jdbcInboundAdapter(DataSource dataSource) {
        JdbcPollingChannelAdapter adapter = new JdbcPollingChannelAdapter(dataSource, 
            "SELECT id, customer_id, product_name, quantity, price, order_date, status FROM orders WHERE status = 'NEW' ORDER BY order_date");
        
        // Configure update per row with proper parameter mapping
        adapter.setUpdatePerRow(true);
        adapter.setUpdateSql("UPDATE orders SET status = 'PROCESSING' WHERE id = :id");
        adapter.setUpdateSqlParameterSourceFactory((item) -> {
            if (item instanceof Order) {
                Order order = (Order) item;
                org.springframework.jdbc.core.namedparam.MapSqlParameterSource params = 
                    new org.springframework.jdbc.core.namedparam.MapSqlParameterSource();
                params.addValue("id", order.getId());
                return params;
            }
            return null;
        });
        
        adapter.setRowMapper((rs, rowNum) -> {
            Order order = new Order();
            order.setId(rs.getString("id"));
            order.setCustomerId(rs.getString("customer_id"));
            order.setProductName(rs.getString("product_name"));
            order.setQuantity(rs.getInt("quantity"));
            order.setPrice(rs.getBigDecimal("price"));
            order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
            order.setStatus(rs.getString("status"));
            return order;
        });
        adapter.setMaxRows(10);
        return adapter;
    }
    */

    /**
     * JDBC Outbound Channel Adapter
     * Inserts/Updates database records
     */
    @Bean
    @ServiceActivator(inputChannel = "databasePersistChannel")
    public MessageHandler jdbcOutboundAdapter(DataSource dataSource) {
        JdbcMessageHandler handler = new JdbcMessageHandler(dataSource,
            "INSERT INTO orders (id, customer_id, product_name, quantity, price, status, order_date) " +
            "VALUES (:payload.id, :payload.customerId, :payload.productName, :payload.quantity, :payload.price, :payload.status, :payload.orderDate)");
        return handler;
    }

    /**
     * MAIL ADAPTERS
     * 
     * NOTE: Commented out - requires valid email credentials
     * To enable: Configure real email credentials and uncomment these methods
     */

    /**
     * IMAP Mail Inbound Adapter
     * Receives emails from IMAP server
     */
    /*
    @Bean
    @InboundChannelAdapter(value = "emailInputChannel", poller = @Poller(fixedDelay = "60000"))
    public MessageSource<Object> imapMailInboundAdapter() {
        // URL format: protocol://username:password@host:port/folder
        ImapMailReceiver receiver = new ImapMailReceiver("imaps://your-email@gmail.com:your-password@imap.gmail.com:993/INBOX");
        
        Properties properties = new Properties();
        properties.setProperty("mail.imap.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.setProperty("mail.imap.socketFactory.fallback", "false");
        properties.setProperty("mail.store.protocol", "imaps");
        properties.setProperty("mail.debug", "true");
        receiver.setJavaMailProperties(properties);
        receiver.setShouldMarkMessagesAsRead(true);
        
        MailReceivingMessageSource source = new MailReceivingMessageSource(receiver);
        return source;
    }
    */

    /**
     * SMTP Mail Outbound Adapter
     * Sends emails via SMTP server
     */
    /*
    @Bean
    @ServiceActivator(inputChannel = "emailOutputChannel")
    public MessageHandler smtpMailOutboundAdapter() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        mailSender.setUsername("your-email@gmail.com");
        mailSender.setPassword("your-password");
        
        Properties properties = new Properties();
        properties.setProperty("mail.smtp.starttls.enable", "true");
        properties.setProperty("mail.smtp.auth", "true");
        mailSender.setJavaMailProperties(properties);
        
        MailSendingMessageHandler handler = new MailSendingMessageHandler(mailSender);
        return handler;
    }
    */

    /**
     * SPECIALIZED ADAPTERS
     */

    /**
     * Order Processing File Adapter
     * Specialized adapter for processing order files
     */
    @Bean
    @InboundChannelAdapter(value = "orderFileChannel", poller = @Poller(fixedDelay = "15000"))
    public MessageSource<File> orderFileAdapter() {
        FileReadingMessageSource source = new FileReadingMessageSource();
        source.setDirectory(new File("./orders"));
        source.setFilter(new SimplePatternFileListFilter("order_*.json"));
        source.setAutoCreateDirectory(true);
        return source;
    }

    /**
     * Audit Log Adapter
     * Writes audit information to log files
     */
    @Bean
    @ServiceActivator(inputChannel = "auditLogChannel")
    public MessageHandler auditLogAdapter() {
        FileWritingMessageHandler handler = new FileWritingMessageHandler(new File("./logs"));
        handler.setFileNameGenerator(message -> "audit_" + System.currentTimeMillis() + ".log");
        handler.setAutoCreateDirectory(true);
        return handler;
    }

    /**
     * Error File Adapter
     * Writes failed messages to error directory
     */
    @Bean
    @ServiceActivator(inputChannel = "errorFileChannel")
    public MessageHandler errorFileAdapter() {
        FileWritingMessageHandler handler = new FileWritingMessageHandler(new File("./errors"));
        handler.setFileNameGenerator(message -> "error_" + System.currentTimeMillis() + ".txt");
        handler.setAutoCreateDirectory(true);
        return handler;
    }

    /**
     * Metrics Adapter
     * Sends metrics to external monitoring system
     */
    @Bean
    @ServiceActivator(inputChannel = "metricsChannel")
    public MessageHandler metricsAdapter() {
        HttpRequestExecutingMessageHandler handler = 
            new HttpRequestExecutingMessageHandler("http://localhost:8080/metrics");
        handler.setHttpMethod(org.springframework.http.HttpMethod.POST);
        handler.setExpectReply(false);
        return handler;
    }

    /**
     * Notification Adapter
     * Sends notifications via webhook
     */
    @Bean
    @ServiceActivator(inputChannel = "notificationChannel")
    public MessageHandler notificationAdapter() {
        HttpRequestExecutingMessageHandler handler = 
            new HttpRequestExecutingMessageHandler("http://localhost:8080/notify");
        handler.setHttpMethod(org.springframework.http.HttpMethod.POST);
        handler.setExpectReply(false);
        return handler;
    }

    /**
     * Archive Adapter
     * Moves processed files to archive directory
     */
    @Bean
    @ServiceActivator(inputChannel = "archiveChannel")
    public MessageHandler archiveAdapter() {
        FileWritingMessageHandler handler = new FileWritingMessageHandler(new File("./archive"));
        handler.setFileExistsMode(FileExistsMode.REPLACE);
        handler.setAutoCreateDirectory(true);
        return handler;
    }
} 