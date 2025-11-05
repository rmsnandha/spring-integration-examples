# Spring Integration Examples

A comprehensive demonstration of Spring Integration core features and integration patterns.

## Overview

This project showcases various Spring Integration patterns and features through practical examples. It demonstrates how to build robust, scalable integration solutions using Spring Integration framework.

## Features Covered

### 1. Message Channels
- **DirectChannel** - Point-to-Point, synchronous messaging
- **QueueChannel** - Point-to-Point, asynchronous with buffering
- **PublishSubscribeChannel** - Broadcast to multiple subscribers
- **PriorityChannel** - Message prioritization
- **ExecutorChannel** - Asynchronous processing with thread pools

### 2. Message Endpoints
- **Service Activator** - Business logic invocation
- **Router** - Message routing based on content
- **Filter** - Message filtering
- **Transformer** - Message transformation
- **Splitter** - Split messages into multiple parts
- **Aggregator** - Combine multiple messages

### 3. Messaging Gateways
- **Simple Gateway** - Fire-and-forget messaging
- **Request-Reply Gateway** - Synchronous communication
- **Asynchronous Gateway** - Non-blocking with Future
- **Header Enrichment** - Adding custom headers
- **Error Handling Gateway** - Error channel specification

### 4. Channel Adapters
- **File Adapters** - File system integration
- **HTTP Adapters** - REST API integration
- **JMS Adapters** - Message queue integration
- **Database Adapters** - Database polling and persistence
- **Mail Adapters** - Email processing

### 5. Integration Flows (DSL)
- **Simple Linear Flow** - Basic transformation pipeline
- **Conditional Routing** - Content-based routing
- **Scatter-Gather** - Parallel processing and aggregation
- **Error Handling Flow** - Comprehensive error management
- **Batch Processing** - Bulk message processing

### 6. Enterprise Integration Patterns
- **Message Router** - Route messages to different destinations
- **Content-Based Router** - Route based on message content
- **Recipient List** - Send to multiple recipients
- **Publish-Subscribe** - Event notification pattern
- **Dead Letter Channel** - Handle undeliverable messages
- **Claim Check** - Handle large messages efficiently

## Project Structure

```
src/
├── main/java/com/example/integration/
│   ├── SpringIntegrationExamplesApplication.java    # Main application
│   ├── model/
│   │   └── Order.java                               # Domain model
│   ├── channels/
│   │   └── ChannelConfiguration.java                # Channel definitions
│   ├── endpoints/
│   │   └── MessageEndpointsConfiguration.java       # Message endpoints
│   ├── gateways/
│   │   └── MessagingGateways.java                   # Gateway interfaces
│   ├── adapters/
│   │   └── ChannelAdapterExamples.java              # Channel adapters
│   ├── flows/
│   │   └── IntegrationFlowExamples.java             # DSL flow examples
│   ├── services/
│   │   └── OrderService.java                        # Business logic
│   ├── config/
│   │   └── IntegrationConfig.java                   # Integration configuration
│   └── controllers/
│       └── IntegrationTestController.java           # REST API for testing
└── resources/
    └── application.properties                       # Configuration
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone or extract the project**
2. **Navigate to project directory**
   ```bash
   cd spring-integration-examples
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

### Testing the Integration Patterns

#### 1. Web Interface
- Visit `http://localhost:8080` for basic information
- Use tools like Postman or curl to test the REST endpoints

#### 2. Generate Sample Data
```bash
curl http://localhost:8080/api/integration/sample/order
```

#### 3. Test Basic Order Processing
```bash
curl -X POST http://localhost:8080/api/integration/order/process \
  -H "Content-Type: application/json" \
  -d '{
    "id": "ORD-001",
    "customerId": "CUST-001",
    "productName": "Laptop",
    "quantity": 2,
    "price": 999.99,
    "priority": "HIGH"
  }'
```

#### 4. Test Order Validation
```bash
curl -X POST http://localhost:8080/api/integration/order/validate \
  -H "Content-Type: application/json" \
  -d '{
    "id": "ORD-002",
    "customerId": "CUST-002",
    "productName": "Phone",
    "quantity": 1,
    "price": 599.99
  }'
```

#### 5. Test Async Processing
```bash
curl -X POST http://localhost:8080/api/integration/order/process-async \
  -H "Content-Type: application/json" \
  -d '{
    "id": "ORD-003",
    "customerId": "CUST-003",
    "productName": "Tablet",
    "quantity": 3,
    "price": 299.99
  }'
```

#### 6. Test Batch Processing
```bash
curl -X POST http://localhost:8080/api/integration/batch/process \
  -H "Content-Type: application/json" \
  -d '[
    {
      "id": "ORD-004",
      "customerId": "CUST-004",
      "productName": "Mouse",
      "quantity": 1,
      "price": 29.99
    },
    {
      "id": "ORD-005",
      "customerId": "CUST-004",
      "productName": "Keyboard",
      "quantity": 1,
      "price": 79.99
    }
  ]'
```

#### 7. Load Testing
```bash
curl -X POST "http://localhost:8080/api/integration/test/load?orderCount=100&flow=simple"
```

