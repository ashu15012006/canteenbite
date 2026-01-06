package com.example.canteenbite.models;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class Order {
    private String id;
    private String userId;
    private List<OrderItem> items;
    private double subtotal;
    private double tax;
    private double deliveryFee;
    private double total;
    private String status;
    private Date orderDate;
    private String paymentMethod;
    private Map<String, String> userDetails;
    
    // Empty constructor needed for Firestore
    public Order() {
    }
    
    public Order(String id, String userId, List<OrderItem> items, double subtotal, double tax, 
                 double deliveryFee, double total, String status, Date orderDate, 
                 String paymentMethod, Map<String, String> userDetails) {
        this.id = id;
        this.userId = userId;
        this.items = items;
        this.subtotal = subtotal;
        this.tax = tax;
        this.deliveryFee = deliveryFee;
        this.total = total;
        this.status = status;
        this.orderDate = orderDate;
        this.paymentMethod = paymentMethod;
        this.userDetails = userDetails;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
    
    public double getTax() {
        return tax;
    }
    
    public void setTax(double tax) {
        this.tax = tax;
    }
    
    public double getDeliveryFee() {
        return deliveryFee;
    }
    
    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }
    
    public double getTotal() {
        return total;
    }
    
    public void setTotal(double total) {
        this.total = total;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public Map<String, String> getUserDetails() {
        return userDetails;
    }
    
    public void setUserDetails(Map<String, String> userDetails) {
        this.userDetails = userDetails;
    }
    
    // Inner class for order items
    public static class OrderItem {
        private String foodId;
        private String foodName;
        private double price;
        private int quantity;
        private double itemTotal;
        
        // Empty constructor needed for Firestore
        public OrderItem() {
        }
        
        public OrderItem(String foodId, String foodName, double price, int quantity) {
            this.foodId = foodId;
            this.foodName = foodName;
            this.price = price;
            this.quantity = quantity;
            this.itemTotal = price * quantity;
        }
        
        public String getFoodId() {
            return foodId;
        }
        
        public void setFoodId(String foodId) {
            this.foodId = foodId;
        }
        
        public String getFoodName() {
            return foodName;
        }
        
        public void setFoodName(String foodName) {
            this.foodName = foodName;
        }
        
        public double getPrice() {
            return price;
        }
        
        public void setPrice(double price) {
            this.price = price;
            this.itemTotal = price * quantity;
        }
        
        public int getQuantity() {
            return quantity;
        }
        
        public void setQuantity(int quantity) {
            this.quantity = quantity;
            this.itemTotal = price * quantity;
        }
        
        public double getItemTotal() {
            return itemTotal;
        }
        
        public void setItemTotal(double itemTotal) {
            this.itemTotal = itemTotal;
        }
    }
} 