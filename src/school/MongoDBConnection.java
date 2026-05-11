package school;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;

/**
 * MongoDB Connection Manager
 * Handles database connections using singleton pattern
 */

public class MongoDBConnection {

    private static MongoClient mongoClient = null;
    private static MongoDatabase database = null;

    // MongoDB connection settings
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "jv";

    //Private constructor to prevent instantiation

    private MongoDBConnection() {
    }

    /**
     * Get MongoDB database instance (singleton)
     * @return MongoDatabase instance
     */

    public static MongoDatabase getDatabase() {
        if (mongoClient == null) {
            try {
                // Create connection string
                ConnectionString connString = new ConnectionString(CONNECTION_STRING);

                // Build client settings
                MongoClientSettings settings = MongoClientSettings.builder()
                        .applyConnectionString(connString)
                        .build();

                // Create MongoClient
                mongoClient = MongoClients.create(settings);

                // Get database
                database = mongoClient.getDatabase(DATABASE_NAME);

                System.out.println("✓ Successfully connected to MongoDB!");
                System.out.println("Database: " + DATABASE_NAME);

            } catch (Exception e) {
                System.err.println("✗ Failed to connect to MongoDB!");
                e.printStackTrace();
                throw new RuntimeException("Could not connect to MongoDB", e);
            }
        }
        return database;
    }

    /**
     * Get MongoClient instance
     * @return MongoClient instance
     */

    public static MongoClient getClient() {
        if (mongoClient == null) {
            getDatabase(); // Initialize if not already done
        }
        return mongoClient;
    }

    /**
     * Close MongoDB connection
     * Should be called when application exits
     */

    public static void closeConnection() {
        if (mongoClient != null) {
            try {
                mongoClient.close();
                mongoClient = null;
                database = null;
                System.out.println("✓ MongoDB connection closed successfully");
            } catch (Exception e) {
                System.err.println("✗ Error closing MongoDB connection");
                e.printStackTrace();
            }
        }
    }

    /**
     * Test database connection
     * @return true if connection is successful
     */

    public static boolean testConnection() {
        try {
            MongoDatabase db = getDatabase();
            // Try to execute a simple command
            db.listCollectionNames().first();
            System.out.println("✓ Database connection test successful");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Database connection test failed");
            e.printStackTrace();
            return false;
        }
    }

    //Initialize database with collections if they don't exist


    public static void initializeDatabase() {
        try {
            MongoDatabase db = getDatabase();

            // Create collections if they don't exist
            createCollectionIfNotExists(db, "users");
            createCollectionIfNotExists(db, "courses");
            createCollectionIfNotExists(db, "enrollments");
            createCollectionIfNotExists(db, "semesters");

            System.out.println("✓ Database initialized successfully");

        } catch (Exception e) {
            System.err.println("✗ Error initializing database");
            e.printStackTrace();
        }
    }

    //Create collection if it doesn't exist

    private static void createCollectionIfNotExists(MongoDatabase db, String collectionName) {
        try {
            boolean exists = false;
            for (String name : db.listCollectionNames()) {
                if (name.equals(collectionName)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                db.createCollection(collectionName);
                System.out.println("  → Created collection: " + collectionName);
            } else {
                System.out.println("  → Collection already exists: " + collectionName);
            }
        } catch (Exception e) {
            System.err.println("  ✗ Error creating collection: " + collectionName);
            e.printStackTrace();
        }
    }

    //Main method for testing connection

    public static void main(String[] args) {
        System.out.println("=== MongoDB Connection Test ===");

        // Test connection
        if (testConnection()) {
            // Initialize database
            initializeDatabase();

            // Display connection info
            System.out.println("\nConnection Details:");
            System.out.println("  URI: " + CONNECTION_STRING);
            System.out.println("  Database: " + DATABASE_NAME);

            // List collections
            System.out.println("\nAvailable Collections:");
            for (String name : getDatabase().listCollectionNames()) {
                System.out.println("  • " + name);
            }
        }

        // Close connection
        closeConnection();
    }
}