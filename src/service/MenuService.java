package service;

import db.DBConnection;
import model.DailyMenu;
import model.FoodItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuService {

    /**
     * Kitchen team publishes a menu: creates the DAILY_MENU row and
     * links the chosen food items via MENU_ITEM. Wrapped in a transaction
     * so a partially-saved menu never happens.
     */
    public int publishMenu(Date menuDate, String mealType, List<Integer> foodIds) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            PreparedStatement psMenu = conn.prepareStatement(
                    "INSERT INTO DAILY_MENU (menu_date, meal_type) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            psMenu.setDate(1, menuDate);
            psMenu.setString(2, mealType);
            psMenu.executeUpdate();

            ResultSet keys = psMenu.getGeneratedKeys();
            keys.next();
            int menuId = keys.getInt(1);

            PreparedStatement psItem = conn.prepareStatement(
                    "INSERT INTO MENU_ITEM (menu_id, food_id) VALUES (?, ?)");
            for (int foodId : foodIds) {
                psItem.setInt(1, menuId);
                psItem.setInt(2, foodId);
                psItem.addBatch();
            }
            psItem.executeBatch();

            conn.commit();
            return menuId;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.setAutoCommit(true);
            if (conn != null) conn.close();
        }
    }

    /** Fetch the menu (with its listed food items) for a given date + meal type. */
    public DailyMenu getMenuForDate(Date menuDate, String mealType) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT menu_id FROM DAILY_MENU WHERE menu_date = ? AND meal_type = ?");
            ps.setDate(1, menuDate);
            ps.setString(2, mealType);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;

            DailyMenu menu = new DailyMenu(rs.getInt("menu_id"), menuDate, mealType);

            PreparedStatement psItems = conn.prepareStatement(
                    "SELECT f.food_id, f.name, f.category, f.cost, f.is_veg " +
                    "FROM MENU_ITEM mi JOIN FOOD_ITEM f ON mi.food_id = f.food_id " +
                    "WHERE mi.menu_id = ?");
            psItems.setInt(1, menu.getMenuId());
            ResultSet rsItems = psItems.executeQuery();
            while (rsItems.next()) {
                menu.addFoodItem(new FoodItem(
                        rsItems.getInt("food_id"),
                        rsItems.getString("name"),
                        rsItems.getString("category"),
                        rsItems.getDouble("cost"),
                        rsItems.getBoolean("is_veg")));
            }
            return menu;
        }
    }

    /** Fetch full catalog (all 100 food items) — used by kitchen when picking the day's 30. */
    public List<FoodItem> getAllFoodItems() throws SQLException {
        List<FoodItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM FOOD_ITEM");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new FoodItem(
                        rs.getInt("food_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("cost"),
                        rs.getBoolean("is_veg")));
            }
        }
        return list;
    }
}
