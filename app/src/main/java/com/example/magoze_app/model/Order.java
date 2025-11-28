package com.example.magoze_app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
import java.util.List;

public class Order {

    @Exclude private String id;
    private String userId;
    private String customerEmail; // Thêm customerEmail

    private String status;
    @ServerTimestamp private Date createdAt;
    private double totalPrice;
    private String address;
    private String customerName;
    private String customerPhone;
    private String paymentMethod; // Sửa ở đây: Thêm paymentMethod
    private List<CartItem> items;

    public Order() { }

    // Getters
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getCustomerEmail() { return customerEmail; }
    public String getStatus() { return status; }
    public Date getCreatedAt() { return createdAt; }
    public double getTotalPrice() { return totalPrice; }
    public String getAddress() { return address; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public String getPaymentMethod() { return paymentMethod; } // Sửa ở đây
    public List<CartItem> getItems() { return items; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public void setAddress(String address) { this.address = address; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; } // Sửa ở đây
    public void setItems(List<CartItem> items) { this.items = items; }
}
