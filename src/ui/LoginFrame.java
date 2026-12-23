package ui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Hostel Food Pre-Order System");
        setSize(600, 400);
        setMinimumSize(new Dimension(500, 350));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 15, 15));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JLabel title = new JLabel("Select your role", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton studentBtn = new JButton("Student");
        JButton kitchenBtn = new JButton("Kitchen team");
        JButton adminBtn = new JButton("Admin");
        for (JButton b : new JButton[]{studentBtn, kitchenBtn, adminBtn}) {
            b.setFont(new Font("SansSerif", Font.PLAIN, 16));
        }

        studentBtn.addActionListener(e -> {
            new StudentSelectFrame().setVisible(true);
            dispose();
        });
        kitchenBtn.addActionListener(e -> {
            new KitchenDashboardFrame().setVisible(true);
            dispose();
        });
        adminBtn.addActionListener(e -> {
            new AdminDashboardFrame().setVisible(true);
            dispose();
        });

        add(title);
        add(studentBtn);
        add(kitchenBtn);
        add(adminBtn);
    }
}
