package ui;

import model.FoodItem;
import service.KitchenService;
import service.MenuService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KitchenDashboardFrame extends JFrame {

    private final MenuService menuService = new MenuService();
    private final KitchenService kitchenService = new KitchenService();

    private JList<FoodItem> catalogList;
    private DefaultListModel<FoodItem> catalogModel;
    private DefaultTableModel countsModel;
    private JComboBox<String> mealTypeCombo;

    public KitchenDashboardFrame() {
        setTitle("Kitchen dashboard");
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backBtn = new JButton("< Back");
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        JLabel header = new JLabel("Kitchen dashboard", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(header, BorderLayout.CENTER);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabs.addTab("Publish menu", buildPublishPanel());
        tabs.addTab("Final counts (to cook)", buildCountsPanel());
        add(tabs, BorderLayout.CENTER);

        loadCatalog();
    }

    private JPanel buildPublishPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        catalogModel = new DefaultListModel<>();
        catalogList = new JList<>(catalogModel);
        catalogList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        catalogList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JPanel northPanel = new JPanel(new BorderLayout(10, 5));
        JPanel mealTypeRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        mealTypeRow.add(new JLabel("Meal:"));
        mealTypeCombo = new JComboBox<>(new String[]{"BREAKFAST", "LUNCH", "DINNER"});
        mealTypeCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        mealTypeRow.add(mealTypeCombo);
        northPanel.add(mealTypeRow, BorderLayout.NORTH);
        northPanel.add(new JLabel("Select today's items for the chosen meal (ctrl/shift-click for multiple):"), BorderLayout.SOUTH);
        panel.add(northPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(catalogList), BorderLayout.CENTER);

        JButton publishBtn = new JButton("Publish menu for today");
        publishBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        publishBtn.addActionListener(e -> publishMenu());
        panel.add(publishBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        countsModel = new DefaultTableModel(new Object[]{"Food", "Total quantity to cook"}, 0);
        JTable table = new JTable(countsModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(28);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JLabel menuIdLabel = new JLabel("Menu ID:");
        JTextField menuIdField = new JTextField("1", 5);
        JButton refreshBtn = new JButton("Refresh counts");
        refreshBtn.addActionListener(e -> {
            try {
                int menuId = Integer.parseInt(menuIdField.getText().trim());
                loadCounts(menuId);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric menu ID.");
            }
        });
        controls.add(menuIdLabel);
        controls.add(menuIdField);
        controls.add(refreshBtn);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private void loadCatalog() {
        try {
            catalogModel.clear();
            for (FoodItem item : menuService.getAllFoodItems()) {
                catalogModel.addElement(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading catalog: " + e.getMessage());
        }
    }

    private void publishMenu() {
        List<FoodItem> selected = catalogList.getSelectedValuesList();
        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select at least one item.");
            return;
        }
        List<Integer> foodIds = new ArrayList<>();
        for (FoodItem f : selected) foodIds.add(f.getFoodId());

        String mealType = (String) mealTypeCombo.getSelectedItem();
        try {
            int menuId = menuService.publishMenu(
                    Date.valueOf(java.time.LocalDate.now()), mealType, foodIds);
            JOptionPane.showMessageDialog(this, mealType + " menu published. Menu ID: " + menuId);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error publishing menu: " + e.getMessage());
        }
    }

    private void loadCounts(int menuId) {
        try {
            countsModel.setRowCount(0);
            Map<String, Integer> counts = kitchenService.getFinalCounts(menuId);
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                countsModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading counts: " + e.getMessage());
        }
    }
}
