package com.shashi.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import com.shashi.beans.FeedbackBean;
import com.shashi.service.FeedbackService;
import com.shashi.utility.DBUtil;

public class FeedbackServiceImpl implements FeedbackService {

    @Override
    public boolean addFeedback(FeedbackBean feedback) {
        boolean flag = false;

        MongoDatabase database = DBUtil.provideConnection();
        MongoCollection<Document> collection = database.getCollection("user_feedback");

        try {
            Document doc = new Document("name", feedback.getName())
                    .append("email", feedback.getEmail())
                    .append("comments", feedback.getComments())
                    .append("timestamp", feedback.getTimestamp());

            collection.insertOne(doc);
            flag = true;
        } catch (Exception e) {
            flag = false;
            e.printStackTrace();
        }

        return flag;
    }

    @Override
    public List<FeedbackBean> getAllFeedback() {
        List<FeedbackBean> feedbackList = new ArrayList<>();

        MongoDatabase database = DBUtil.provideConnection();
        MongoCollection<Document> collection = database.getCollection("user_feedback");

        try {
            for (Document doc : collection.find()) {
                FeedbackBean feedback = new FeedbackBean();
                feedback.setId(doc.getObjectId("_id").toString());
                feedback.setName(doc.getString("name"));
                feedback.setEmail(doc.getString("email"));
                feedback.setComments(doc.getString("comments"));
                feedback.setTimestamp(doc.getDate("timestamp"));
                feedbackList.add(feedback);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return feedbackList;
    }
}
