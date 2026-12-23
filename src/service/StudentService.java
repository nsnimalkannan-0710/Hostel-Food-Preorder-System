package service;

import db.DBConnection;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentService {

    /** Used to refresh a single student's balance after billing (student's own "My Bill" screen). */
    public Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT * FROM STUDENT WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("room_no"),
                        rs.getDouble("mess_balance"));
            }
            return null;
        }
    }

    /** Used to populate the student-selection dropdown at login. */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM STUDENT ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("room_no"),
                        rs.getDouble("mess_balance")));
            }
        }
        return list;
    }
}
