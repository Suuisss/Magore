package com.example.magoze_app.model;

import java.io.Serializable;

public class CartItem implements Serializable {
    private String storyId;
    private String volumeId;
    private String name;
    private String coverUrl;
    private double price;
    private int quantity;
    private boolean isSelected = true;

    // Sửa ở đây: Thêm hàm khởi tạo rỗng mà Firestore yêu cầu
    public CartItem() {}

    // Getters
    public String getStoryId() { return storyId; }
    public String getVolumeId() { return volumeId; }
    public String getName() { return name; }
    public String getCoverUrl() { return coverUrl; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public boolean isSelected() { return isSelected; }

    // Setters
    public void setStoryId(String storyId) { this.storyId = storyId; }
    public void setVolumeId(String volumeId) { this.volumeId = volumeId; }
    public void setName(String name) { this.name = name; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setSelected(boolean selected) { isSelected = selected; }
}
