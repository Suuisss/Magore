package com.example.magoze_app.model;

import java.io.Serializable;

public class CartItem implements Serializable {
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private String imageUrl;
    private boolean isSelected;

    public CartItem() {}

    public CartItem(String productId, String name, double price, int quantity, String imageUrl) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.isSelected = true;
    }

    // Getters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImageUrl() { return imageUrl; }
    public boolean isSelected() { return isSelected; }

    // Setters
    public void setProductId(String productId) { this.productId = productId; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setSelected(boolean selected) { isSelected = selected; }
}