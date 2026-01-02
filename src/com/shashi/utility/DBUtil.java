package com.shashi.utility;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import java.util.ResourceBundle;

public class DBUtil {
	private static MongoClient mongoClient;
	private static MongoDatabase database;

	public DBUtil() {
	}

	public static MongoDatabase provideConnection() {

		try {
			if (mongoClient == null) {
				ResourceBundle rb = ResourceBundle.getBundle("application");
				String connectionString = rb.getString("mongodb.connectionString");
				String databaseName = rb.getString("mongodb.database");

				System.out.println("MongoDB Connection Properties:");
				System.out.println("Connection String: " + connectionString);
				System.out.println("Database Name: " + databaseName);

				mongoClient = MongoClients.create(connectionString);
				database = mongoClient.getDatabase(databaseName);

				System.out.println("MongoDB connection established successfully.");
			}
		} catch (Exception e) {
			System.err.println("Failed to create MongoDB connection: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException(e);
		}

		return database;
	}

	public static void closeConnection() {
		try {
			if (mongoClient != null) {
				mongoClient.close();
				mongoClient = null;
				database = null;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
