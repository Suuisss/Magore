package com.example.magoze_app.model;

public class User {
    private String uid;
    private String username;
    private String email;
    private String avatarUrl;
    private boolean isLocked;
    private boolean isAdmin;

    public User() {
    }

    // Getters
    public String getUid() { return uid; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getAvatarUrl() { return avatarUrl; }
    public boolean isLocked() { return isLocked; }
    public boolean isAdmin() { return isAdmin; }

    // Setters
    public void setUid(String uid) { this.uid = uid; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public void setLocked(boolean locked) { isLocked = locked; }
    public void setAdmin(boolean admin) { isAdmin = admin; }
}
