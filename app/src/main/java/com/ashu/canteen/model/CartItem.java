package com.ashu.canteen.model;

public class CartItem {
    private String id;
    private String userId;
    private FoodItem foodItem;
    private int quantity;
    private long timestamp;

    // Empty constructor for Firebase
    public CartItem() {
    }

    public CartItem(String userId, FoodItem foodItem, int quantity) {
        this.userId = userId;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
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

    public FoodItem getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(FoodItem foodItem) {
        this.foodItem = foodItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // Helper methods
    public double getTotalPrice() {
        return foodItem.getPrice() * quantity;
    }

    public String getName() {
        return foodItem != null ? foodItem.getName() : "";
    }

    public String getDescription() {
        return foodItem != null ? foodItem.getDescription() : "";
    }

    public double getPrice() {
        return foodItem != null ? foodItem.getPrice() : 0;
    }

    public String getImageUrl() {
        return foodItem != null ? foodItem.getImageUrl() : "";
    }

    public String getCategory() {
        return foodItem != null ? foodItem.getCategory() : "";
    }

    public String getFoodItemId() {
        return foodItem != null ? foodItem.getId() : "";
    }
} 