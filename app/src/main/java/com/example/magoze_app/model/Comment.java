package com.example.magoze_app.model;

import java.util.Date;

public class Comment {
    private String username;
    private String comment;
    private Date timestamp;
    private float rating;

    public Comment() {
        // Required for Firestore
    }

    public Comment(String username, String comment, Date timestamp, float rating) {
        this.username = username;
        this.comment = comment;
        this.timestamp = timestamp;
        this.rating = rating;
    }

    public String getUsername() {
        return username;
    }

    public String getComment() {
        return comment;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public float getRating() {
        return rating;
    }
}
