package service;

import db.DBConnection;

import java.sql.*;

public class BillingService {

    /**
     * Generates (or refreshes) a student's bill for a given month by summing
     * quantity x cost across all their orders that month, then adjusts
     * mess_balance by the DELTA between the new total and whatever was
     * billed before (not the full total again) — otherwise calling this
     * twice for the same month would double-deduct the student's balance.
     * Both writes (BILL upsert + STUDENT balance update) happen in one
     * transaction so a crash never leaves a bill without a matching
     * deduction, or vice versa.
     */
    public double generateMonthlyBill(int studentId, String month) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sumSql = "SELECT COALESCE(SUM(oi.quantity * f.cost), 0) AS total " +
                    "FROM ORDER_ITEM oi " +
                    "JOIN FOOD_ITEM f ON oi.food_id = f.food_id " +
                    "JOIN ORDER_HEADER oh ON oi.order_id = oh.order_id " +
                    "JOIN DAILY_MENU dm ON oh.menu_id = dm.menu_id " +
                    "WHERE oh.student_id = ? AND DATE_FORMAT(dm.menu_date, '%Y-%m') = ?";
            PreparedStatement psSum = conn.prepareStatement(sumSql);
            psSum.setInt(1, studentId);
            psSum.setString(2, month);
            ResultSet rs = psSum.executeQuery();
            rs.next();
            double newTotal = rs.getDouble("total");

            // Find whatever this student was already billed for this month (0 if first time)
            PreparedStatement psExisting = conn.prepareStatement(
                    "SELECT total_amount FROM BILL WHERE student_id = ? AND month = ?");
            psExisting.setInt(1, studentId);
            psExisting.setString(2, month);
            ResultSet rsExisting = psExisting.executeQuery();
            double previousTotal = rsExisting.next() ? rsExisting.getDouble("total_amount") : 0.0;
            double delta = newTotal - previousTotal;

            PreparedStatement psBill = conn.prepareStatement(
                    "INSERT INTO BILL (student_id, month, total_amount) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE total_amount = VALUES(total_amount)");
            psBill.setInt(1, studentId);
            psBill.setString(2, month);
            psBill.setDouble(3, newTotal);
            psBill.executeUpdate();

            if (delta != 0.0) {
                PreparedStatement psBalance = conn.prepareStatement(
                        "UPDATE STUDENT SET mess_balance = mess_balance - ? WHERE student_id = ?");
                psBalance.setDouble(1, delta);
                psBalance.setInt(2, studentId);
                psBalance.executeUpdate();
            }

            conn.commit();
            return newTotal;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.setAutoCommit(true);
            if (conn != null) conn.close();
        }
    }

    /**
     * Read-only lookup for the student-facing "My Bill" screen — does NOT
     * touch mess_balance, just shows whatever was last generated.
     * Returns null if no bill has been generated for that student/month yet.
     */
    public Double viewBill(int studentId, String month) throws SQLException {
        String sql = "SELECT total_amount FROM BILL WHERE student_id = ? AND month = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, month);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble("total_amount") : null;
        }
    }
}
