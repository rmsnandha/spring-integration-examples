-- Schema for Spring Integration Examples
-- This script creates tables used in database integration examples

-- Orders table for database polling and persistence examples
CREATE TABLE IF NOT EXISTS orders (
    id VARCHAR(255) PRIMARY KEY,
    customer_id VARCHAR(255) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'NEW',
    priority VARCHAR(20) DEFAULT 'NORMAL',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Audit table for tracking integration events
CREATE TABLE IF NOT EXISTS integration_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    event_data TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    source_system VARCHAR(100),
    user_id VARCHAR(100)
);

-- Error log table for tracking integration errors
CREATE TABLE IF NOT EXISTS integration_errors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    error_type VARCHAR(100) NOT NULL,
    error_message TEXT NOT NULL,
    error_details TEXT,
    source_channel VARCHAR(100),
    failed_payload TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved BOOLEAN DEFAULT FALSE,
    resolution_notes TEXT
);

-- Message store table for claim check pattern
CREATE TABLE IF NOT EXISTS message_store (
    id VARCHAR(255) PRIMARY KEY,
    message_payload CLOB NOT NULL,
    content_type VARCHAR(100),
    created_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expiry_timestamp TIMESTAMP,
    metadata TEXT
);

-- Customer table for enrichment examples
CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(255) PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    customer_type VARCHAR(50) DEFAULT 'STANDARD',
    email VARCHAR(255),
    phone VARCHAR(50),
    address TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Integration metrics table for monitoring
CREATE TABLE IF NOT EXISTS integration_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_name VARCHAR(100) NOT NULL,
    metric_value DECIMAL(10,2) NOT NULL,
    metric_unit VARCHAR(50),
    channel_name VARCHAR(100),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    metadata TEXT
);

-- File processing log table
CREATE TABLE IF NOT EXISTS file_processing_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    processing_status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP,
    error_message TEXT,
    records_processed INTEGER DEFAULT 0
);

-- Insert sample data for testing

-- Sample customers
INSERT INTO customers (customer_id, customer_name, customer_type, email, phone) VALUES
('CUST-001', 'John Doe', 'VIP', 'john.doe@example.com', '+1-555-0101'),
('CUST-002', 'Jane Smith', 'PREMIUM', 'jane.smith@example.com', '+1-555-0102'),
('CUST-003', 'Bob Johnson', 'STANDARD', 'bob.johnson@example.com', '+1-555-0103'),
('CUST-004', 'Alice Brown', 'VIP', 'alice.brown@example.com', '+1-555-0104'),
('CUST-005', 'Charlie Wilson', 'PREMIUM', 'charlie.wilson@example.com', '+1-555-0105');

-- Sample orders for database polling examples
INSERT INTO orders (id, customer_id, product_name, quantity, price, status, priority) VALUES
('ORD-DB-001', 'CUST-001', 'Laptop Pro', 1, 1999.99, 'NEW', 'HIGH'),
('ORD-DB-002', 'CUST-002', 'Wireless Mouse', 2, 49.99, 'NEW', 'NORMAL'),
('ORD-DB-003', 'CUST-003', 'Keyboard', 1, 129.99, 'NEW', 'NORMAL'),
('ORD-DB-004', 'CUST-001', 'Monitor 4K', 2, 599.99, 'NEW', 'HIGH'),
('ORD-DB-005', 'CUST-004', 'Tablet', 1, 799.99, 'NEW', 'URGENT');

-- Sample audit records
INSERT INTO integration_audit (event_type, entity_type, entity_id, event_data, source_system) VALUES
('ORDER_CREATED', 'ORDER', 'ORD-DB-001', '{"action": "created", "amount": 1999.99}', 'INTEGRATION_SYSTEM'),
('ORDER_CREATED', 'ORDER', 'ORD-DB-002', '{"action": "created", "amount": 99.98}', 'INTEGRATION_SYSTEM'),
('CUSTOMER_LOOKUP', 'CUSTOMER', 'CUST-001', '{"action": "lookup", "type": "VIP"}', 'INTEGRATION_SYSTEM');

-- Sample metrics
INSERT INTO integration_metrics (metric_name, metric_value, metric_unit, channel_name) VALUES
('MESSAGES_PROCESSED', 1000, 'COUNT', 'orderProcessingChannel'),
('AVERAGE_PROCESSING_TIME', 250.5, 'MILLISECONDS', 'orderValidationChannel'),
('THROUGHPUT', 45.2, 'MESSAGES_PER_SECOND', 'batchProcessingChannel'),
('ERROR_RATE', 2.1, 'PERCENTAGE', 'errorChannel');

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders(customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_date ON orders(order_date);
CREATE INDEX IF NOT EXISTS idx_audit_timestamp ON integration_audit(timestamp);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON integration_audit(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_errors_timestamp ON integration_errors(timestamp);
CREATE INDEX IF NOT EXISTS idx_metrics_timestamp ON integration_metrics(timestamp);
CREATE INDEX IF NOT EXISTS idx_metrics_channel ON integration_metrics(channel_name);
CREATE INDEX IF NOT EXISTS idx_file_log_status ON file_processing_log(processing_status);

-- Views for common queries

-- View for order summary
CREATE VIEW IF NOT EXISTS order_summary AS
SELECT 
    o.status,
    COUNT(*) as order_count,
    SUM(o.price * o.quantity) as total_value,
    c.customer_type
FROM orders o
JOIN customers c ON o.customer_id = c.customer_id
GROUP BY o.status, c.customer_type;

-- View for daily metrics
CREATE VIEW IF NOT EXISTS daily_metrics AS
SELECT 
    CAST(timestamp AS DATE) as metric_date,
    metric_name,
    AVG(metric_value) as avg_value,
    MAX(metric_value) as max_value,
    MIN(metric_value) as min_value,
    COUNT(*) as measurement_count
FROM integration_metrics
GROUP BY CAST(timestamp AS DATE), metric_name;

-- View for error analysis
CREATE VIEW IF NOT EXISTS error_analysis AS
SELECT 
    error_type,
    source_channel,
    COUNT(*) as error_count,
    COUNT(CASE WHEN resolved = true THEN 1 END) as resolved_count,
    CAST(timestamp AS DATE) as error_date
FROM integration_errors
GROUP BY error_type, source_channel, CAST(timestamp AS DATE);

-- Comments for documentation
COMMENT ON TABLE orders IS 'Main orders table used for database integration examples';
COMMENT ON TABLE integration_audit IS 'Audit trail for all integration events';
COMMENT ON TABLE integration_errors IS 'Error log for integration failures';
COMMENT ON TABLE message_store IS 'Storage for large messages in claim check pattern';
COMMENT ON TABLE customers IS 'Customer data for enrichment examples';
COMMENT ON TABLE integration_metrics IS 'Performance and monitoring metrics';
COMMENT ON TABLE file_processing_log IS 'Log of file processing activities'; 