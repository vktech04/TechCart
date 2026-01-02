package com.shashi.beans;

import java.io.Serializable;
import java.util.Date;

public class FeedbackBean implements Serializable {

    private String id;
    private String name;
    private String email;
    private String comments;
    private Date timestamp;

    public FeedbackBean() {
        super();
    }

    public FeedbackBean(String name, String email, String comments) {
        super();
        this.name = name;
        this.email = email;
        this.comments = comments;
        this.timestamp = new Date();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
