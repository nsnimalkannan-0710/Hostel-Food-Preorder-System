package service;

import db.DBConnection;
import model.OrderItem;

import java.sql.*;
import java.util.List;

public class OrderService {

    /**
     * Places one order for a student against one meal's menu, containing
     * multiple dish line items. Wrapped in a single DB transaction:
     * either the header + all items save together, or nothing saves at all.
     *
     * The UNIQUE(student_id, menu_id) constraint on ORDER_HEADER is the real
     * guarantee against double-ordering; this method also does a friendly
     * pre-check so the UI can show a clean message instead of a raw SQL error.
     */
    public int placeOrder(int studentId, int menuId, List<OrderItem> items) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Friendly pre-check (constraint below is the actual enforcement)
            PreparedStatement psCheck = conn.prepareStatement(
                    "SELECT order_id FROM ORDER_HEADER WHERE student_id = ? AND menu_id = ?");
            psCheck.setInt(1, studentId);
            psCheck.setInt(2, menuId);
            ResultSet rsCheck = psCheck.executeQuery();
            if (rsCheck.next()) {
                throw new IllegalStateException("You have already placed an order for this meal.");
            }

            PreparedStatement psHeader = conn.prepareStatement(
                    "INSERT INTO ORDER_HEADER (student_id, menu_id, order_time) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            psHeader.setInt(1, studentId);
            psHeader.setInt(2, menuId);
            psHeader.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            psHeader.executeUpdate();

            ResultSet keys = psHeader.getGeneratedKeys();
            keys.next();
            int orderId = keys.getInt(1);

            PreparedStatement psItem = conn.prepareStatement(
                    "INSERT INTO ORDER_ITEM (order_id, food_id, quantity, collected) VALUES (?, ?, ?, FALSE)");
            for (OrderItem item : items) {
                psItem.setInt(1, orderId);
                psItem.setInt(2, item.getFoodId());
                psItem.setInt(3, item.getQuantity());
                psItem.addBatch();
            }
            psItem.executeBatch();

            conn.commit();
            return orderId;
        } catch (SQLException | IllegalStateException e) {
            if (conn != null) conn.rollback();
            if (e instanceof SQLException) throw (SQLException) e;
            throw new SQLException(e.getMessage());
        } finally {
            if (conn != null) conn.setAutoCommit(true);
            if (conn != null) conn.close();
        }
    }
}
