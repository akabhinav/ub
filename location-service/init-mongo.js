// MongoDB initialization script for Location Service
// This script creates the database, collections, and indexes

print('Initializing uber_locations database...');

// Switch to database
db = db.getSiblingDB('uber_locations');

// Create location_updates collection
db.createCollection('location_updates');

print('Creating indexes for location_updates collection...');

// 1. Geospatial 2dsphere index for location field
db.location_updates.createIndex(
  { location: '2dsphere' },
  { name: 'location_2dsphere_idx', background: true }
);
print('✓ Created 2dsphere geospatial index on location field');

// 2. Compound index: userId + timestamp (for location history)
db.location_updates.createIndex(
  { userId: 1, timestamp: -1 },
  { name: 'user_timestamp_idx', background: true }
);
print('✓ Created compound index on userId and timestamp');

// 3. Compound index: rideId + timestamp (for ride tracking)
db.location_updates.createIndex(
  { rideId: 1, timestamp: -1 },
  { name: 'ride_timestamp_idx', background: true, sparse: true }
);
print('✓ Created compound index on rideId and timestamp');

// 4. Single index: userId
db.location_updates.createIndex(
  { userId: 1 },
  { name: 'userId_idx', background: true }
);
print('✓ Created index on userId');

// 5. Single index: userType
db.location_updates.createIndex(
  { userType: 1 },
  { name: 'userType_idx', background: true }
);
print('✓ Created index on userType');

// 6. Single index: timestamp
db.location_updates.createIndex(
  { timestamp: -1 },
  { name: 'timestamp_idx', background: true }
);
print('✓ Created index on timestamp');

// 7. Compound index: userType + isOnline + timestamp (for finding available drivers)
db.location_updates.createIndex(
  { userType: 1, isOnline: 1, timestamp: -1 },
  { name: 'userType_online_timestamp_idx', background: true }
);
print('✓ Created compound index on userType, isOnline, and timestamp');

// 8. TTL index: expiresAt (automatic deletion after 7 days)
db.location_updates.createIndex(
  { expiresAt: 1 },
  { name: 'ttl_idx', expireAfterSeconds: 0 }
);
print('✓ Created TTL index on expiresAt field (7-day retention)');

// Insert sample data for testing
print('\nInserting sample location data...');

const sampleLocations = [
  {
    userId: 'driver_001',
    userType: 'DRIVER',
    latitude: 37.7749,
    longitude: -122.4194,
    location: {
      type: 'Point',
      coordinates: [-122.4194, 37.7749]
    },
    speed: 45.5,
    heading: 180.0,
    accuracy: 10.0,
    timestamp: new Date(),
    isOnline: true,
    expiresAt: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
  },
  {
    userId: 'driver_002',
    userType: 'DRIVER',
    latitude: 37.7849,
    longitude: -122.4094,
    location: {
      type: 'Point',
      coordinates: [-122.4094, 37.7849]
    },
    speed: 30.0,
    heading: 90.0,
    accuracy: 8.0,
    timestamp: new Date(),
    isOnline: true,
    expiresAt: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
  },
  {
    userId: 'rider_001',
    userType: 'RIDER',
    latitude: 37.7649,
    longitude: -122.4294,
    location: {
      type: 'Point',
      coordinates: [-122.4294, 37.7649]
    },
    speed: 0.0,
    heading: 0.0,
    accuracy: 5.0,
    timestamp: new Date(),
    isOnline: true,
    expiresAt: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
  }
];

db.location_updates.insertMany(sampleLocations);
print(`✓ Inserted ${sampleLocations.length} sample location records`);

// Display collection stats
print('\nCollection statistics:');
const stats = db.location_updates.stats();
print(`- Total documents: ${stats.count}`);
print(`- Total indexes: ${stats.nindexes}`);
print(`- Storage size: ${stats.storageSize} bytes`);
print(`- Index size: ${stats.totalIndexSize} bytes`);

// List all indexes
print('\nCreated indexes:');
db.location_updates.getIndexes().forEach(function(idx) {
  print(`- ${idx.name}: ${JSON.stringify(idx.key)}`);
});

print('\n✓ MongoDB initialization completed successfully!');
