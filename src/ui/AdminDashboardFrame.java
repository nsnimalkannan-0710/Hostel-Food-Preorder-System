package ui;

import service.AnalyticsService;
import service.BillingService;
import service.StudentService;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AdminDashboardFrame extends JFrame {

    private final AnalyticsService analyticsService = new AnalyticsService();
    private final BillingService billingService = new BillingService();
    private final StudentService studentService = new StudentService();

    public AdminDashboardFrame() {
        setTitle("Admin dashboard - analytics");
        setSize(1050, 700);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backBtn = new JButton("< Back");
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        JLabel header = new JLabel("Admin dashboard", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(header, BorderLayout.CENTER);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabs.addTab("Student orders (who ordered what)", buildStudentOrdersPanel());
        tabs.addTab("Billing", buildBillingPanel());
        tabs.addTab("Most listed foods", buildTablePanel("listed"));
        tabs.addTab("Most selected foods", buildTablePanel("selected"));
        tabs.addTab("No-show rate", buildNoShowPanel());
        add(tabs, BorderLayout.CENTER);
    }

    /** The new view: every order line item with the student's name attached. */
    private JPanel buildStudentOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Student", "Room", "Date", "Meal", "Food", "Qty", "Collected?", "Order time"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(26);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);
                List<Object[]> rows = analyticsService.getAllOrderDetails();
                for (Object[] row : rows) model.addRow(row);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        panel.add(refreshBtn, BorderLayout.SOUTH);

        // Load automatically when the tab is first built
        refreshBtn.doClick();
        return panel;
    }

    /** Generate/refresh a student's monthly bill — wired to BillingService's transactional method. */
    private JPanel buildBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));

        JComboBox<Student> studentCombo = new JComboBox<>();
        try {
            for (Student s : studentService.getAllStudents()) studentCombo.addItem(s);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }

        JTextField monthField = new JTextField(LocalDate.now().toString().substring(0, 7)); // YYYY-MM

        formPanel.add(new JLabel("Student:"));
        formPanel.add(studentCombo);
        formPanel.add(new JLabel("Month (YYYY-MM):"));
        formPanel.add(monthField);

        JButton generateBtn = new JButton("Generate / Refresh Bill");
        generateBtn.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        generateBtn.addActionListener(e -> {
            Student selected = (Student) studentCombo.getSelectedItem();
            String month = monthField.getText().trim();
            if (selected == null) {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("No student selected.");
                return;
            }
            if (!month.matches("\\d{4}-\\d{2}")) {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("Month must be in YYYY-MM format, e.g. " + LocalDate.now().toString().substring(0, 7));
                return;
            }
            try {
                double total = billingService.generateMonthlyBill(selected.getStudentId(), month);
                resultLabel.setForeground(new Color(0, 130, 0));
                resultLabel.setText(String.format(
                        "Bill generated for %s (%s): Rs.%.2f  -  deducted from mess balance",
                        selected.getName(), month, total));
            } catch (SQLException ex) {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("Error generating bill: " + ex.getMessage());
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        JPanel centerWrap = new JPanel();
        centerWrap.add(generateBtn);
        panel.add(centerWrap, BorderLayout.CENTER);
        panel.add(resultLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTablePanel(String type) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Food", "Count"}, 0);
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(28);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton loadBtn = new JButton("Load");
        loadBtn.addActionListener(e -> {
            try {
                Map<String, Integer> data = type.equals("listed")
                        ? analyticsService.mostListedFoods()
                        : analyticsService.mostSelectedFoods();
                model.setRowCount(0);
                for (Map.Entry<String, Integer> entry : data.entrySet()) {
                    model.addRow(new Object[]{entry.getKey(), entry.getValue()});
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        panel.add(loadBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildNoShowPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel resultLabel = new JLabel("Click 'Calculate' to view no-show rate", SwingConstants.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(resultLabel, BorderLayout.CENTER);

        JButton calcBtn = new JButton("Calculate");
        calcBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        calcBtn.addActionListener(e -> {
            try {
                double rate = analyticsService.noShowRate();
                resultLabel.setText(String.format("No-show rate: %.2f%%", rate));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        JPanel btnWrap = new JPanel();
        btnWrap.add(calcBtn);
        panel.add(btnWrap, BorderLayout.SOUTH);
        return panel;
    }
}
