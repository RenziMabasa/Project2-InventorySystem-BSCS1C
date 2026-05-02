package inventorysystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import inventorysystem.models.User;

import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class LowStockView extends JFrame {
    private JTable lowStockTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;
    private User currentUser;  // ADD THIS FIELD
    
    public LowStockView(User currentUser) {  // MODIFIED: Added User parameter
        this.currentUser = currentUser;  // ADD THIS LINE
        setTitle("Low Stock Alert Viewer");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        setLayout(new BorderLayout(10, 10));
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(255, 87, 34));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("⚠ LOW STOCK & OUT OF STOCK ALERTS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Summary panel
        JPanel summaryPanel = new JPanel();
        summaryLabel = new JLabel();
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        summaryPanel.add(summaryLabel);
        add(summaryPanel, BorderLayout.SOUTH);
        
        // Table
        String[] columns = {"ID", "Product Name", "Category", "Current Stock", "Threshold", "Status", "Action Needed"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        lowStockTable = new JTable(tableModel);
        lowStockTable.setFont(new Font("Arial", Font.PLAIN, 12));
        lowStockTable.setRowHeight(25);
        
        // Color rows based on status
        lowStockTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = tableModel.getValueAt(row, 5).toString();
                if (!isSelected) {
                    if (status.equals("Out of Stock")) {
                        c.setBackground(new java.awt.Color(255, 100, 100));
                        c.setForeground(java.awt.Color.WHITE);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (status.equals("Low Stock")) {
                        c.setBackground(new java.awt.Color(255, 200, 100));
                        c.setForeground(java.awt.Color.BLACK);
                    } else {
                        c.setBackground(java.awt.Color.WHITE);
                        c.setForeground(java.awt.Color.BLACK);
                    }
                }
                return c;
            }
        });
        
        // Set column widths
        lowStockTable.getColumnModel().getColumn(0).setMaxWidth(50);
        lowStockTable.getColumnModel().getColumn(3).setMaxWidth(100);
        lowStockTable.getColumnModel().getColumn(4).setMaxWidth(80);
        lowStockTable.getColumnModel().getColumn(5).setMaxWidth(100);
        lowStockTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        
        JScrollPane scrollPane = new JScrollPane(lowStockTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton restockButton = new JButton("📦 Restock Selected");
        JButton closeButton = new JButton("❌ Close");
        
        refreshButton.addActionListener(e -> loadLowStockItems());
        restockButton.addActionListener(e -> restockSelected());
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(restockButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.NORTH);
        
        loadLowStockItems();
    }
    
    private void loadLowStockItems() {
        tableModel.setRowCount(0);
        
        // MODIFIED: Added WHERE p.user_id = ?
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                     "p.stock_quantity, p.low_stock_threshold, " +
                     "CASE " +
                     "WHEN p.stock_quantity <= 0 THEN 'Out of Stock' " +
                     "ELSE 'Low Stock' END as status " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.stock_quantity <= p.low_stock_threshold AND p.user_id = ? " +
                     "ORDER BY p.stock_quantity ASC";
        
        int lowStockCount = 0;
        int outOfStockCount = 0;
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, currentUser.getUserId());  // ADDED
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("product_id"));
                row.add(rs.getString("product_name"));
                row.add(rs.getString("category_name"));
                row.add(rs.getInt("stock_quantity"));
                row.add(rs.getInt("low_stock_threshold"));
                String status = rs.getString("status");
                row.add(status);
                
                if (status.equals("Out of Stock")) {
                    row.add("⚠ URGENT - Restock immediately!");
                    outOfStockCount++;
                } else {
                    row.add("⚠ Low on stock - Restock soon");
                    lowStockCount++;
                }
                
                tableModel.addRow(row);
            }
            
            summaryLabel.setText(String.format("Summary: %d Low Stock Items | %d Out of Stock Items | Total: %d items need attention",
                lowStockCount, outOfStockCount, lowStockCount + outOfStockCount));
                
            if (lowStockCount + outOfStockCount == 0) {
                summaryLabel.setForeground(new Color(76, 175, 80));
                summaryLabel.setText("✓ All products have sufficient stock!");
            } else {
                summaryLabel.setForeground(new Color(255, 87, 34));
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading low stock items: " + ex.getMessage());
        }
    }
    
    private void restockSelected() {
        int selectedRow = lowStockTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to restock!");
            return;
        }
        
        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        String productName = (String) tableModel.getValueAt(selectedRow, 1);
        int currentStock = (int) tableModel.getValueAt(selectedRow, 3);
        
        String quantityStr = JOptionPane.showInputDialog(this,
            "Product: " + productName + "\nCurrent Stock: " + currentStock + "\n\nEnter quantity to add:",
            "Restock Product", JOptionPane.QUESTION_MESSAGE);
        
        if (quantityStr != null && !quantityStr.trim().isEmpty()) {
            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be greater than zero!");
                    return;
                }
                
                // MODIFIED: Added AND user_id = ?
                String sql = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE product_id = ? AND user_id = ?";
                try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
                    pstmt.setInt(1, quantity);
                    pstmt.setInt(2, productId);
                    pstmt.setInt(3, currentUser.getUserId());  // ADDED
                    pstmt.executeUpdate();
                    
                    JOptionPane.showMessageDialog(this, 
                        "Successfully added " + quantity + " units to " + productName + "!");
                    loadLowStockItems();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}