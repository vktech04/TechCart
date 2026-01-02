package com.shashi.service.impl;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import com.shashi.service.TransService;
import com.shashi.utility.DBUtil;

public class TransServiceImpl implements TransService {

	@Override
	public String getUserId(String transId) {
		String userId = "";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("transactions");

		try {
			Document doc = collection.find(Filters.eq("transid", transId)).first();
			if (doc != null) {
				userId = doc.getString("username");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return userId;
	}

}
