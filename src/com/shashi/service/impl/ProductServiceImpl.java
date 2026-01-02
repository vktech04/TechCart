package com.shashi.service.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.bson.Document;
import org.bson.types.Binary;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;

import com.shashi.beans.DemandBean;
import com.shashi.beans.ProductBean;
import com.shashi.service.ProductService;
import com.shashi.utility.DBUtil;
import com.shashi.utility.IDUtil;
import com.shashi.utility.MailMessage;

public class ProductServiceImpl implements ProductService {

	@Override
	public String addProduct(String prodName, String prodType, String prodInfo, double prodPrice, int prodQuantity,
			InputStream prodImage) {
		String status = null;
		String prodId = IDUtil.generateId();

		ProductBean product = new ProductBean(prodId, prodName, prodType, prodInfo, prodPrice, prodQuantity, prodImage);

		status = addProduct(product);

		return status;
	}

	@Override
	public String addProduct(ProductBean product) {
		String status = "Product Registration Failed!";

		if (product.getProdId() == null)
			product.setProdId(IDUtil.generateId());

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			// Check if product with same name and type already exists
			Document existingDoc = collection.find(Filters.and(
					Filters.eq("pname", product.getProdName()),
					Filters.eq("ptype", product.getProdType()))).first();

			if (existingDoc != null) {
				status = "Product Already Exists!";
				return status;
			}

			byte[] imageBytes = null;
			if (product.getProdImage() != null) {
				imageBytes = product.getProdImage().readAllBytes();
			}

			Document doc = new Document("pid", product.getProdId())
					.append("pname", product.getProdName())
					.append("ptype", product.getProdType())
					.append("pinfo", product.getProdInfo())
					.append("pprice", product.getProdPrice())
					.append("pquantity", product.getProdQuantity())
					.append("image", imageBytes != null ? new Binary(imageBytes) : null);

			collection.insertOne(doc);
			status = "Product Added Successfully with Product Id: " + product.getProdId();

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public String removeProduct(String prodId) {
		String status = "Product Removal Failed!";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");
		MongoCollection<Document> cartCollection = database.getCollection("usercart");

		try {
			long k = collection.deleteOne(Filters.eq("pid", prodId)).getDeletedCount();

			if (k > 0) {
				status = "Product Removed Successfully!";
				cartCollection.deleteMany(Filters.eq("prodid", prodId));
			}

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public String updateProduct(ProductBean prevProduct, ProductBean updatedProduct) {
		String status = "Product Updation Failed!";

		if (!prevProduct.getProdId().equals(updatedProduct.getProdId())) {

			status = "Both Products are Different, Updation Failed!";

			return status;
		}

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			byte[] imageBytes = null;
			if (updatedProduct.getProdImage() != null) {
				imageBytes = updatedProduct.getProdImage().readAllBytes();
			}

			long k = collection.updateOne(Filters.eq("pid", prevProduct.getProdId()),
					Updates.combine(
							Updates.set("pname", updatedProduct.getProdName()),
							Updates.set("ptype", updatedProduct.getProdType()),
							Updates.set("pinfo", updatedProduct.getProdInfo()),
							Updates.set("pprice", updatedProduct.getProdPrice()),
							Updates.set("pquantity", updatedProduct.getProdQuantity()),
							Updates.set("image", imageBytes != null ? new Binary(imageBytes) : null)))
					.getModifiedCount();

			if (k > 0)
				status = "Product Updated Successfully!";

		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public String updateProductPrice(String prodId, double updatedPrice) {
		String status = "Price Updation Failed!";

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			long k = collection.updateOne(Filters.eq("pid", prodId), Updates.set("pprice", updatedPrice))
					.getModifiedCount();

			if (k > 0)
				status = "Price Updated Successfully!";
		} catch (Exception e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public List<ProductBean> getAllProducts() {
		System.out.println("getAllProducts() called");
		List<ProductBean> products = new ArrayList<ProductBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			for (Document doc : collection.find()) {
				ProductBean product = new ProductBean();

				product.setProdId(doc.getString("pid"));
				product.setProdName(doc.getString("pname"));
				product.setProdType(doc.getString("ptype"));
				product.setProdInfo(doc.getString("pinfo"));
				product.setProdPrice(doc.getDouble("pprice"));
				product.setProdQuantity(doc.getInteger("pquantity"));

				Binary imageBinary = doc.get("image", Binary.class);
				if (imageBinary != null) {
					product.setProdImage(new ByteArrayInputStream(imageBinary.getData()));
				}

				products.add(product);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return products;
	}

	@Override
	public List<ProductBean> getAllProductsByType(String type) {
		List<ProductBean> products = new ArrayList<ProductBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			Pattern pattern = Pattern.compile(type, Pattern.CASE_INSENSITIVE);
			for (Document doc : collection.find(Filters.regex("ptype", pattern))) {
				ProductBean product = new ProductBean();

				product.setProdId(doc.getString("pid"));
				product.setProdName(doc.getString("pname"));
				product.setProdType(doc.getString("ptype"));
				product.setProdInfo(doc.getString("pinfo"));
				product.setProdPrice(doc.getDouble("pprice"));
				product.setProdQuantity(doc.getInteger("pquantity"));

				Binary imageBinary = doc.get("image", Binary.class);
				if (imageBinary != null) {
					product.setProdImage(new ByteArrayInputStream(imageBinary.getData()));
				}

				products.add(product);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return products;
	}

	@Override
	public List<ProductBean> searchAllProducts(String search) {
		List<ProductBean> products = new ArrayList<ProductBean>();

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			Pattern pattern = Pattern.compile(search, Pattern.CASE_INSENSITIVE);
			for (Document doc : collection.find(Filters.or(
					Filters.regex("ptype", pattern),
					Filters.regex("pname", pattern),
					Filters.regex("pinfo", pattern)))) {
				ProductBean product = new ProductBean();

				product.setProdId(doc.getString("pid"));
				product.setProdName(doc.getString("pname"));
				product.setProdType(doc.getString("ptype"));
				product.setProdInfo(doc.getString("pinfo"));
				product.setProdPrice(doc.getDouble("pprice"));
				product.setProdQuantity(doc.getInteger("pquantity"));

				Binary imageBinary = doc.get("image", Binary.class);
				if (imageBinary != null) {
					product.setProdImage(new ByteArrayInputStream(imageBinary.getData()));
				}

				products.add(product);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return products;
	}

	@Override
	public byte[] getImage(String prodId) {
		byte[] image = null;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			Document doc = collection.find(Filters.eq("pid", prodId)).first();
			if (doc != null) {
				Binary imageBinary = doc.get("image", Binary.class);
				if (imageBinary != null) {
					image = imageBinary.getData();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return image;
	}

	@Override
	public ProductBean getProductDetails(String prodId) {
		ProductBean product = null;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			Document doc = collection.find(Filters.eq("pid", prodId)).first();
			if (doc != null) {
				product = new ProductBean();
				product.setProdId(doc.getString("pid"));
				product.setProdName(doc.getString("pname"));
				product.setProdType(doc.getString("ptype"));
				product.setProdInfo(doc.getString("pinfo"));
				product.setProdPrice(doc.getDouble("pprice"));
				product.setProdQuantity(doc.getInteger("pquantity"));

				Binary imageBinary = doc.get("image", Binary.class);
				if (imageBinary != null) {
					product.setProdImage(new ByteArrayInputStream(imageBinary.getData()));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return product;
	}

	@Override
	public String updateProductWithoutImage(String prevProductId, ProductBean updatedProduct) {
		String status = "Product Updation Failed!";

		if (!prevProductId.equals(updatedProduct.getProdId())) {

			status = "Both Products are Different, Updation Failed!";

			return status;
		}

		int prevQuantity = new ProductServiceImpl().getProductQuantity(prevProductId);
		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			long k = collection.updateOne(Filters.eq("pid", prevProductId),
					Updates.combine(
							Updates.set("pname", updatedProduct.getProdName()),
							Updates.set("ptype", updatedProduct.getProdType()),
							Updates.set("pinfo", updatedProduct.getProdInfo()),
							Updates.set("pprice", updatedProduct.getProdPrice()),
							Updates.set("pquantity", updatedProduct.getProdQuantity())))
					.getModifiedCount();

			if ((k > 0) && (prevQuantity < updatedProduct.getProdQuantity())) {
				status = "Product Updated Successfully!";
				// System.out.println("updated!");
				List<DemandBean> demandList = new DemandServiceImpl().haveDemanded(prevProductId);

				for (DemandBean demand : demandList) {

					String userFName = new UserServiceImpl().getFName(demand.getUserName());
					try {
						MailMessage.productAvailableNow(demand.getUserName(), userFName, updatedProduct.getProdName(),
								prevProductId);
					} catch (Exception e) {
						System.out.println("Mail Sending Failed: " + e.getMessage());
					}
					boolean flag = new DemandServiceImpl().removeProduct(demand.getUserName(), prevProductId);

					if (flag)
						status += " And Mail Send to the customers who were waiting for this product!";
				}
			} else if (k > 0)
				status = "Product Updated Successfully!";
			else
				status = "Product Not available in the store!";

		} catch (Exception e) {
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public double getProductPrice(String prodId) {
		double price = 0;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			Document doc = collection.find(Filters.eq("pid", prodId)).first();
			if (doc != null) {
				price = doc.getDouble("pprice");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return price;
	}

	@Override
	public boolean sellNProduct(String prodId, int n) {
		boolean flag = false;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			long k = collection.updateOne(Filters.eq("pid", prodId), Updates.inc("pquantity", -n)).getModifiedCount();

			if (k > 0)
				flag = true;
		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}

		return flag;
	}

	@Override
	public int getProductQuantity(String prodId) {

		int quantity = 0;

		MongoDatabase database = DBUtil.provideConnection();
		MongoCollection<Document> collection = database.getCollection("product");

		try {
			Document doc = collection.find(Filters.eq("pid", prodId)).first();
			if (doc != null) {
				quantity = doc.getInteger("pquantity");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return quantity;
	}

}
