package com.shashi.utility;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class ClearProducts {
    public static void main(String[] args) {
        try {
            MongoDatabase database = DBUtil.provideConnection();
            MongoCollection<Document> collection = database.getCollection("product");

            long deletedCount = collection.deleteMany(new Document()).getDeletedCount();
            System.out.println("Deleted " + deletedCount + " products from the database.");

        } catch (Exception e) {
            System.err.println("Error clearing products: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
