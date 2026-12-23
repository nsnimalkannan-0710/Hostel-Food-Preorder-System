package model;

public class FoodItem {
    private int foodId;
    private String name;
    private String category; // MAIN, SIDE, SWEET, JUICE
    private double cost;
    private boolean veg;

    public FoodItem() {}

    public FoodItem(int foodId, String name, String category, double cost, boolean veg) {
        this.foodId = foodId;
        this.name = name;
        this.category = category;
        this.cost = cost;
        this.veg = veg;
    }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public boolean isVeg() { return veg; }
    public void setVeg(boolean veg) { this.veg = veg; }

    @Override
    public String toString() {
        return name + " (" + category + ") - Rs." + cost;
    }
}
