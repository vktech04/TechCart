package com.shashi.service.impl;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

import com.shashi.beans.UserBean;
import com.shashi.constants.IUserConstants;
import com.shashi.service.UserService;
import com.shashi.utility.DBUtil;
import com.shashi.utility.MailMessage;

public class UserServiceImpl implements UserService {

	@Override
	public String registerUser(String userName, Long mobileNo, String emailId, String address, int pinCode,
			String password) {

		UserBean user = new UserBean(userName, mobileNo, emailId, address, pinCode, password);

		String status = registerUser(user);

		return status;
	}

	@Override
	public String registerUser(UserBean user) {

		String status = "User Registration Failed!";

		boolean isRegtd = isRegistered(user.getEmail());

		if (isRegtd) {
			status = "Email Id Already Registered!";
			return status;
		}
		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);
		if (database != null) {
			System.out.println("Connected Successfully!");
		}

		try {
			Document doc = new Document("email", user.getEmail())
					.append("name", user.getName())
					.append("mobile", user.getMobile())
					.append("address", user.getAddress())
					.append("pincode", user.getPinCode())
					.append("password", user.getPassword());

			collection.insertOne(doc);
			status = "User Registered Successfully!";
			MailMessage.registrationSuccess(user.getEmail(), user.getName().split(" ")[0]);

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public boolean isRegistered(String emailId) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			Document doc = collection.find(Filters.eq("email", emailId)).first();
			if (doc != null) {
				flag = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public String isValidCredential(String emailId, String password) {
		String status = "Login Denied! Incorrect Username or Password";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			Document doc = collection.find(Filters.and(Filters.eq("email", emailId), Filters.eq("password", password)))
					.first();
			if (doc != null) {
				status = "valid";
			}
		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public UserBean getUserDetails(String emailId, String password) {

		UserBean user = null;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			Document doc = collection.find(Filters.and(Filters.eq("email", emailId), Filters.eq("password", password)))
					.first();
			if (doc != null) {
				user = new UserBean();
				user.setName(doc.getString("name"));
				user.setMobile(doc.getLong("mobile"));
				user.setEmail(doc.getString("email"));
				user.setAddress(doc.getString("address"));
				user.setPinCode(doc.getInteger("pincode"));
				user.setPassword(doc.getString("password"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return user;
	}

	@Override
	public String getFName(String emailId) {
		String fname = "";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			Document doc = collection.find(Filters.eq("email", emailId)).first();
			if (doc != null) {
				fname = doc.getString("name");
				fname = fname.split(" ")[0];
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return fname;
	}

	@Override
	public String getUserAddr(String userId) {
		String userAddr = "";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			Document doc = collection.find(Filters.eq("email", userId)).first();
			if (doc != null) {
				userAddr = doc.getString("address");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return userAddr;
	}

	@Override
	public List<UserBean> getAllUsers() {
		List<UserBean> users = new ArrayList<>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			for (Document doc : collection.find()) {
				UserBean user = new UserBean();
				user.setName(doc.getString("name"));
				user.setMobile(doc.getLong("mobile"));
				user.setEmail(doc.getString("email"));
				user.setAddress(doc.getString("address"));
				user.setPinCode(doc.getInteger("pincode"));
				// Skip password for security
				users.add(user);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return users;
	}

	@Override
	public String updatePassword(String emailId, String password) {
		String status = "Password Update Failed!";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection(IUserConstants.TABLE_USER);

		try {
			Document updateDoc = new Document("$set", new Document("password", password));
			collection.updateOne(Filters.eq("email", emailId), updateDoc);
			status = "Password Updated Successfully!";
		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

}
