package inventorysystem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import inventorysystem.models.User;

import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class StockManager extends JFrame {
    private JComboBox<String> productCombo;
    private JTextField restockField;
    private JTextField deductField;
    private JLabel currentStockLabel;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private Map<String, Integer> productMap;
    private Map<String, Integer> productStockMap;
    private JLabel totalProductsLabel;
    private JLabel totalValueLabel;
    private JLabel lowStockCountLabel;
    private User currentUser;
    
    public StockManager(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Stock Management - Restock & Deduct");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        getContentPane().setBackground(new Color(240, 248, 255));
        setLayout(new BorderLayout(10, 10));
        
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(new Color(240, 248, 255));
        
        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(33, 150, 243));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel headerLabel = new JLabel("STOCK MANAGEMENT DASHBOARD");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Statistics Panel
        JPanel statsPanel = createStatsPanel();
        topPanel.add(statsPanel, BorderLayout.CENTER);
        
        // Product selection and operations panel
        JPanel mainOpsPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        mainOpsPanel.setBackground(new Color(240, 248, 255));
        mainOpsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JPanel selectionPanel = createProductSelectionPanel();
        JPanel operationsPanel = createOperationsPanel();
        
        mainOpsPanel.add(selectionPanel);
        mainOpsPanel.add(operationsPanel);
        
        topPanel.add(mainOpsPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        
        createProductTable();
        
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadProducts();
        loadProductCombo();
        updateStatistics();
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 10));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel productsCard = createStatCard("Total Products", "0", new Color(33, 150, 243));
        totalProductsLabel = new JLabel("0");
        totalProductsLabel.setFont(new Font("Arial", Font.BOLD, 24));
        totalProductsLabel.setForeground(new Color(33, 150, 243));
        ((JLabel)((JPanel)productsCard.getComponent(1)).getComponent(0)).setText("0");
        
        JPanel valueCard = createStatCard("Total Value", "₱0", new Color(76, 175, 80));
        totalValueLabel = new JLabel("₱0");
        totalValueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        totalValueLabel.setForeground(new Color(76, 175, 80));
        
        JPanel lowStockCard = createStatCard("Low Stock Items", "0", new Color(255, 152, 0));
        lowStockCountLabel = new JLabel("0");
        lowStockCountLabel.setFont(new Font("Arial", Font.BOLD, 24));
        lowStockCountLabel.setForeground(new Color(255, 152, 0));
        
        JPanel outStockCard = createStatCard("Out of Stock", "0", new Color(244, 67, 54));
        JLabel outStockLabel = new JLabel("0");
        outStockLabel.setFont(new Font("Arial", Font.BOLD, 24));
        outStockLabel.setForeground(new Color(244, 67, 54));
        
        panel.add(productsCard);
        panel.add(valueCard);
        panel.add(lowStockCard);
        panel.add(outStockCard);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        titleLabel.setForeground(color);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel valuePanel = new JPanel();
        valuePanel.setBackground(Color.WHITE);
        valuePanel.add(valueLabel);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createProductSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 2),
            "🎯 Select Product",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 13),
            new Color(33, 150, 243)
        ));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel productLabel = new JLabel("Product:");
        productLabel.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(productLabel, gbc);
        
        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(250, 35));
        productCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        productCombo.addActionListener(e -> updateCurrentStock());
        gbc.gridx = 1;
        panel.add(productCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel stockLabel = new JLabel("Current Stock:");
        stockLabel.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(stockLabel, gbc);
        
        currentStockLabel = new JLabel("0");
        currentStockLabel.setFont(new Font("Arial", Font.BOLD, 20));
        currentStockLabel.setForeground(new Color(33, 150, 243));
        currentStockLabel.setBackground(new Color(240, 248, 255));
        currentStockLabel.setOpaque(true);
        currentStockLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 1),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        gbc.gridx = 1;
        panel.add(currentStockLabel, gbc);
        
        return panel;
    }
    
    private JPanel createOperationsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 2),
            "⚡ Stock Operations",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 13),
            new Color(76, 175, 80)
        ));
        
        JPanel restockPanel = new JPanel(new GridBagLayout());
        restockPanel.setBackground(new Color(240, 255, 240));
        restockPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 1),
            "📦 Restock"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;  
        gbc.gridy = 0;
        JLabel restockQtyLabel = new JLabel("Quantity to Add:");
        restockQtyLabel.setFont(new Font("Arial", Font.BOLD, 12));
        restockPanel.add(restockQtyLabel, gbc);
        
        restockField = new JTextField(10);
        restockField.setFont(new Font("Arial", Font.PLAIN, 14));
        restockField.setHorizontalAlignment(JTextField.CENTER);
        restockField.setBorder(BorderFactory.createLineBorder(new Color(76, 175, 80), 1));
        gbc.gridx = 1;
        restockPanel.add(restockField, gbc);
        
        JButton restockButton = new JButton("Add Stock");
        restockButton.setBackground(new Color(76, 175, 80));
        restockButton.setForeground(Color.BLACK);
        restockButton.setFont(new Font("Arial", Font.BOLD, 12));
        restockButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        restockButton.addActionListener(e -> {
            String quantityStr = restockField.getText().trim();
            if (!quantityStr.isEmpty()) {
                try {
                    int quantity = Integer.parseInt(quantityStr);
                    updateStock("restock", quantity);
                    restockField.setText("");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a quantity!");
            }
        }); 
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        restockPanel.add(restockButton, gbc);
        
        JPanel deductPanel = new JPanel(new GridBagLayout());
        deductPanel.setBackground(new Color(255, 240, 240));
        deductPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(244, 67, 54), 1),
            "💰 Record Sale"
        ));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel deductQtyLabel = new JLabel("Quantity to Deduct:");
        deductQtyLabel.setFont(new Font("Arial", Font.BOLD, 12));
        deductPanel.add(deductQtyLabel, gbc);
        
        deductField = new JTextField(10);
        deductField.setFont(new Font("Arial", Font.PLAIN, 14));
        deductField.setHorizontalAlignment(JTextField.CENTER);
        deductField.setBorder(BorderFactory.createLineBorder(new Color(244, 67, 54), 1));
        gbc.gridx = 1;
        deductPanel.add(deductField, gbc);
        
        JButton deductButton = new JButton("💸 Record Sale");
        deductButton.setBackground(new Color(244, 67, 54));
        deductButton.setForeground(Color.BLACK);
        deductButton.setFont(new Font("Arial", Font.BOLD, 12));
        deductButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deductButton.addActionListener(e -> {
            String quantityStr = deductField.getText().trim();
            if (!quantityStr.isEmpty()) {
                try {
                    int quantity = Integer.parseInt(quantityStr);
                    updateStock("deduct", quantity);
                    deductField.setText("");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a quantity!");
            }
        });
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        deductPanel.add(deductButton, gbc);
        
        panel.add(restockPanel);
        panel.add(deductPanel);
        
        return panel;
    }
    
    private void createProductTable() {
        String[] columns = {"ID", "Product Name", "Category", "Current Stock", "Threshold", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3 || columnIndex == 4) {
                    return Integer.class;
                }
                return String.class;
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setFont(new Font("Arial", Font.PLAIN, 12));
        productTable.setRowHeight(30);
        productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(new Color(33, 150, 243));
        productTable.getTableHeader().setForeground(Color.BLACK);
        productTable.setSelectionBackground(new Color(33, 150, 243, 50));
        productTable.setShowGrid(true);
        productTable.setGridColor(new Color(200, 200, 200));
        
        sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);
        
        productTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = tableModel.getValueAt(row, 5).toString();
                if (!isSelected) {
                    if (status.equals("Low Stock")) {
                        c.setBackground(new Color(255, 200, 100));
                        c.setForeground(Color.BLACK);   
                        setHorizontalAlignment(CENTER);
                    } else if (status.equals("Out of Stock")) {
                        c.setBackground(new Color(255, 100, 100));
                        c.setForeground(Color.WHITE);
                        setHorizontalAlignment(CENTER);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                        setHorizontalAlignment(CENTER);
                    }
                }
                return c;
            }
        });
        
        productTable.getColumnModel().getColumn(0).setMaxWidth(50);
        productTable.getColumnModel().getColumn(0).setCellRenderer(new CenterRenderer());
        productTable.getColumnModel().getColumn(3).setCellRenderer(new CenterRenderer());
        productTable.getColumnModel().getColumn(4).setCellRenderer(new CenterRenderer());
        productTable.getColumnModel().getColumn(5).setCellRenderer(new CenterRenderer());
        
        JScrollPane tableScroll = new JScrollPane(productTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 2),
            "📋 Inventory List (Click column headers to sort)",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 13),
            new Color(33, 150, 243)
        ));
        add(tableScroll, BorderLayout.CENTER);
    }
    
    class CenterRenderer extends javax.swing.table.DefaultTableCellRenderer {
        public CenterRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
        }
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        
        JButton refreshButton = new JButton("↻ Refresh All");
        refreshButton.setBackground(new Color(33, 150, 243));
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> {
            loadProducts();
            loadProductCombo();
            updateStatistics();
            JOptionPane.showMessageDialog(this, "Data refreshed successfully!");
        });
        
        JButton sortByStockBtn = new JButton("Sort by Stock (Low to High)");
        sortByStockBtn.setBackground(new Color(76, 175, 80));
        sortByStockBtn.setForeground(Color.BLACK);
        sortByStockBtn.setFont(new Font("Arial", Font.BOLD, 12));
        sortByStockBtn.setPreferredSize(new Dimension(200, 40));
        sortByStockBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sortByStockBtn.addActionListener(e -> {
            if (sorter != null) {
                sorter.setSortKeys(java.util.Collections.singletonList(
                    new RowSorter.SortKey(3, SortOrder.ASCENDING)
                )); 
            } 
        });
        
        JButton sortByNameBtn = new JButton("🔤 Sort by Name");
        sortByNameBtn.setBackground(new Color(255, 152, 0));
        sortByNameBtn.setForeground(Color.BLACK);
        sortByNameBtn.setFont(new Font("Arial", Font.BOLD, 12));
        sortByNameBtn.setPreferredSize(new Dimension(150, 40));
        sortByNameBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sortByNameBtn.addActionListener(e -> {
            if (sorter != null) {
                sorter.setSortKeys(java.util.Collections.singletonList(
                    new RowSorter.SortKey(1, SortOrder.ASCENDING)
                ));
            }
        });
        
        JButton clearSortBtn = new JButton("❌ Clear Sort");
        clearSortBtn.setBackground(new Color(158, 158, 158));
        clearSortBtn.setForeground(Color.BLACK);
        clearSortBtn.setFont(new Font("Arial", Font.BOLD, 12));
        clearSortBtn.setPreferredSize(new Dimension(120, 40));
        clearSortBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearSortBtn.addActionListener(e -> {
            if (sorter != null) {
                sorter.setSortKeys(null);
            }
        });
        
        panel.add(refreshButton);
        panel.add(sortByStockBtn);
        panel.add(sortByNameBtn);
        panel.add(clearSortBtn);
        
        return panel;
    }
    
    private void updateStatistics() {
        String sql = "SELECT " +
                     "COUNT(*) as total_products, " +
                     "SUM(unit_price * stock_quantity) as total_value, " +
                     "COUNT(CASE WHEN stock_quantity <= low_stock_threshold AND stock_quantity > 0 THEN 1 END) as low_stock_count, " +
                     "COUNT(CASE WHEN stock_quantity = 0 THEN 1 END) as out_of_stock_count " +
                     "FROM products WHERE user_id = ?";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, currentUser.getUserId());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                updateStatCardValue(0, String.valueOf(rs.getInt("total_products")));
                updateStatCardValue(1, String.format("₱%,.2f", rs.getDouble("total_value")));
                updateStatCardValue(2, String.valueOf(rs.getInt("low_stock_count")));
                updateStatCardValue(3, String.valueOf(rs.getInt("out_of_stock_count")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void updateStatCardValue(int cardIndex, String value) {
        Component[] components = ((JPanel)((JPanel)getContentPane().getComponent(0)).getComponent(1)).getComponents();
        if (cardIndex < components.length) {
            JPanel card = (JPanel) components[cardIndex];
            JPanel valuePanel = (JPanel) card.getComponent(1);
            JLabel valueLabel = (JLabel) valuePanel.getComponent(0);
            valueLabel.setText(value);
        }
    }
    
    private void loadProductCombo() {
        productCombo.removeAllItems();
        productMap = new HashMap<>();
        productStockMap = new HashMap<>();
        
        String sql = "SELECT p.product_id, p.product_name, c.category_name, p.stock_quantity " +
                     "FROM products p JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.user_id = ? " +
                     "ORDER BY p.product_name";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, currentUser.getUserId());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String display = rs.getString("product_name") + " (" + rs.getString("category_name") + ")";
                int id = rs.getInt("product_id");
                int stock = rs.getInt("stock_quantity");
                productCombo.addItem(display);
                productMap.put(display, id);
                productStockMap.put(display, stock);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }
    
    private void updateCurrentStock() {
        String selected = (String) productCombo.getSelectedItem();
        if (selected != null && productStockMap.containsKey(selected)) {
            int stock = productStockMap.get(selected);
            currentStockLabel.setText(String.valueOf(stock));
            if (stock <= 0) {
                currentStockLabel.setForeground(Color.RED);
                currentStockLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.RED, 1),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            } else if (stock <= 10) {
                currentStockLabel.setForeground(new Color(255, 152, 0));
                currentStockLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 152, 0), 1),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            } else {
                currentStockLabel.setForeground(new Color(76, 175, 80));
                currentStockLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(76, 175, 80), 1),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
        }
    }
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                     "p.stock_quantity, p.low_stock_threshold, " +
                     "CASE " +
                     "WHEN p.stock_quantity <= 0 THEN 'Out of Stock' " +
                     "WHEN p.stock_quantity <= p.low_stock_threshold THEN 'Low Stock' " +
                     "ELSE 'In Stock' END as status " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.user_id = ? " +
                     "ORDER BY p.product_id";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, currentUser.getUserId());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("product_id"));
                row.add(rs.getString("product_name"));
                row.add(rs.getString("category_name"));
                row.add(rs.getInt("stock_quantity"));
                row.add(rs.getInt("low_stock_threshold"));
                row.add(rs.getString("status"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }
    
    private void updateStock(String operation, int quantity) {
        String selected = (String) productCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a product!");
            return;
        }
        
        if (quantity <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be greater than zero!");
            return;
        }
        
        int productId = productMap.get(selected);
        int currentStock = productStockMap.get(selected);
        int newStock;
        String operationName;
        
        if (operation.equals("restock")) {
            newStock = currentStock + quantity;
            operationName = "restocked";
        } else {
            if (quantity > currentStock) {
                JOptionPane.showMessageDialog(this, 
                    "❌ Cannot deduct! Current stock is " + currentStock + " units.\n" +
                    "You are trying to deduct " + quantity + " units.",
                    "Insufficient Stock", JOptionPane.ERROR_MESSAGE);
                return;
            }
            newStock = currentStock - quantity;
            operationName = "sold";
        }
        
        String sql = "UPDATE products SET stock_quantity = ? WHERE product_id = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, newStock);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, currentUser.getUserId());
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "✅ Successfully " + operationName + " " + quantity + " unit(s)!\n" +
                    "New stock level: " + newStock);
                
                productStockMap.put(selected, newStock);
                updateCurrentStock();
                loadProducts();
                updateStatistics();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating stock: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}