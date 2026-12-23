package ui;

import model.DailyMenu;
import model.FoodItem;
import model.OrderItem;
import model.Student;
import service.BillingService;
import service.MenuService;
import service.OrderService;
import service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentOrderFrame extends JFrame {

    private final MenuService menuService = new MenuService();
    private final OrderService orderService = new OrderService();
    private final BillingService billingService = new BillingService();
    private final StudentService studentService = new StudentService();

    private DailyMenu currentMenu;
    private JLabel statusLabel;
    private JPanel itemsPanel;
    private final Map<Integer, JSpinner> spinners = new LinkedHashMap<>(); // foodId -> spinner

    private final int studentId;
    private final String studentName;
    private String mealType = "DINNER";
    private JLabel header;
    private JComboBox<String> mealTypeCombo;

    public StudentOrderFrame(int studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;

        setTitle("Student Order - " + studentName);
        setSize(900, 650);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- Top bar: back button + title ---
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backBtn = new JButton("< Back");
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        header = new JLabel(mealType + " menu - " + java.time.LocalDate.now()
                + "  |  Ordering as: " + studentName, SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(header, BorderLayout.CENTER);

        JPanel mealTypeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        mealTypeRow.add(new JLabel("Meal:"));
        mealTypeCombo = new JComboBox<>(new String[]{"BREAKFAST", "LUNCH", "DINNER"});
        mealTypeCombo.setSelectedItem(mealType);
        mealTypeCombo.addActionListener(e -> {
            mealType = (String) mealTypeCombo.getSelectedItem();
            header.setText(mealType + " menu - " + java.time.LocalDate.now()
                    + "  |  Ordering as: " + studentName);
            spinners.clear();
            itemsPanel.removeAll();
            statusLabel.setText(" ");
            loadMenu();
        });
        mealTypeRow.add(mealTypeCombo);
        topPanel.add(mealTypeRow, BorderLayout.EAST);

        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(topPanel, BorderLayout.NORTH);

        // --- Tabs: Order Food / My Bill ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabs.addTab("Order Food", buildOrderPanel());
        tabs.addTab("My Bill", buildMyBillPanel());
        add(tabs, BorderLayout.CENTER);

        loadMenu();
    }

    private JPanel buildOrderPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(10, 10));

        // --- Center: scrollable list of items with spinners ---
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        wrapper.add(scrollPane, BorderLayout.CENTER);

        // --- Bottom: status label + submit button ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton submitBtn = new JButton("Place order");
        submitBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        submitBtn.setPreferredSize(new Dimension(200, 45));
        submitBtn.addActionListener(e -> placeOrder());
        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        JPanel btnWrap = new JPanel();
        btnWrap.add(submitBtn);
        bottomPanel.add(btnWrap, BorderLayout.SOUTH);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 15, 10));
        wrapper.add(bottomPanel, BorderLayout.SOUTH);

        return wrapper;
    }

    /**
     * Read-only bill view for the student: shows the current mess balance
     * and whatever bill the admin has generated for the chosen month.
     * Does NOT recalculate or touch the balance — that stays an admin action,
     * so a student can't repeatedly trigger balance changes just by viewing.
     */
    private JPanel buildMyBillPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        JTextField monthField = new JTextField(LocalDate.now().toString().substring(0, 7));
        formPanel.add(new JLabel("Month (YYYY-MM):"));
        formPanel.add(monthField);

        JLabel balanceLabel = new JLabel("Current mess balance: -");
        balanceLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        formPanel.add(balanceLabel);
        formPanel.add(new JLabel(""));

        JButton viewBtn = new JButton("View my bill");
        viewBtn.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        viewBtn.addActionListener(e -> {
            String month = monthField.getText().trim();
            if (!month.matches("\\d{4}-\\d{2}")) {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("Month must be in YYYY-MM format.");
                return;
            }
            try {
                Double total = billingService.viewBill(studentId, month);
                if (total == null) {
                    resultLabel.setForeground(Color.RED);
                    resultLabel.setText("No bill generated yet for " + month + " — ask admin to generate it.");
                } else {
                    resultLabel.setForeground(new Color(0, 130, 0));
                    resultLabel.setText(String.format("Bill for %s: Rs.%.2f", month, total));
                }
                Student refreshed = studentService.getStudentById(studentId);
                if (refreshed != null) {
                    balanceLabel.setText(String.format("Current mess balance: Rs.%.2f", refreshed.getMessBalance()));
                }
            } catch (SQLException ex) {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        JPanel centerWrap = new JPanel();
        centerWrap.add(viewBtn);
        panel.add(centerWrap, BorderLayout.CENTER);
        panel.add(resultLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadMenu() {
        try {
            Date today = Date.valueOf(java.time.LocalDate.now());
            currentMenu = menuService.getMenuForDate(today, mealType);
            if (currentMenu == null) {
                itemsPanel.add(new JLabel("No " + mealType + " menu published for today yet."));
                itemsPanel.revalidate();
                itemsPanel.repaint();
                return;
            }
            String currentCategory = null;
            for (FoodItem item : currentMenu.getListedItems()) {
                if (!item.getCategory().equals(currentCategory)) {
                    currentCategory = item.getCategory();
                    JLabel catLabel = new JLabel(currentCategory);
                    catLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
                    catLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
                    itemsPanel.add(catLabel);
                }
                itemsPanel.add(buildItemRow(item));
            }
            itemsPanel.revalidate();
            itemsPanel.repaint();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading menu: " + e.getMessage());
        }
    }

    private JPanel buildItemRow(FoodItem item) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(4, 0, 4, 0),
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY)));

        JLabel nameLabel = new JLabel(item.getName() + "   -   Rs." + item.getCost());
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));

        // Spinner replaces the old double-click table cell — clearer affordance,
        // click the up/down arrows or type a number directly.
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
        spinner.setPreferredSize(new Dimension(70, 30));
        spinners.put(item.getFoodId(), spinner);

        JPanel spinnerWrap = new JPanel();
        spinnerWrap.add(new JLabel("Qty:"));
        spinnerWrap.add(spinner);

        row.add(nameLabel, BorderLayout.CENTER);
        row.add(spinnerWrap, BorderLayout.EAST);
        return row;
    }

    private void placeOrder() {
        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<Integer, JSpinner> entry : spinners.entrySet()) {
            int qty = (int) entry.getValue().getValue();
            if (qty > 0) {
                items.add(new OrderItem(entry.getKey(), qty));
            }
        }
        if (items.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Select at least one item with quantity > 0.");
            return;
        }
        try {
            int orderId = orderService.placeOrder(studentId, currentMenu.getMenuId(), items);
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("Order placed successfully! Order ID: " + orderId
                    + "  (window stays open — use Back to return home)");
            // Reset spinners and disable further edits for this meal instead of closing the window
            for (JSpinner spinner : spinners.values()) {
                spinner.setValue(0);
                spinner.setEnabled(false);
            }
        } catch (SQLException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Could not place order: " + e.getMessage());
        }
    }
}
