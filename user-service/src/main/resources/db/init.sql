-- User Service Database Initialization Script
-- Database: uber_users
-- PostgreSQL version: 14+

-- Create database (run this manually if needed)
-- CREATE DATABASE uber_users;

-- Connect to the database
-- \c uber_users;

-- Create users table (JPA will handle this with ddl-auto: update, but this is for reference)
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    profile_picture VARCHAR(500),
    date_of_birth DATE,
    street VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),
    preferred_language VARCHAR(10) DEFAULT 'en',
    preferred_payment_method VARCHAR(50),
    rating DECIMAL(3, 2) DEFAULT 0.0,
    total_rides INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_user_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_user_phone ON users(phone);
CREATE INDEX IF NOT EXISTS idx_user_created_at ON users(created_at);
CREATE INDEX IF NOT EXISTS idx_user_city ON users(city);
CREATE INDEX IF NOT EXISTS idx_user_rating ON users(rating);

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create trigger for automatic updated_at update
DROP TRIGGER IF EXISTS update_users_updated_at ON users;
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Insert sample data for testing
INSERT INTO users (email, phone, full_name, profile_picture, date_of_birth, street, city, state, country, postal_code, preferred_language, preferred_payment_method, rating, total_rides)
VALUES
    ('john.doe@example.com', '+11234567890', 'John Doe', 'https://example.com/profiles/john.jpg', '1990-05-15', '123 Main St', 'New York', 'NY', 'USA', '10001', 'en', 'credit_card', 4.8, 150),
    ('jane.smith@example.com', '+11234567891', 'Jane Smith', 'https://example.com/profiles/jane.jpg', '1985-08-22', '456 Oak Ave', 'Los Angeles', 'CA', 'USA', '90001', 'en', 'paypal', 4.9, 200),
    ('bob.johnson@example.com', '+11234567892', 'Bob Johnson', 'https://example.com/profiles/bob.jpg', '1992-03-10', '789 Pine Rd', 'Chicago', 'IL', 'USA', '60601', 'en', 'credit_card', 4.7, 100),
    ('alice.williams@example.com', '+11234567893', 'Alice Williams', 'https://example.com/profiles/alice.jpg', '1988-11-30', '321 Elm St', 'Houston', 'TX', 'USA', '77001', 'en', 'debit_card', 4.95, 250),
    ('charlie.brown@example.com', '+11234567894', 'Charlie Brown', 'https://example.com/profiles/charlie.jpg', '1995-07-04', '654 Maple Dr', 'Phoenix', 'AZ', 'USA', '85001', 'en', 'cash', 4.6, 75)
ON CONFLICT (email) DO NOTHING;

-- Grant necessary permissions (adjust user as needed)
-- GRANT ALL PRIVILEGES ON DATABASE uber_users TO postgres;
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO postgres;

-- Verify data
SELECT COUNT(*) as user_count FROM users;
