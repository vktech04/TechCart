package com.shashi.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import com.shashi.beans.DemandBean;
import com.shashi.service.DemandService;
import com.shashi.utility.DBUtil;

//This class is to process the demand items which are
//not available at the time of purchase by any customer
//the customer will receive mail once the product is avaible
//back into the store
public class DemandServiceImpl implements DemandService {

	@Override
	public boolean addProduct(String userId, String prodId, int demandQty) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("user_demand");

		try {
			Document existing = collection
					.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId))).first();
			if (existing != null) {
				flag = true;
			} else {
				Document doc = new Document("username", userId)
						.append("prodid", prodId)
						.append("quantity", demandQty);
				collection.insertOne(doc);
				flag = true;
			}
		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public boolean removeProduct(String userId, String prodId) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("user_demand");

		try {
			Document existing = collection
					.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId))).first();
			if (existing != null) {
				collection.deleteOne(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)));
				flag = true;
			} else {
				flag = true;
			}
		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public boolean addProduct(DemandBean userDemandBean) {

		return addProduct(userDemandBean.getUserName(), userDemandBean.getProdId(), userDemandBean.getDemandQty());
	}

	@Override
	public List<DemandBean> haveDemanded(String prodId) {
		List<DemandBean> demandList = new ArrayList<DemandBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("user_demand");

		try {
			for (Document doc : collection.find(Filters.eq("prodid", prodId))) {
				DemandBean demand = new DemandBean(doc.getString("username"), doc.getString("prodid"),
						doc.getInteger("quantity"));
				demandList.add(demand);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return demandList;
	}

}
