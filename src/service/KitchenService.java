package service;

import db.DBConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class KitchenService {

    /**
     * Aggregated "how much of each dish to actually cook" for a given menu.
     * This is what solves the food-waste problem: kitchen only prepares
     * what was ordered, not a blanket quantity for all 30 listed items.
     */
    public Map<String, Integer> getFinalCounts(int menuId) throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT f.name, SUM(oi.quantity) AS total_qty " +
                "FROM ORDER_ITEM oi " +
                "JOIN FOOD_ITEM f ON oi.food_id = f.food_id " +
                "JOIN ORDER_HEADER oh ON oi.order_id = oh.order_id " +
                "WHERE oh.menu_id = ? " +
                "GROUP BY f.name " +
                "ORDER BY total_qty DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                counts.put(rs.getString("name"), rs.getInt("total_qty"));
            }
        }
        return counts;
    }

    /** Called at the serving counter when a student physically collects their food. */
    public void logCollection(int orderItemId) throws SQLException {
        String sql = "UPDATE ORDER_ITEM SET collected = TRUE, collected_time = ? WHERE order_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            ps.setInt(2, orderItemId);
            ps.executeUpdate();
        }
    }

    /** Students who ordered a given menu but never collected — the "no-show" list. */
    public Map<String, String> getNoShows(int menuId) throws SQLException {
        Map<String, String> noShows = new LinkedHashMap<>();
        String sql = "SELECT s.name, f.name AS food_name " +
                "FROM ORDER_ITEM oi " +
                "JOIN ORDER_HEADER oh ON oi.order_id = oh.order_id " +
                "JOIN STUDENT s ON oh.student_id = s.student_id " +
                "JOIN FOOD_ITEM f ON oi.food_id = f.food_id " +
                "WHERE oh.menu_id = ? AND oi.collected = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                noShows.put(rs.getString("name"), rs.getString("food_name"));
            }
        }
        return noShows;
    }
}
