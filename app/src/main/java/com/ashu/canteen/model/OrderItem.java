package com.ashu.canteen.model;

public class OrderItem {
    private String id;
    private FoodItem foodItem;
    private int quantity;
    private double price;
    private String specialInstructions;

    public OrderItem() {
    }

    public OrderItem(String id, FoodItem foodItem, int quantity, double price) {
        this.id = id;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    // Calculate total price for this order item
    public double getTotalPrice() {
        return price * quantity;
    }
} 