### Available REST Endpoints

#### Order Processing
- `POST /api/integration/order/process` - Basic order processing
- `POST /api/integration/order/validate` - Order validation
- `POST /api/integration/order/process-async` - Async processing
- `POST /api/integration/order/with-headers` - Processing with headers

#### Transformation & Filtering
- `POST /api/integration/order/convert-to-string` - Order to string conversion
- `POST /api/integration/order/filter-valid` - Valid order filtering

#### Routing
- `POST /api/integration/order/route` - Message routing

#### Flow Testing
- `POST /api/integration/flow/simple` - Simple flow
- `POST /api/integration/flow/conditional` - Conditional routing flow
- `POST /api/integration/flow/router` - Router flow

#### Batch & Aggregation
- `POST /api/integration/batch/process` - Batch processing
- `POST /api/integration/aggregation/test` - Aggregation testing

#### Error Handling
- `POST /api/integration/error/risky-order` - Error handling test

#### File & Database
- `POST /api/integration/file/write-order` - File writing
- `POST /api/integration/database/persist` - Database persistence

#### Monitoring
- `GET /api/integration/status` - Application status
- `GET /api/integration/orders` - All orders
- `GET /api/integration/orders/{orderId}` - Specific order
- `GET /api/integration/customer/{customerId}/orders` - Customer orders

#### Utilities
- `GET /api/integration/sample/order` - Generate sample order
- `GET /api/integration/sample/orders/{count}` - Generate multiple orders
- `DELETE /api/integration/orders/clear` - Clear all orders
- `POST /api/integration/test/load` - Load testing

### File Processing

The application monitors these directories:
- `./input` - Drop files here for processing
- `./output` - Processed files appear here
- `./errors` - Error files are moved here
- `./archive` - Successfully processed files are archived
- `./logs` - Audit logs

### Database Access

Access H2 console at: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (empty)

### JMS Queues

The application uses embedded ActiveMQ with these queues:
- `order.queue` - Incoming orders
- `processed.queue` - Processed orders
- `incoming.queue` - General incoming messages

## Key Learning Points

### 1. Message Channels
Learn how different channel types affect message flow:
- Synchronous vs Asynchronous processing
- Point-to-Point vs Publish-Subscribe patterns
- Message prioritization and buffering

### 2. Message Endpoints
Understand how to process messages:
- Business logic integration with Service Activators
- Content-based routing with Routers
- Message filtering and transformation
- Message splitting and aggregation

### 3. Integration Flows
Master the DSL approach:
- Fluent API for flow definition
- Conditional logic and routing
- Error handling strategies
- Parallel processing patterns

### 4. Error Handling
Implement robust error handling:
- Retry mechanisms
- Dead letter channels
- Error recovery flows
- Monitoring and alerting

### 5. Performance Optimization
Learn performance best practices:
- Asynchronous processing
- Thread pool configuration
- Message batching
- Resource management

## Integration Patterns Demonstrated

1. **Message Channel** - Decouple message producers and consumers
2. **Message Endpoint** - Connect applications to messaging system
3. **Message Router** - Route messages based on content
4. **Message Translator** - Transform message formats
5. **Message Filter** - Remove unwanted messages
6. **Message Aggregator** - Combine related messages
7. **Message Splitter** - Break composite messages
8. **Publish-Subscribe Channel** - Broadcast to multiple consumers
9. **Dead Letter Channel** - Handle undeliverable messages
10. **Scatter-Gather** - Parallel processing with result collection

## Configuration Highlights

- **Thread Pools**: Configured for optimal performance
- **Retry Logic**: Automatic retry with backoff
- **Error Handling**: Comprehensive error management
- **Monitoring**: Full integration monitoring enabled
- **Database**: H2 in-memory for easy testing
- **JMS**: Embedded ActiveMQ for messaging

## Monitoring and Management

- Spring Boot Actuator endpoints enabled
- Integration graph visualization
- Metrics collection
- Health checks
- Application status monitoring

## Best Practices Demonstrated

1. **Separation of Concerns** - Business logic separated from integration logic
2. **Configuration Management** - Externalized configuration
3. **Error Handling** - Comprehensive error management strategy
4. **Testing** - REST endpoints for easy testing
5. **Monitoring** - Built-in monitoring and health checks
6. **Documentation** - Well-documented code and patterns

## Troubleshooting

### Common Issues

1. **Port 8080 in use**
   - Change server.port in application.properties

2. **File permission issues**
   - Ensure write permissions for input/output directories

3. **Memory issues with large batches**
   - Adjust JVM heap size: `-Xmx2g`

### Logs

Check application logs for detailed processing information:
- Integration flow execution
- Message processing details
- Error information
- Performance metrics

## Further Learning

This project serves as a comprehensive learning resource for:
- Spring Integration fundamentals
- Enterprise Integration Patterns
- Message-driven architecture
- Microservices integration
- Event-driven systems

## Contributing

Feel free to extend this project with:
- Additional integration patterns
- More complex routing scenarios
- Additional adapter types
- Performance optimizations
- Additional test scenarios

## License

This project is for educational purposes and demonstrates Spring Integration capabilities. 