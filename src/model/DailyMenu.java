package model;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class DailyMenu {
    private int menuId;
    private Date menuDate;
    private String mealType; // BREAKFAST, LUNCH, DINNER
    private List<FoodItem> listedItems = new ArrayList<>();

    public DailyMenu() {}

    public DailyMenu(int menuId, Date menuDate, String mealType) {
        this.menuId = menuId;
        this.menuDate = menuDate;
        this.mealType = mealType;
    }

    public int getMenuId() { return menuId; }
    public void setMenuId(int menuId) { this.menuId = menuId; }

    public Date getMenuDate() { return menuDate; }
    public void setMenuDate(Date menuDate) { this.menuDate = menuDate; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public List<FoodItem> getListedItems() { return listedItems; }
    public void addFoodItem(FoodItem item) { listedItems.add(item); }

    @Override
    public String toString() {
        return mealType + " - " + menuDate;
    }
}
