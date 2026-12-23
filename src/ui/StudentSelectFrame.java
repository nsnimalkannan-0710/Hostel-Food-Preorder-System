package ui;

import model.Student;
import service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StudentSelectFrame extends JFrame {

    public StudentSelectFrame() {
        setTitle("Select Student");
        setSize(450, 220);
        setMinimumSize(new Dimension(450, 220));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("Who are you ordering as?", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(header, BorderLayout.NORTH);

        JComboBox<Student> studentCombo = new JComboBox<>();
        JPanel centerPanel = new JPanel();
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        centerPanel.add(studentCombo);
        add(centerPanel, BorderLayout.CENTER);

        try {
            List<Student> students = new StudentService().getAllStudents();
            for (Student s : students) studentCombo.addItem(s);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        JButton continueBtn = new JButton("Continue");
        continueBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        continueBtn.addActionListener(e -> {
            Student selected = (Student) studentCombo.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "No students found — check the STUDENT table.");
                return;
            }
            new StudentOrderFrame(selected.getStudentId(), selected.getName()).setVisible(true);
            dispose();
        });
        bottomPanel.add(backBtn, BorderLayout.WEST);
        bottomPanel.add(continueBtn, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
        add(bottomPanel, BorderLayout.SOUTH);
    }
}
