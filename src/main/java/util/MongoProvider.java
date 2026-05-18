package util;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoProvider {

    private static MongoClient mongoClient;
    private static MongoDatabase database;

    public static void init() {
        String uri = PropertyReader.getProperty("mongodb_uri");
        String dbName = PropertyReader.getProperty("mongodb_database");
        mongoClient = MongoClients.create(uri);
        database = mongoClient.getDatabase(dbName);
        System.out.println("MongoDB connection established");
    }

    public static MongoCollection<Document> getCollection(String name) {
        return database.getCollection(name);
    }

    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("MongoDB connection closed");
        }
    }
}