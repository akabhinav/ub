-- Driver Service Database Initialization Script
-- Optimized for handling 9 million+ drivers

-- Enable PostGIS extension for geospatial queries
CREATE EXTENSION IF NOT EXISTS postgis;

-- Create sequence for driver IDs if not exists
CREATE SEQUENCE IF NOT EXISTS drivers_id_seq START WITH 1 INCREMENT BY 1;

-- Create drivers table with optimized structure
CREATE TABLE IF NOT EXISTS drivers (
    id BIGINT PRIMARY KEY DEFAULT nextval('drivers_id_seq'),
    user_id BIGINT NOT NULL UNIQUE,
    license_number VARCHAR(50) NOT NULL UNIQUE,
    license_expiry DATE NOT NULL,
    vehicle_id VARCHAR(50),
    vehicle_type VARCHAR(20) NOT NULL,
    vehicle_model VARCHAR(100) NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL UNIQUE,
    vehicle_year INTEGER NOT NULL,
    vehicle_color VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',
    rating DECIMAL(3,2) DEFAULT 0.00,
    total_trips BIGINT DEFAULT 0,
    is_verified BOOLEAN DEFAULT FALSE,
    bank_account_info TEXT,
    current_location GEOMETRY(Point, 4326),
    current_latitude DECIMAL(10,8),
    current_longitude DECIMAL(11,8),
    last_location_update TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create sequence for driver documents
CREATE SEQUENCE IF NOT EXISTS driver_documents_id_seq START WITH 1 INCREMENT BY 1;

-- Create driver_documents table
CREATE TABLE IF NOT EXISTS driver_documents (
    id BIGINT PRIMARY KEY DEFAULT nextval('driver_documents_id_seq'),
    driver_id BIGINT NOT NULL REFERENCES drivers(id) ON DELETE CASCADE,
    document_type VARCHAR(50) NOT NULL,
    document_url TEXT NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP,
    verified_by BIGINT,
    rejection_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- ============================================
-- INDEXES FOR OPTIMAL QUERY PERFORMANCE
-- ============================================

-- Primary lookup indexes
CREATE INDEX IF NOT EXISTS idx_drivers_user_id ON drivers(user_id);
CREATE INDEX IF NOT EXISTS idx_drivers_license_number ON drivers(license_number);
CREATE INDEX IF NOT EXISTS idx_drivers_vehicle_plate ON drivers(vehicle_plate);

-- Status and availability indexes (for finding available drivers)
CREATE INDEX IF NOT EXISTS idx_drivers_status ON drivers(status);
CREATE INDEX IF NOT EXISTS idx_drivers_is_verified ON drivers(is_verified);
CREATE INDEX IF NOT EXISTS idx_drivers_status_verified ON drivers(status, is_verified);

-- Vehicle type indexes
CREATE INDEX IF NOT EXISTS idx_drivers_vehicle_type ON drivers(vehicle_type);
CREATE INDEX IF NOT EXISTS idx_drivers_status_vehicle_type ON drivers(status, vehicle_type);
CREATE INDEX IF NOT EXISTS idx_drivers_status_vehicle_verified ON drivers(status, vehicle_type, is_verified);

-- Composite index for common query patterns (CRITICAL for 9M+ drivers)
CREATE INDEX IF NOT EXISTS idx_drivers_availability_lookup
    ON drivers(status, is_verified, vehicle_type)
    WHERE status = 'AVAILABLE' AND is_verified = TRUE;

-- Time-based indexes
CREATE INDEX IF NOT EXISTS idx_drivers_created_at ON drivers(created_at);
CREATE INDEX IF NOT EXISTS idx_drivers_last_location_update ON drivers(last_location_update);

-- ============================================
-- GEOSPATIAL INDEXES (PostGIS)
-- ============================================

-- CRITICAL: Spatial index using GIST for fast geospatial queries
-- This index is essential for efficient nearby driver searches with millions of records
CREATE INDEX IF NOT EXISTS idx_drivers_current_location_gist
    ON drivers USING GIST(current_location);

-- Partial spatial index for available drivers only (optimization)
CREATE INDEX IF NOT EXISTS idx_drivers_available_location_gist
    ON drivers USING GIST(current_location)
    WHERE status = 'AVAILABLE' AND is_verified = TRUE AND current_location IS NOT NULL;

-- Coordinate indexes for direct latitude/longitude queries
CREATE INDEX IF NOT EXISTS idx_drivers_coordinates ON drivers(current_latitude, current_longitude);

-- ============================================
-- DRIVER DOCUMENTS INDEXES
-- ============================================

CREATE INDEX IF NOT EXISTS idx_driver_documents_driver_id ON driver_documents(driver_id);
CREATE INDEX IF NOT EXISTS idx_driver_documents_document_type ON driver_documents(document_type);
CREATE INDEX IF NOT EXISTS idx_driver_documents_verified ON driver_documents(verified);
CREATE INDEX IF NOT EXISTS idx_driver_documents_driver_verified ON driver_documents(driver_id, verified);
CREATE INDEX IF NOT EXISTS idx_driver_documents_created_at ON driver_documents(created_at);

-- ============================================
-- PARTITIONING (Optional - for extreme scale)
-- ============================================
-- If you have more than 10M drivers, consider partitioning by region or status
-- Example partitioning strategy (commented out by default):

/*
-- Create parent table
CREATE TABLE drivers_partitioned (
    LIKE drivers INCLUDING ALL
) PARTITION BY HASH(id);

-- Create partitions (adjust count based on scale)
CREATE TABLE drivers_partition_0 PARTITION OF drivers_partitioned FOR VALUES WITH (MODULUS 4, REMAINDER 0);
CREATE TABLE drivers_partition_1 PARTITION OF drivers_partitioned FOR VALUES WITH (MODULUS 4, REMAINDER 1);
CREATE TABLE drivers_partition_2 PARTITION OF drivers_partitioned FOR VALUES WITH (MODULUS 4, REMAINDER 2);
CREATE TABLE drivers_partition_3 PARTITION OF drivers_partitioned FOR VALUES WITH (MODULUS 4, REMAINDER 3);
*/

-- ============================================
-- USEFUL FUNCTIONS AND TRIGGERS
-- ============================================

-- Function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Trigger for drivers table
DROP TRIGGER IF EXISTS update_drivers_updated_at ON drivers;
CREATE TRIGGER update_drivers_updated_at
    BEFORE UPDATE ON drivers
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Trigger for driver_documents table
DROP TRIGGER IF EXISTS update_driver_documents_updated_at ON driver_documents;
CREATE TRIGGER update_driver_documents_updated_at
    BEFORE UPDATE ON driver_documents
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- PERFORMANCE OPTIMIZATION SETTINGS
-- ============================================

-- Analyze tables for query planner optimization
ANALYZE drivers;
ANALYZE driver_documents;

-- Vacuum tables to reclaim storage and update statistics
VACUUM ANALYZE drivers;
VACUUM ANALYZE driver_documents;

-- ============================================
-- USEFUL QUERIES FOR MONITORING
-- ============================================

-- View to check index usage (run periodically to ensure indexes are being used)
/*
SELECT
    schemaname,
    tablename,
    indexname,
    idx_scan as index_scans,
    idx_tup_read as tuples_read,
    idx_tup_fetch as tuples_fetched
FROM pg_stat_user_indexes
WHERE schemaname = 'public'
ORDER BY idx_scan DESC;
*/

-- View to monitor table bloat and performance
/*
SELECT
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) as size,
    n_live_tup as live_tuples,
    n_dead_tup as dead_tuples
FROM pg_stat_user_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
*/

-- Query to find nearby drivers (example using PostGIS)
/*
SELECT
    id,
    user_id,
    vehicle_type,
    status,
    ST_Distance(
        current_location::geography,
        ST_SetSRID(ST_MakePoint(-73.935242, 40.730610), 4326)::geography
    ) as distance_meters
FROM drivers
WHERE
    status = 'AVAILABLE'
    AND is_verified = TRUE
    AND current_location IS NOT NULL
    AND ST_DWithin(
        current_location::geography,
        ST_SetSRID(ST_MakePoint(-73.935242, 40.730610), 4326)::geography,
        5000  -- 5km radius
    )
ORDER BY distance_meters ASC
LIMIT 10;
*/

COMMENT ON TABLE drivers IS 'Driver profiles and vehicle information. Optimized for 9M+ records with geospatial queries.';
COMMENT ON TABLE driver_documents IS 'Driver verification documents and their approval status.';
COMMENT ON INDEX idx_drivers_available_location_gist IS 'Critical spatial index for finding nearby available drivers efficiently.';
