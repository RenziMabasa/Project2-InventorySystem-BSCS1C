package inventorysystem;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import inventorysystem.models.User;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class ProductManager extends JFrame {

    // ── Colors (shared design system) ────────────────────────────────────────
    private static final Color BG_PRIMARY    = new Color(0xFFFFFF);
    private static final Color BG_lightcolor = new Color(0xF2E7E7);
    private static final Color BG_SECONDARY  = new Color(0xF7F6F3);
    
    private static final Color BG_HOVER      = new Color(0xF1EFE8);
    private static final Color BG_SELECTED   = new Color(0xE6F1FB);
    private static final Color BG_DANGER     = new Color(0xFCEBEB);

    private static final Color BORDER_LIGHT  = new Color(0xE0DFDA);

    private static final Color BTN_PRIMARY   = new Color(0x185FA5);
    private static final Color BTN_PRIMARY_H = new Color(0x0C447C);
    private static final Color BTN_PRIMARY_T = new Color(0xE6F1FB);
    private static final Color BTN_DANGER_BD = new Color(0xF09595);
    private static final Color BTN_DANGER_T  = new Color(0xA32D2D);
    private static final Color BTN_WARN_T    = new Color(0x854F0B);

    private static final Color TEXT_PRIMARY   = new Color(0x1A1A18);
    private static final Color TEXT_SECONDARY = new Color(0x5F5E5A);
    private static final Color TEXT_MUTED     = new Color(0x888780);

    // Status badge colors
    private static final Color STATUS_IN_BG   = new Color(0xEAF3DE);
    private static final Color STATUS_IN_FG   = new Color(0x3B6D11);
    private static final Color STATUS_LOW_BG  = new Color(0xffcc99);
    private static final Color STATUS_LOW_FG  = new Color(0x854F0B);
    private static final Color STATUS_OUT_BG  = new Color(0xE98F6E);
    private static final Color STATUS_OUT_FG  = new Color(0xA32D2D);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 12);

    // ── State ─────────────────────────────────────────────────────────────────
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> categoryCombo;
    private JTextField nameField, unitField, priceField, stockField, thresholdField, searchField;
    private JCheckBox updateStockCheckbox;
    private JLabel stockLabel, statusLabel, selectedLabel, countLabel;
    private Map<String, Integer> categoryMap;
    private int selectedProductId = -1;
    private final User currentUser;

    // ── Constructor ───────────────────────────────────────────────────────────
    public ProductManager(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Manage Products");
        setSize(1100, 620);
        setMinimumSize(new Dimension(860, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBackground(BG_PRIMARY);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_PRIMARY);
        root.add(buildTitleBar(),  BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            buildFormPanel(),
            buildTablePanel()
        );
        split.setDividerLocation(320);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(BORDER_LIGHT);

        root.add(split,            BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
        loadCategories();
        loadProducts();
    }

    // ── Title bar ─────────────────────────────────────────────────────────────
    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_SECONDARY);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        bar.setPreferredSize(new Dimension(0, 38));

        JPanel dots = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        dots.setOpaque(false);
        dots.setBorder(new EmptyBorder(0, 14, 0, 0));
        int[] dotColors = {0xE24B4A, 0xEF9F27, 0x639922};
        for (int c : dotColors) {
            final Color dc = new Color(c);
            dots.add(new JLabel() {
                { setPreferredSize(new Dimension(11, 11)); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(dc);
                    g2.fillOval(0, 0, 11, 11);
                }
            });
        }

        JLabel title = new JLabel("Manage products", SwingConstants.CENTER);
        title.setFont(FONT_BOLD);
        title.setForeground(TEXT_SECONDARY);

        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        userBadge.setOpaque(false);
        userBadge.setBorder(new EmptyBorder(0, 0, 0, 14));

        String raw = currentUser.getUsername();
        final String initials = (raw.length() >= 2 ? raw.substring(0, 2) : raw).toUpperCase();
        userBadge.add(new JLabel() {
            { setPreferredSize(new Dimension(22, 22)); setToolTipText(currentUser.getUsername()); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xE6F1FB));
                g2.fillOval(0, 0, 22, 22);
                g2.setColor(BTN_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (22 - fm.stringWidth(initials)) / 2,
                              (22 + fm.getAscent() - fm.getDescent()) / 2);
            }
        });
        JLabel uname = new JLabel(currentUser.getUsername());
        uname.setFont(FONT_SMALL);
        uname.setForeground(TEXT_MUTED);
        userBadge.add(uname);

        bar.add(dots,      BorderLayout.WEST);
        bar.add(title,     BorderLayout.CENTER);
        bar.add(userBadge, BorderLayout.EAST);
        return bar;
    }

    // ── Left form panel ───────────────────────────────────────────────────────
    private JScrollPane buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_lightcolor);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(sectionLabel("Product details"));
        panel.add(Box.createVerticalStrut(14));

        panel.add(fieldLabel("Product name"));
        panel.add(Box.createVerticalStrut(5));
        nameField = styledTextField();
        panel.add(nameField);
        panel.add(Box.createVerticalStrut(12));

        panel.add(fieldLabel("Category"));
        panel.add(Box.createVerticalStrut(5));
        categoryCombo = new JComboBox<>();
        categoryCombo.setFont(FONT_BODY);
        categoryCombo.setBackground(BG_PRIMARY);
        categoryCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        categoryCombo.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(categoryCombo);
        panel.add(Box.createVerticalStrut(12));

        panel.add(fieldLabel("Unit  (pcs / kg / bottle)"));
        panel.add(Box.createVerticalStrut(5));
        unitField = styledTextField();
        panel.add(unitField);
        panel.add(Box.createVerticalStrut(12));

        panel.add(fieldLabel("Unit price (₱)"));
        panel.add(Box.createVerticalStrut(5));
        priceField = styledTextField();
        panel.add(priceField);
        panel.add(Box.createVerticalStrut(12));

        JPanel stockRow = new JPanel(new BorderLayout(8, 0));
        stockRow.setOpaque(false);
        stockRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        stockRow.setAlignmentX(LEFT_ALIGNMENT);

        stockLabel = new JLabel("Initial stock");
        stockLabel.setFont(FONT_LABEL);
        stockLabel.setForeground(TEXT_SECONDARY);

        updateStockCheckbox = new JCheckBox("Edit");
        updateStockCheckbox.setFont(FONT_SMALL);
        updateStockCheckbox.setOpaque(false);
        updateStockCheckbox.setForeground(BTN_PRIMARY);
        updateStockCheckbox.setEnabled(false);
        updateStockCheckbox.addActionListener(e -> onStockCheckboxToggled());

        stockRow.add(stockLabel,          BorderLayout.WEST);
        stockRow.add(updateStockCheckbox, BorderLayout.EAST);
        panel.add(stockRow);
        panel.add(Box.createVerticalStrut(5));

        stockField = styledTextField();
        panel.add(stockField);
        panel.add(Box.createVerticalStrut(12));

        panel.add(fieldLabel("Low stock threshold"));
        panel.add(Box.createVerticalStrut(5));
        thresholdField = styledTextField();
        panel.add(thresholdField);
        panel.add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_LIGHT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(sep);
        panel.add(Box.createVerticalStrut(16));

        JPanel btnGrid = new JPanel(new GridLayout(2, 3, 7, 7));
        btnGrid.setOpaque(false);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        btnGrid.setAlignmentX(LEFT_ALIGNMENT);

        JButton addBtn     = buildButton("+ Add",   BTN_PRIMARY,  BTN_PRIMARY_H,      BTN_PRIMARY_T,  true);
        JButton updateBtn  = buildButton("Update",  BG_PRIMARY,   BG_HOVER,           BTN_PRIMARY,    false);
        JButton deleteBtn  = buildButton("Delete",  BG_DANGER,    new Color(0xF7C1C1), BTN_DANGER_T,  false);
        JButton clearBtn   = buildButton("Clear",   BG_PRIMARY,   BG_HOVER,           TEXT_SECONDARY, false);
        JButton refreshBtn = buildButton("Refresh", BG_PRIMARY,   BG_HOVER,           TEXT_SECONDARY, false);

        updateBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BTN_PRIMARY),
            new EmptyBorder(5, 10, 5, 10)));
        deleteBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BTN_DANGER_BD),
            new EmptyBorder(5, 10, 5, 10)));

        addBtn.addActionListener(e -> addProduct());
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearFormWithConfirm());
        refreshBtn.addActionListener(e -> refreshData());

        btnGrid.add(addBtn);
        btnGrid.add(updateBtn);
        btnGrid.add(deleteBtn);
        btnGrid.add(clearBtn);
        btnGrid.add(refreshBtn);
        btnGrid.add(new JLabel());

        panel.add(btnGrid);
        panel.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(BG_PRIMARY);
        scroll.setMinimumSize(new Dimension(320, 0));
        scroll.setPreferredSize(new Dimension(320, 0));
        return scroll;
    }

    // ── Right table panel ─────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_PRIMARY);

        // Search + count bar
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(BG_lightcolor);
        searchBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
            new EmptyBorder(10, 14, 10, 14)));
        searchField = styledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search products…");
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filterTable(); }
        });
        countLabel = new JLabel("0 products");
        countLabel.setFont(FONT_SMALL);
        countLabel.setForeground(TEXT_MUTED);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(countLabel,  BorderLayout.EAST);
        panel.add(searchBar, BorderLayout.NORTH);

        
        String[] cols = {"#", "ID", "Product name", "Category", "Unit", "Price", "Stock", "Threshold", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        productTable = new JTable(tableModel);
        productTable.setFont(FONT_BODY);
        productTable.setRowHeight(38);
        productTable.setShowGrid(false);
        productTable.setIntercellSpacing(new Dimension(0, 0));
        productTable.setSelectionBackground(BG_SELECTED);
        productTable.setSelectionForeground(TEXT_PRIMARY);
        productTable.setBackground(BG_PRIMARY);
        productTable.setFillsViewportHeight(true);
        productTable.setBorder(null);

        // Header
        JTableHeader header = productTable.getTableHeader();
        header.setFont(FONT_SMALL);
        header.setBackground(BG_SECONDARY);
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.CENTER);

        
        productTable.getColumnModel().removeColumn(
            productTable.getColumnModel().getColumn(1)
        );

        // Column widths (applied to the 8 VISIBLE columns)
        int[] viewWidths = {40, -1, 110, 70, 80, 60, 75, 95};
        for (int i = 0; i < viewWidths.length; i++) {
            if (viewWidths[i] > 0) {
                productTable.getColumnModel().getColumn(i).setMaxWidth(viewWidths[i]);
                productTable.getColumnModel().getColumn(i).setPreferredWidth(viewWidths[i]);
            }
        }

        // Renderers — all indices are now VIEW indices (ID col already removed)
        productTable.getColumnModel().getColumn(0).setCellRenderer(new MutedRenderer(SwingConstants.CENTER)); // #
        productTable.getColumnModel().getColumn(1).setCellRenderer(new PrimaryRenderer());    // Product name
        productTable.getColumnModel().getColumn(2).setCellRenderer(new SecondaryRenderer());  // Category
        productTable.getColumnModel().getColumn(3).setCellRenderer(new SecondaryRenderer());  // Unit
        productTable.getColumnModel().getColumn(4).setCellRenderer(new PrimaryRenderer());    // Price
        productTable.getColumnModel().getColumn(5).setCellRenderer(new CenteredRenderer());   // Stock
        productTable.getColumnModel().getColumn(6).setCellRenderer(new CenteredRenderer());   // Threshold
        productTable.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());     // Status

        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedProduct();
        });

        JScrollPane scroll = new JScrollPane(productTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PRIMARY);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Status bar ────────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_SECONDARY);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
            new EmptyBorder(6, 16, 6, 16)));

        statusLabel = new JLabel("Select a row to edit");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_MUTED);

        selectedLabel = new JLabel();
        selectedLabel.setFont(FONT_SMALL);
        selectedLabel.setForeground(BTN_PRIMARY);

        bar.add(statusLabel,   BorderLayout.WEST);
        bar.add(selectedLabel, BorderLayout.EAST);
        return bar;
    }

    // ── Stock checkbox logic ──────────────────────────────────────────────────
    private void onStockCheckboxToggled() {
        if (updateStockCheckbox.isSelected()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Updating stock will change the current inventory count.\n" +
                "Only do this for adjustments or corrections.\n\nContinue?",
                "Confirm stock edit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                stockField.setEnabled(true);
                stockField.setBackground(BG_PRIMARY);
                stockLabel.setText("New stock quantity");
                setStatus("Stock editing enabled", false, BTN_WARN_T);
            } else {
                updateStockCheckbox.setSelected(false);
            }
        } else {
            stockField.setEnabled(false);
            stockField.setBackground(BG_SECONDARY);
            stockLabel.setText("Initial stock");
        }
    }

    // ── Data operations ───────────────────────────────────────────────────────
    private void refreshData() {
        loadCategories();
        loadProducts();
        clearFormSilent();
        setStatus("Data refreshed", false, new Color(0x3B6D11));
    }

    private void loadCategories() {
        categoryCombo.removeAllItems();
        categoryMap = new HashMap<>();
        String sql = "SELECT category_id, category_name FROM categories WHERE user_id = ? ORDER BY category_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String name = rs.getString("category_name");
                categoryCombo.addItem(name);
                categoryMap.put(name, rs.getInt("category_id"));
            }
        } catch (SQLException ex) {
            setStatus("Error loading categories: " + ex.getMessage(), true, BTN_DANGER_T);
        }
    }

    private void loadProducts() {
        tableModel.setRowCount(0);
        String sql = "SELECT p.product_id, p.product_name, c.category_name, p.unit, " +
                     "p.unit_price, p.stock_quantity, p.low_stock_threshold, " +
                     "CASE WHEN p.stock_quantity <= 0 THEN 'Out of Stock' " +
                     "WHEN p.stock_quantity <= p.low_stock_threshold THEN 'Low Stock' " +
                     "ELSE 'In Stock' END as status " +
                     "FROM products p JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.user_id = ? ORDER BY p.product_id ASC";
        int rowNum = 1;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rowNum++);                                          // model col 0: #
                row.add(rs.getInt("product_id"));                          // model col 1: ID (hidden)
                row.add(rs.getString("product_name"));                     // model col 2
                row.add(rs.getString("category_name"));                    // model col 3
                row.add(rs.getString("unit"));                             // model col 4
                row.add(String.format("₱%.2f", rs.getDouble("unit_price"))); // model col 5
                row.add(rs.getInt("stock_quantity"));                      // model col 6
                row.add(rs.getInt("low_stock_threshold"));                 // model col 7
                row.add(rs.getString("status"));                           // model col 8
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            setStatus("Error loading products: " + ex.getMessage(), true, BTN_DANGER_T);
        }
        updateCount();
    }

    private void loadSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) return;

        // Convert view row to model row if a sorter is active
        int modelRow = productTable.getRowSorter() != null
            ? productTable.convertRowIndexToModel(row) : row;

        // Read product_id from model col 1 (hidden from view but still in model)
        selectedProductId = (int) tableModel.getValueAt(modelRow, 1);

        nameField.setText((String) tableModel.getValueAt(modelRow, 2));
        categoryCombo.setSelectedItem(tableModel.getValueAt(modelRow, 3));
        unitField.setText((String) tableModel.getValueAt(modelRow, 4));
        priceField.setText(tableModel.getValueAt(modelRow, 5).toString().replace("₱", ""));
        stockField.setText(tableModel.getValueAt(modelRow, 6).toString());
        thresholdField.setText(tableModel.getValueAt(modelRow, 7).toString());

        updateStockCheckbox.setSelected(false);
        updateStockCheckbox.setEnabled(true);
        stockField.setEnabled(false);
        stockField.setBackground(BG_SECONDARY);
        stockLabel.setText("Initial stock");

        String name = (String) tableModel.getValueAt(modelRow, 2);
        selectedLabel.setText("Selected: " + name);
        setStatus("Editing \"" + name + "\"", false, BTN_PRIMARY);
    }

    private void addProduct() {
        String name  = nameField.getText().trim();
        String cat   = (String) categoryCombo.getSelectedItem();
        String unit  = unitField.getText().trim();
        String prStr = priceField.getText().trim();
        String stStr = stockField.getText().trim();
        String thStr = thresholdField.getText().trim();

        if (name.isEmpty() || cat == null || unit.isEmpty() || prStr.isEmpty() || stStr.isEmpty()) {
            setStatus("All fields are required!", true, BTN_DANGER_T); return;
        }

        double price; int stock, threshold;
        try { price = Double.parseDouble(prStr); if (price <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { setStatus("Invalid unit price!", true, BTN_DANGER_T); return; }
        try { stock = Integer.parseInt(stStr); if (stock < 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { setStatus("Invalid stock quantity!", true, BTN_DANGER_T); return; }
        try { threshold = Integer.parseInt(thStr); if (threshold <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { setStatus("Invalid threshold value!", true, BTN_DANGER_T); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Add product \"" + name + "\"?\n\nCategory: " + cat +
            "\nPrice: ₱" + String.format("%.2f", price) + "   Stock: " + stock,
            "Confirm add", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "INSERT INTO products (product_name, category_id, unit, unit_price, " +
                     "stock_quantity, low_stock_threshold, user_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, categoryMap.get(cat));
            ps.setString(3, unit);
            ps.setDouble(4, price);
            ps.setInt(5, stock);
            ps.setInt(6, threshold);
            ps.setInt(7, currentUser.getUserId());
            ps.executeUpdate();
            setStatus("Product \"" + name + "\" added successfully", false, new Color(0x3B6D11));
            clearFormSilent();
            loadProducts();
        } catch (SQLException ex) {
            setStatus(ex.getMessage().contains("Duplicate")
                ? "Product name already exists in this category!"
                : "Error adding product: " + ex.getMessage(), true, BTN_DANGER_T);
        }
    }

    private void updateProduct() {
        if (selectedProductId == -1) { setStatus("Please select a product to update!", true, BTN_DANGER_T); return; }

        String name  = nameField.getText().trim();
        String cat   = (String) categoryCombo.getSelectedItem();
        String unit  = unitField.getText().trim();
        String prStr = priceField.getText().trim();
        String thStr = thresholdField.getText().trim();

        if (name.isEmpty() || cat == null || unit.isEmpty() || prStr.isEmpty()) {
            setStatus("Name, category, unit, and price are required!", true, BTN_DANGER_T); return;
        }

        double price; int threshold; Integer newStock = null;
        try { price = Double.parseDouble(prStr); if (price <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { setStatus("Invalid unit price!", true, BTN_DANGER_T); return; }
        try { threshold = Integer.parseInt(thStr); if (threshold <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { setStatus("Invalid threshold!", true, BTN_DANGER_T); return; }

        if (updateStockCheckbox.isSelected()) {
            String stStr = stockField.getText().trim();
            if (stStr.isEmpty()) { setStatus("Stock quantity is required when updating stock!", true, BTN_WARN_T); return; }
            try { newStock = Integer.parseInt(stStr); if (newStock < 0) throw new NumberFormatException(); }
            catch (NumberFormatException e) { setStatus("Invalid stock quantity!", true, BTN_DANGER_T); return; }
        }

        String confirmMsg = "Update product \"" + name + "\"?\n\nCategory: " + cat +
            "\nPrice: ₱" + String.format("%.2f", price) +
            (newStock != null ? "\nNew stock: " + newStock : "");
        if (JOptionPane.showConfirmDialog(this, confirmMsg, "Confirm update",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) return;

        String sql = newStock != null
            ? "UPDATE products SET product_name=?, category_id=?, unit=?, unit_price=?, " +
              "stock_quantity=?, low_stock_threshold=? WHERE product_id=? AND user_id=?"
            : "UPDATE products SET product_name=?, category_id=?, unit=?, unit_price=?, " +
              "low_stock_threshold=? WHERE product_id=? AND user_id=?";

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, name);
            ps.setInt(i++, categoryMap.get(cat));
            ps.setString(i++, unit);
            ps.setDouble(i++, price);
            if (newStock != null) ps.setInt(i++, newStock);
            ps.setInt(i++, threshold);
            ps.setInt(i++, selectedProductId);
            ps.setInt(i,   currentUser.getUserId());
            ps.executeUpdate();
            setStatus(newStock != null ? "Product and stock updated" : "Product updated successfully",
                      false, new Color(0x3B6D11));
            clearFormSilent();
            loadProducts();
        } catch (SQLException ex) {
            setStatus("Error updating product: " + ex.getMessage(), true, BTN_DANGER_T);
        }
    }

    private void deleteProduct() {
        if (selectedProductId == -1) { setStatus("Please select a product to delete!", true, BTN_DANGER_T); return; }
        if (JOptionPane.showConfirmDialog(this,
                "Delete this product? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM products WHERE product_id=? AND user_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, selectedProductId);
            ps.setInt(2, currentUser.getUserId());
            ps.executeUpdate();
            setStatus("Product deleted", false, TEXT_MUTED);
            clearFormSilent();
            loadProducts();
        } catch (SQLException ex) {
            setStatus("Error deleting product: " + ex.getMessage(), true, BTN_DANGER_T);
        }
    }

    private void clearFormWithConfirm() {
        if (JOptionPane.showConfirmDialog(this, "Clear the form?", "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) return;
        clearFormSilent();
        setStatus("Form cleared", false, TEXT_MUTED);
    }

    private void clearFormSilent() {
        selectedProductId = -1;
        nameField.setText("");
        if (categoryCombo.getItemCount() > 0) categoryCombo.setSelectedIndex(0);
        unitField.setText("");
        priceField.setText("");
        stockField.setText("");
        stockField.setEnabled(true);
        stockField.setBackground(BG_PRIMARY);
        updateStockCheckbox.setSelected(false);
        updateStockCheckbox.setEnabled(false);
        stockLabel.setText("Initial stock");
        thresholdField.setText("");
        productTable.clearSelection();
        selectedLabel.setText("");
        setStatus("Select a row to edit", false, TEXT_MUTED);
    }

    private void filterTable() {
        String q = searchField.getText().trim();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            // Search model cols 2 (name), 3 (category), 4 (unit), 8 (status)
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + q, 2, 3, 4, 8));
        }
        updateCount();
    }

    private void updateCount() {
        int n = productTable.getRowCount();
        countLabel.setText(n + " product" + (n == 1 ? "" : "s"));
    }

    private void setStatus(String msg, boolean isError, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(isError ? BTN_DANGER_T : color);
    }

    // ── Helper builders ───────────────────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_SECONDARY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setForeground(TEXT_PRIMARY);
        f.setBackground(BG_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(6, 8, 6, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JButton buildButton(String text, Color bg, Color hoverBg, Color fg, boolean bold) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                    @Override public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
            }
        };
        btn.setFont(bold ? FONT_BOLD : FONT_BODY);
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(5, 10, 5, 10)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Cell renderers ────────────────────────────────────────────────────────

    private class MutedRenderer extends DefaultTableCellRenderer {
        MutedRenderer(int alignment) { setHorizontalAlignment(alignment); }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_SMALL);
            setForeground(TEXT_MUTED);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private class PrimaryRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_BODY);
            setForeground(TEXT_PRIMARY);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private class SecondaryRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_BODY);
            setForeground(TEXT_SECONDARY);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private class CenteredRenderer extends DefaultTableCellRenderer {
        CenteredRenderer() { setHorizontalAlignment(SwingConstants.CENTER); }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_BODY);
            setForeground(v instanceof Integer && (int) v == 0 ? TEXT_MUTED : TEXT_PRIMARY);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private class StatusRenderer extends JPanel implements TableCellRenderer {
        private final JLabel pill = new JLabel();
        StatusRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
            setOpaque(true);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setOpaque(false);
            pill.setBorder(new EmptyBorder(3, 9, 3, 9));
            add(pill);
        }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            String status = v == null ? "" : v.toString();
            Color bg, fg;
            if ("Low Stock".equals(status))        { bg = STATUS_LOW_BG; fg = STATUS_LOW_FG; }
            else if ("Out of Stock".equals(status)) { bg = STATUS_OUT_BG; fg = STATUS_OUT_FG; }
            else                                    { bg = STATUS_IN_BG;  fg = STATUS_IN_FG;  }
            pill.setText(status);
            pill.setForeground(fg);
            pill.putClientProperty("pillBg", bg);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Component child = getComponent(0);
            if (child instanceof JLabel) {
                JLabel lbl = (JLabel) child;
                Object bgProp = lbl.getClientProperty("pillBg");
                Color pillBg = bgProp instanceof Color ? (Color) bgProp : STATUS_IN_BG;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Rectangle b = lbl.getBounds();
                g2.setColor(pillBg);
                g2.fillRoundRect(b.x, b.y, b.width, b.height, 12, 12);
                g2.dispose();
            }
        }
    }
}