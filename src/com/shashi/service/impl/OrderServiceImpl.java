package com.shashi.service.impl;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bson.Document;
import org.bson.types.Binary;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.Accumulators;

import com.shashi.beans.CartBean;
import com.shashi.beans.OrderBean;
import com.shashi.beans.OrderDetails;
import com.shashi.beans.TransactionBean;
import com.shashi.service.OrderService;
import com.shashi.utility.DBUtil;
import com.shashi.utility.MailMessage;

public class OrderServiceImpl implements OrderService {

	@Override
	public String paymentSuccess(String userName, double paidAmount) {
		String status = "Order Placement Failed!";

		List<CartBean> cartItems = new ArrayList<CartBean>();
		cartItems = new CartServiceImpl().getAllCartItems(userName);

		if (cartItems.size() == 0)
			return status;

		TransactionBean transaction = new TransactionBean(userName, paidAmount);
		boolean ordered = false;

		String transactionId = transaction.getTransactionId();

		// System.out.println("Transaction: "+transaction.getTransactionId()+"
		// "+transaction.getTransAmount()+" "+transaction.getUserName()+"
		// "+transaction.getTransDateTime());

		for (CartBean item : cartItems) {

			double amount = new ProductServiceImpl().getProductPrice(item.getProdId()) * item.getQuantity();

			OrderBean order = new OrderBean(transactionId, item.getProdId(), item.getQuantity(), amount);

			ordered = addOrder(order);
			if (!ordered)
				break;
			else {
				ordered = new CartServiceImpl().removeAProduct(item.getUserId(), item.getProdId());
			}

			if (!ordered)
				break;
			else
				ordered = new ProductServiceImpl().sellNProduct(item.getProdId(), item.getQuantity());

			if (!ordered)
				break;
		}

		if (ordered) {
			ordered = new OrderServiceImpl().addTransaction(transaction);
			if (ordered) {

				MailMessage.transactionSuccess(userName, new UserServiceImpl().getFName(userName),
						transaction.getTransactionId(), transaction.getTransAmount());

				status = "Order Placed Successfully!";
			}
		}

		return status;
	}

	@Override
	public boolean addOrder(OrderBean order) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("orders");

		try {
			Document doc = new Document("orderid", order.getTransactionId())
					.append("prodid", order.getProductId())
					.append("quantity", order.getQuantity())
					.append("amount", order.getAmount())
					.append("shipped", 0);

			collection.insertOne(doc);
			flag = true;

		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public boolean addTransaction(TransactionBean transaction) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("transactions");

		try {
			Document doc = new Document("transid", transaction.getTransactionId())
					.append("username", transaction.getUserName())
					.append("time", transaction.getTransDateTime())
					.append("amount", transaction.getTransAmount());

			collection.insertOne(doc);
			flag = true;

		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public int countSoldItem(String prodId) {
		int count = 0;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("orders");

		try {
			List<Document> results = collection.aggregate(Arrays.asList(
					Aggregates.match(Filters.eq("prodid", prodId)),
					Aggregates.group(null, Accumulators.sum("total", "$quantity")))).into(new ArrayList<>());

			if (!results.isEmpty()) {
				count = results.get(0).getInteger("total");
			}
		} catch (Exception e) {
			count = 0;
			e.printStackTrace();
		}

		return count;
	}

	@Override
	public List<OrderBean> getAllOrders() {
		List<OrderBean> orderList = new ArrayList<OrderBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("orders");

		try {
			for (Document doc : collection.find()) {
				OrderBean order = new OrderBean(doc.getString("orderid"), doc.getString("prodid"),
						doc.getInteger("quantity"),
						doc.getDouble("amount"), doc.getInteger("shipped"));
				orderList.add(order);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return orderList;
	}

	@Override
	public List<OrderBean> getOrdersByUserId(String emailId) {
		List<OrderBean> orderList = new ArrayList<OrderBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> ordersCollection = database.getCollection("orders");
		MongoCollection<Document> transactionsCollection = database.getCollection("transactions");

		try {
			Document transactionDoc = transactionsCollection.find(Filters.eq("username", emailId)).first();
			if (transactionDoc != null) {
				String transId = transactionDoc.getString("transid");
				for (Document doc : ordersCollection.find(Filters.eq("orderid", transId))) {
					OrderBean order = new OrderBean(doc.getString("orderid"), doc.getString("prodid"),
							doc.getInteger("quantity"),
							doc.getDouble("amount"), doc.getInteger("shipped"));
					orderList.add(order);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return orderList;
	}

	@Override
	public List<OrderDetails> getAllOrderDetails(String userEmailId) {
		List<OrderDetails> orderList = new ArrayList<OrderDetails>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> ordersCollection = database.getCollection("orders");
		MongoCollection<Document> productsCollection = database.getCollection("product");
		MongoCollection<Document> transactionsCollection = database.getCollection("transactions");

		try {
			List<Document> transactionDocs = transactionsCollection.find(Filters.eq("username", userEmailId))
					.into(new ArrayList<>());
			for (Document transactionDoc : transactionDocs) {
				String transId = transactionDoc.getString("transid");
				for (Document orderDoc : ordersCollection.find(Filters.eq("orderid", transId))) {
					String prodId = orderDoc.getString("prodid");
					Document productDoc = productsCollection.find(Filters.eq("pid", prodId)).first();
					OrderDetails order = new OrderDetails();
					order.setOrderId(orderDoc.getString("orderid"));
					order.setProductId(prodId);
					order.setQty(orderDoc.getInteger("quantity").toString());
					order.setAmount(orderDoc.getDouble("amount").toString());
					order.setTime(new java.sql.Timestamp(transactionDoc.getDate("time").getTime()));
					order.setShipped(orderDoc.getInteger("shipped"));
					if (productDoc != null) {
						Binary imageBinary = productDoc.get("image", Binary.class);
						if (imageBinary != null) {
							order.setProdImage(new ByteArrayInputStream(imageBinary.getData()));
						}
						order.setProdName(productDoc.getString("pname"));
					} else {
						order.setProdName("Product Not Available");
						order.setProdImage(null);
					}
					orderList.add(order);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return orderList;
	}

	@Override
	public String shipNow(String orderId, String prodId) {
		String status = "FAILURE";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("orders");

		try {
			long modifiedCount = collection.updateOne(
					Filters.and(Filters.eq("orderid", orderId), Filters.eq("prodid", prodId), Filters.eq("shipped", 0)),
					Updates.set("shipped", 1)).getModifiedCount();

			if (modifiedCount > 0) {
				status = "Order Has been shipped successfully!!";
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return status;
	}

}
