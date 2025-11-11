-- Initialize PostgreSQL database for Pricing Service
-- Run this script to set up the database with PostGIS extension

-- Create database (run as postgres superuser)
-- CREATE DATABASE uber_pricing;

-- Connect to the database
\c uber_pricing;

-- Enable PostGIS extension for geospatial queries
CREATE EXTENSION IF NOT EXISTS postgis;

-- Verify PostGIS installation
SELECT PostGIS_version();

-- Create pricing_rules table
CREATE TABLE IF NOT EXISTS pricing_rules (
    id BIGSERIAL PRIMARY KEY,
    vehicle_type VARCHAR(50) NOT NULL,
    base_price NUMERIC(10, 2) NOT NULL,
    price_per_km NUMERIC(10, 2) NOT NULL,
    price_per_minute NUMERIC(10, 2) NOT NULL,
    minimum_fare NUMERIC(10, 2) NOT NULL,
    booking_fee NUMERIC(10, 2) NOT NULL,
    valid_from TIMESTAMP NOT NULL,
    valid_to TIMESTAMP NOT NULL,
    city_code VARCHAR(10) NOT NULL,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for pricing_rules
CREATE INDEX IF NOT EXISTS idx_vehicle_type_city ON pricing_rules(vehicle_type, city_code);
CREATE INDEX IF NOT EXISTS idx_valid_dates ON pricing_rules(valid_from, valid_to);
CREATE INDEX IF NOT EXISTS idx_city_code ON pricing_rules(city_code);
CREATE INDEX IF NOT EXISTS idx_active ON pricing_rules(active);

-- Create surge_pricing table
CREATE TABLE IF NOT EXISTS surge_pricing (
    id BIGSERIAL PRIMARY KEY,
    area GEOMETRY(Polygon, 4326),
    current_multiplier NUMERIC(5, 2) NOT NULL,
    demand_level VARCHAR(20) NOT NULL,
    active_drivers INTEGER NOT NULL,
    active_rides INTEGER NOT NULL,
    calculated_at TIMESTAMP NOT NULL,
    city_code VARCHAR(10) NOT NULL,
    area_name VARCHAR(100),
    active BOOLEAN DEFAULT true,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create spatial index for surge_pricing
CREATE INDEX IF NOT EXISTS idx_surge_area ON surge_pricing USING GIST(area);
CREATE INDEX IF NOT EXISTS idx_calculated_at ON surge_pricing(calculated_at);
CREATE INDEX IF NOT EXISTS idx_city_code_surge ON surge_pricing(city_code);
CREATE INDEX IF NOT EXISTS idx_expires_at ON surge_pricing(expires_at);
CREATE INDEX IF NOT EXISTS idx_active_surge ON surge_pricing(active);

-- Insert sample pricing rules for different cities and vehicle types

-- San Francisco (SF) pricing rules
INSERT INTO pricing_rules (vehicle_type, base_price, price_per_km, price_per_minute, minimum_fare, booking_fee, valid_from, valid_to, city_code, active)
VALUES
('SEDAN', 5.00, 1.50, 0.30, 8.00, 2.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true),
('SUV', 8.00, 2.00, 0.40, 12.00, 3.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true),
('PREMIUM', 10.00, 2.50, 0.50, 15.00, 5.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true),
('BIKE', 2.00, 0.80, 0.15, 5.00, 1.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true);

-- New York (NY) pricing rules
INSERT INTO pricing_rules (vehicle_type, base_price, price_per_km, price_per_minute, minimum_fare, booking_fee, valid_from, valid_to, city_code, active)
VALUES
('SEDAN', 6.00, 1.80, 0.35, 9.00, 2.50, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'NY', true),
('SUV', 9.00, 2.30, 0.45, 13.00, 3.50, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'NY', true),
('PREMIUM', 12.00, 3.00, 0.60, 18.00, 6.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'NY', true),
('BIKE', 2.50, 1.00, 0.20, 6.00, 1.50, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'NY', true);

-- Los Angeles (LA) pricing rules
INSERT INTO pricing_rules (vehicle_type, base_price, price_per_km, price_per_minute, minimum_fare, booking_fee, valid_from, valid_to, city_code, active)
VALUES
('SEDAN', 4.50, 1.40, 0.28, 7.50, 1.80, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'LA', true),
('SUV', 7.50, 1.90, 0.38, 11.00, 2.80, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'LA', true),
('PREMIUM', 9.50, 2.40, 0.48, 14.00, 4.50, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'LA', true),
('BIKE', 2.00, 0.75, 0.15, 5.00, 1.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'LA', true);

-- Insert sample surge pricing data for San Francisco

-- Downtown SF (high demand area)
INSERT INTO surge_pricing (area, current_multiplier, demand_level, active_drivers, active_rides, calculated_at, city_code, area_name, expires_at, active)
VALUES
(ST_GeomFromText('POLYGON((-122.42 37.77, -122.38 37.77, -122.38 37.80, -122.42 37.80, -122.42 37.77))', 4326),
 1.5, 'HIGH', 15, 25, CURRENT_TIMESTAMP, 'SF', 'Downtown', CURRENT_TIMESTAMP + INTERVAL '5 minutes', true);

-- Financial District (medium demand)
INSERT INTO surge_pricing (area, current_multiplier, demand_level, active_drivers, active_rides, calculated_at, city_code, area_name, expires_at, active)
VALUES
(ST_GeomFromText('POLYGON((-122.405 37.785, -122.395 37.785, -122.395 37.795, -122.405 37.795, -122.405 37.785))', 4326),
 1.2, 'MEDIUM', 20, 25, CURRENT_TIMESTAMP, 'SF', 'Financial District', CURRENT_TIMESTAMP + INTERVAL '5 minutes', true);

-- Airport area (very high demand)
INSERT INTO surge_pricing (area, current_multiplier, demand_level, active_drivers, active_rides, calculated_at, city_code, area_name, expires_at, active)
VALUES
(ST_GeomFromText('POLYGON((-122.40 37.60, -122.35 37.60, -122.35 37.63, -122.40 37.63, -122.40 37.60))', 4326),
 2.0, 'VERY_HIGH', 8, 20, CURRENT_TIMESTAMP, 'SF', 'SFO Airport', CURRENT_TIMESTAMP + INTERVAL '5 minutes', true);

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for automatic updated_at updates
CREATE TRIGGER update_pricing_rules_updated_at BEFORE UPDATE ON pricing_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_surge_pricing_updated_at BEFORE UPDATE ON surge_pricing
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Create view for active pricing rules
CREATE OR REPLACE VIEW active_pricing_rules AS
SELECT *
FROM pricing_rules
WHERE active = true
  AND CURRENT_TIMESTAMP BETWEEN valid_from AND valid_to;

-- Create view for current surge pricing
CREATE OR REPLACE VIEW current_surge_pricing AS
SELECT *
FROM surge_pricing
WHERE active = true
  AND expires_at > CURRENT_TIMESTAMP;

-- Grant permissions (adjust as needed for your setup)
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO your_app_user;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO your_app_user;

COMMIT;
