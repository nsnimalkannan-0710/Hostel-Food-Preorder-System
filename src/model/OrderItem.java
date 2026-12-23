package model;

import java.sql.Timestamp;

public class OrderItem {
    private int orderItemId;
    private int orderId;
    private int foodId;
    private String foodName; // convenience field for display, not a DB column
    private int quantity;
    private boolean collected;
    private Timestamp collectedTime;

    public OrderItem() {}

    public OrderItem(int foodId, int quantity) {
        this.foodId = foodId;
        this.quantity = quantity;
    }

    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isCollected() { return collected; }
    public void setCollected(boolean collected) { this.collected = collected; }

    public Timestamp getCollectedTime() { return collectedTime; }
    public void setCollectedTime(Timestamp collectedTime) { this.collectedTime = collectedTime; }
}
