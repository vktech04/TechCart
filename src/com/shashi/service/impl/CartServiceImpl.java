package com.shashi.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Accumulators;

import com.shashi.beans.CartBean;
import com.shashi.beans.DemandBean;
import com.shashi.beans.ProductBean;
import com.shashi.service.CartService;
import com.shashi.utility.DBUtil;

public class CartServiceImpl implements CartService {

	@Override
	public String addProductToCart(String userId, String prodId, int prodQty) {
		String status = "Failed to Add into Cart";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			Document existingCartItem = collection
					.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId))).first();

			if (existingCartItem != null) {
				int cartQuantity = existingCartItem.getInteger("quantity");

				ProductBean product = new ProductServiceImpl().getProductDetails(prodId);

				int availableQty = product.getProdQuantity();

				prodQty += cartQuantity;

				if (availableQty < prodQty) {
					status = updateProductToCart(userId, prodId, availableQty);

					status = "Only " + availableQty + " no of " + product.getProdName()
							+ " are available in the shop! So we are adding only " + availableQty
							+ " no of that item into Your Cart" + "";

					DemandBean demandBean = new DemandBean(userId, product.getProdId(), prodQty - availableQty);

					DemandServiceImpl demand = new DemandServiceImpl();

					boolean flag = demand.addProduct(demandBean);

					if (flag)
						status += "<br/>Later, We Will Mail You when " + product.getProdName()
								+ " will be available into the Store!";
				} else {
					status = updateProductToCart(userId, prodId, prodQty);
				}
			}

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public List<CartBean> getAllCartItems(String userId) {
		List<CartBean> items = new ArrayList<CartBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			for (Document doc : collection.find(Filters.eq("username", userId))) {
				CartBean cart = new CartBean();

				cart.setUserId(doc.getString("username"));
				cart.setProdId(doc.getString("prodid"));
				cart.setQuantity(doc.getInteger("quantity"));

				items.add(cart);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return items;
	}

	@Override
	public int getCartCount(String userId) {
		int count = 0;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			List<Document> results = collection.aggregate(Arrays.asList(
					Aggregates.match(Filters.eq("username", userId)),
					Aggregates.group(null, Accumulators.sum("total", "$quantity")))).into(new ArrayList<>());

			if (!results.isEmpty()) {
				count = results.get(0).getInteger("total");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	@Override
	public String removeProductFromCart(String userId, String prodId) {
		String status = "Product Removal Failed";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			Document existingCartItem = collection
					.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId))).first();

			if (existingCartItem != null) {
				int prodQuantity = existingCartItem.getInteger("quantity");
				prodQuantity -= 1;

				if (prodQuantity > 0) {
					long k = collection
							.updateOne(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)),
									Updates.set("quantity", prodQuantity))
							.getModifiedCount();

					if (k > 0)
						status = "Product Successfully removed from the Cart!";
				} else if (prodQuantity <= 0) {
					long k = collection
							.deleteOne(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)))
							.getDeletedCount();

					if (k > 0)
						status = "Product Successfully removed from the Cart!";
				}
			} else {
				status = "Product Not Available in the cart!";
			}

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public boolean removeAProduct(String userId, String prodId) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			long k = collection.deleteOne(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)))
					.getDeletedCount();

			if (k > 0)
				flag = true;

		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public String updateProductToCart(String userId, String prodId, int prodQty) {

		String status = "Failed to Add into Cart";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			Document existingCartItem = collection
					.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId))).first();

			if (existingCartItem != null) {
				if (prodQty > 0) {
					long k = collection
							.updateOne(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)),
									Updates.set("quantity", prodQty))
							.getModifiedCount();

					if (k > 0)
						status = "Product Successfully Updated to Cart!";
				} else if (prodQty == 0) {
					long k = collection
							.deleteOne(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)))
							.getDeletedCount();

					if (k > 0)
						status = "Product Successfully Updated in Cart!";
				}
			} else {
				Document newCartItem = new Document("username", userId)
						.append("prodid", prodId)
						.append("quantity", prodQty);
				collection.insertOne(newCartItem);
				status = "Product Successfully Updated to Cart!";
			}

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	public int getProductCount(String userId, String prodId) {
		int count = 0;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			Document doc = collection.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", prodId)))
					.first();
			if (doc != null) {
				count = doc.getInteger("quantity");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	@Override
	public int getCartItemCount(String userId, String itemId) {
		int count = 0;
		if (userId == null || itemId == null)
			return 0;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("usercart");

		try {
			Document doc = collection.find(Filters.and(Filters.eq("username", userId), Filters.eq("prodid", itemId)))
					.first();
			if (doc != null) {
				count = doc.getInteger("quantity");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}
}
