package service;

import db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsService {

    /** How many times each food item has been listed on a menu (popularity of listing). */
    public Map<String, Integer> mostListedFoods() throws SQLException {
        return runNameCountQuery(
                "SELECT f.name, COUNT(*) AS cnt FROM MENU_ITEM mi " +
                "JOIN FOOD_ITEM f ON mi.food_id = f.food_id " +
                "GROUP BY f.name ORDER BY cnt DESC LIMIT 10");
    }

    /** How many times each food item was actually selected by students. */
    public Map<String, Integer> mostSelectedFoods() throws SQLException {
        return runNameCountQuery(
                "SELECT f.name, SUM(oi.quantity) AS cnt FROM ORDER_ITEM oi " +
                "JOIN FOOD_ITEM f ON oi.food_id = f.food_id " +
                "GROUP BY f.name ORDER BY cnt DESC LIMIT 10");
    }

    /** Overall no-show rate: ordered but never collected, as a percentage. */
    public double noShowRate() throws SQLException {
        String sql = "SELECT " +
                "SUM(CASE WHEN collected = FALSE THEN 1 ELSE 0 END) AS not_collected, " +
                "COUNT(*) AS total FROM ORDER_ITEM";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt("total") > 0) {
                return (rs.getInt("not_collected") * 100.0) / rs.getInt("total");
            }
        }
        return 0.0;
    }

    /**
     * Row-level detail of every order: which student ordered which food,
     * how much, and whether they actually collected it. This is what
     * answers "for admin team we should display which student orders
     * which food".
     */
    public List<Object[]> getAllOrderDetails() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT s.name AS student_name, s.room_no, dm.menu_date, dm.meal_type, " +
                "f.name AS food_name, oi.quantity, oi.collected, oh.order_time " +
                "FROM ORDER_ITEM oi " +
                "JOIN ORDER_HEADER oh ON oi.order_id = oh.order_id " +
                "JOIN STUDENT s ON oh.student_id = s.student_id " +
                "JOIN FOOD_ITEM f ON oi.food_id = f.food_id " +
                "JOIN DAILY_MENU dm ON oh.menu_id = dm.menu_id " +
                "ORDER BY oh.order_time DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("student_name"),
                        rs.getString("room_no"),
                        rs.getDate("menu_date"),
                        rs.getString("meal_type"),
                        rs.getString("food_name"),
                        rs.getInt("quantity"),
                        rs.getBoolean("collected") ? "Yes" : "No",
                        rs.getTimestamp("order_time")
                });
            }
        }
        return rows;
    }

    private Map<String, Integer> runNameCountQuery(String sql) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), rs.getInt(2));
            }
        }
        return result;
    }
}
