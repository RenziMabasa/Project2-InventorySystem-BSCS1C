package inventorysystem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class RestockManager extends JFrame {
    private JComboBox<String> productCombo;
    private JTextField quantityField;
    private JLabel currentStockLabel;
    private JLabel productNameLabel;
    private JLabel productPriceLabel;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private Map<String, Integer> productMap;
    private Map<String, Integer> productStockMap;
    private Map<String, String> productNameMap;
    
    public RestockManager() {
        setTitle("Restock Products - Add Stock");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        getContentPane().setBackground(new Color(240, 248, 255));
        setLayout(new BorderLayout(10, 10));
        
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(new Color(240, 248, 255));
        
        // Product selection panel
        JPanel selectionPanel = new JPanel(new GridBagLayout());
        selectionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 2),
            "📦 Select Product to Restock",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 14),
            new Color(76, 175, 80)
        ));
        selectionPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel productLabel = new JLabel("Product:");
        productLabel.setFont(new Font("Arial", Font.BOLD, 13));
        selectionPanel.add(productLabel, gbc);
        
        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(350, 30));
        productCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        productCombo.addActionListener(e -> updateProductInfo());
        gbc.gridx = 1;
        selectionPanel.add(productCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel nameLabel = new JLabel("Product Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        selectionPanel.add(nameLabel, gbc);
        
        productNameLabel = new JLabel("-");
        productNameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        productNameLabel.setForeground(new Color(33, 150, 243));
        gbc.gridx = 1;
        selectionPanel.add(productNameLabel, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel priceLabel = new JLabel("Unit Price:");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 13));
        selectionPanel.add(priceLabel, gbc);
        
        productPriceLabel = new JLabel("-");
        productPriceLabel.setFont(new Font("Arial", Font.BOLD, 13));
        productPriceLabel.setForeground(new Color(76, 175, 80));
        gbc.gridx = 1;
        selectionPanel.add(productPriceLabel, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel stockLabel = new JLabel("Current Stock:");
        stockLabel.setFont(new Font("Arial", Font.BOLD, 13));
        selectionPanel.add(stockLabel, gbc);
        
        currentStockLabel = new JLabel("0");
        currentStockLabel.setFont(new Font("Arial", Font.BOLD, 16));
        currentStockLabel.setForeground(new Color(255, 87, 34));
        gbc.gridx = 1;
        selectionPanel.add(currentStockLabel, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel qtyLabel = new JLabel("Quantity to Add:");
        qtyLabel.setFont(new Font("Arial", Font.BOLD, 13));
        selectionPanel.add(qtyLabel, gbc);
        
        quantityField = new JTextField(10);
        quantityField.setFont(new Font("Arial", Font.PLAIN, 14));
        quantityField.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1));
        gbc.gridx = 1;
        selectionPanel.add(quantityField, gbc);
        
        JButton restockButton = new JButton("✅ Add Stock");
        restockButton.setBackground(new Color(76, 175, 80));
        restockButton.setForeground(Color.BLACK);
        restockButton.setFont(new Font("Arial", Font.BOLD, 14));
        restockButton.setPreferredSize(new Dimension(150, 40));
        restockButton.addActionListener(e -> restockProduct());
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        selectionPanel.add(restockButton, gbc);
        
        topPanel.add(selectionPanel, BorderLayout.NORTH);
        
        // Quick add buttons
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        quickPanel.setBackground(Color.WHITE);
        quickPanel.setBorder(BorderFactory.createTitledBorder("⚡ Quick Add Quantities"));
        
        int[] quantities = {5, 10, 20, 50, 100};
        for (int qty : quantities) {
            JButton qtyBtn = new JButton("+" + qty);
            qtyBtn.setBackground(new Color(224, 224, 224));
            qtyBtn.setForeground(Color.BLACK);
            qtyBtn.setFont(new Font("Arial", Font.BOLD, 12));
            qtyBtn.setPreferredSize(new Dimension(70, 35));
            qtyBtn.addActionListener(e -> quantityField.setText(String.valueOf(qty)));
            quickPanel.add(qtyBtn);
        }
        
        topPanel.add(quickPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);
        
        // Products table
        String[] columns = {"ID", "Product Name", "Category", "Current Stock", "Threshold", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setFont(new Font("Arial", Font.PLAIN, 12));
        productTable.setRowHeight(25);
        
        productTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = tableModel.getValueAt(row, 5).toString();
                if (!isSelected) {
                    if (status.equals("Low Stock")) {
                        c.setBackground(new java.awt.Color(255, 200, 100));
                    } else if (status.equals("Out of Stock")) {
                        c.setBackground(new java.awt.Color(255, 100, 100));
                        c.setForeground(java.awt.Color.WHITE);
                    } else {
                        c.setBackground(java.awt.Color.WHITE);
                        c.setForeground(java.awt.Color.BLACK);
                    }
                }
                return c;
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(productTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Current Inventory"));
        add(tableScroll, BorderLayout.CENTER);
        
        // Refresh button panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(240, 248, 255));
        JButton refreshButton = new JButton("🔄 Refresh");
        refreshButton.setBackground(new Color(33, 150, 243));
        refreshButton.setForeground(Color.BLACK);
        refreshButton.addActionListener(e -> {
            loadProducts();
            loadProductCombo();
        });
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadProducts();
        loadProductCombo();
    }
    
    @SuppressWarnings("unused")
    private void loadProductCombo() {
        productCombo.removeAllItems();
        productMap = new HashMap<>();
        productStockMap = new HashMap<>();
        productNameMap = new HashMap<>();
        
        String sql = "SELECT p.product_id, p.product_name, c.category_name, p.unit_price, p.stock_quantity " +
                     "FROM products p JOIN categories c ON p.category_id = c.category_id " +
                     "ORDER BY p.product_name";
        
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String display = rs.getString("product_name") + " (" + rs.getString("category_name") + ")";
                int id = rs.getInt("product_id");
                int stock = rs.getInt("stock_quantity");
                String name = rs.getString("product_name");
                double price = rs.getDouble("unit_price");
                
                productCombo.addItem(display);
                productMap.put(display, id);
                productStockMap.put(display, stock);
                productNameMap.put(display, name);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void updateProductInfo() {
        String selected = (String) productCombo.getSelectedItem();
        if (selected != null) {
            int stock = productStockMap.get(selected);
            String name = productNameMap.get(selected);
            
            productNameLabel.setText(name);
            currentStockLabel.setText(String.valueOf(stock));
            
            if (stock <= 0) {
                currentStockLabel.setForeground(Color.RED);
            } else if (stock <= 10) {
                currentStockLabel.setForeground(new Color(255, 152, 0));
            } else {
                currentStockLabel.setForeground(new Color(76, 175, 80));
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
                     "ORDER BY p.stock_quantity ASC";
        
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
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
        }
    }
    
    private void restockProduct() {
        String selected = (String) productCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a product!");
            return;
        }
        
        String quantityStr = quantityField.getText().trim();
        if (quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter quantity to add!");
            return;
        }
        
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero!");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number!");
            return;
        }
        
        int productId = productMap.get(selected);
        int currentStock = productStockMap.get(selected);
        int newStock = currentStock + quantity;
        
        String sql = "UPDATE products SET stock_quantity = ? WHERE product_id = ?";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, newStock);
            pstmt.setInt(2, productId);
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, 
                "✅ Successfully added " + quantity + " units!\n" +
                "Product: " + productNameMap.get(selected) + "\n" +
                "New stock level: " + newStock);
            
            quantityField.setText("");
            loadProducts();
            loadProductCombo();
            updateProductInfo();
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}