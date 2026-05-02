package inventorysystem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import inventorysystem.models.User;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.text.SimpleDateFormat;


public class RecordSale extends JFrame {

    // ── Design tokens ────────────────────────────────────────────────────────
    private static final Color PRIMARY       = new Color(21,  101, 192);  // blue
    private static final Color SUCCESS       = new Color(46,  125,  50);  // green
    private static final Color DANGER        = new Color(198,  40,  40);  // red
    private static final Color WARN_FG       = new Color(230, 100,   0);  // orange stock
    private static final Color SURFACE       = new Color(245, 247, 250);  // page bg
    private static final Color CARD_BG       = Color.WHITE;
    private static final Color BORDER_COLOR  = new Color(210, 218, 228);
    private static final Color TEXT_PRIMARY  = new Color( 30,  40,  55);
    private static final Color TEXT_MUTED    = new Color(100, 112, 128); // secondary text
    private static final Color ROW_ALT       = new Color(248, 250, 252);
    private static final Color HEADER_BG     = new Color(236, 242, 250);

    private static final Font FONT_TITLE  = new Font("Arial", Font.BOLD,   18);
    private static final Font FONT_LABEL  = new Font("Arial", Font.BOLD,   13);
    private static final Font FONT_BODY   = new Font("Arial", Font.PLAIN,  13);
    private static final Font FONT_VALUE  = new Font("Arial", Font.BOLD,   15);
    private static final Font FONT_TOTAL  = new Font("Arial", Font.BOLD,   20);
    private static final Font FONT_MONO   = new Font("Monospaced", Font.PLAIN, 11);

    // ── Widgets ───────────────────────────────────────────────────────────────
    private JComboBox<String>  productCombo;
    private JTextField         quantityField;
    private JLabel             productPriceLabel;
    private JLabel             subtotalLabel;
    private JLabel             currentStockLabel;
    private JLabel             productUnitLabel;
    private JTextField         customerNameField;
    private JTextArea          receiptArea;
    private JTable             cartTable;
    private DefaultTableModel  cartTableModel;
    private JLabel             totalAmountLabel;
    private JLabel             itemCountLabel;

    // ── Data ──────────────────────────────────────────────────────────────────
    private Map<String, Integer> productIdMap    = new HashMap<>();
    private Map<String, Double>  productPriceMap = new HashMap<>();
    private Map<String, Integer> productStockMap = new HashMap<>();
    private Map<String, String>  productUnitMap  = new HashMap<>();

    private java.util.List<CartItem> cartItems = new ArrayList<>();
    private double totalAmount = 0;
    private User   currentUser;

    // ── Inner class ───────────────────────────────────────────────────────────
    private class CartItem {
        int    productId;
        String productName;
        String unit;
        double price;
        int    quantity;
        double subtotal;

        CartItem(int productId, String productName, String unit, double price, int quantity) {
            this.productId   = productId;
            this.productName = productName;
            this.unit        = unit;
            this.price       = price;
            this.quantity    = quantity;
            this.subtotal    = price * quantity;
        }
    }

    // ── Constructor ───────────────────────────────────────────────────────────
    public RecordSale(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Record Sale — Point of Sale");
        setSize(1250, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(SURFACE);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildBottom(),  BorderLayout.SOUTH);

        loadProducts();
    }

    // =========================================================================
    // HEADER
    // =========================================================================
    private JPanel buildHeader() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 13));
        panel.setBackground(PRIMARY);

        // icon circle
        JLabel icon = new JLabel("₱");
        icon.setFont(new Font("Arial", Font.BOLD, 16));
        icon.setForeground(PRIMARY);
        icon.setOpaque(true);
        icon.setBackground(Color.WHITE);
        icon.setPreferredSize(new Dimension(30, 30));
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        // make it circular via a round-cornered panel wrapper
        JPanel iconWrap = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(30, 30));
        iconWrap.add(icon, BorderLayout.CENTER);

        JLabel title = new JLabel("RECORD SALE  —  POINT OF SALE");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel badge = new JLabel("Active Session");
        badge.setFont(new Font("Arial", Font.PLAIN, 11));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(new Color(255, 255, 255, 50));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        panel.add(iconWrap);
        panel.add(title);
        panel.add(badge);
        return panel;
    }

    // =========================================================================
    // CENTER (left product panel + right cart panel)
    // =========================================================================
    private JPanel buildCenter() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        panel.add(buildProductPanel());
        panel.add(buildCartPanel());
        return panel;
    }

    // ── Product selection ─────────────────────────────────────────────────────
    private JPanel buildProductPanel() {
        JPanel outer = card("Select Product", PRIMARY);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // Product combo
        addFormRow(form, g, 0, "Product", productCombo = styledCombo());
        productCombo.addActionListener(e -> {
            if (productPriceMap != null && !productPriceMap.isEmpty()) updateProductDetails();
        });

        // Info box (price / unit / stock)
        JPanel infoBox = new JPanel(new GridLayout(3, 2, 6, 4));
        infoBox.setBackground(SURFACE);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        infoBox.add(muted("Unit price"));
        productPriceLabel = bold("₱0.00", PRIMARY);
        infoBox.add(productPriceLabel);

        infoBox.add(muted("Unit"));
        productUnitLabel = bold("—", TEXT_PRIMARY);
        infoBox.add(productUnitLabel);

        infoBox.add(muted("Current stock"));
        currentStockLabel = bold("0", SUCCESS);
        infoBox.add(currentStockLabel);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
        form.add(infoBox, g);
        g.gridwidth = 1;

        // Quick qty buttons
        JPanel quick = new JPanel(new GridLayout(1, 5, 6, 0));
        quick.setBackground(CARD_BG);
        quick.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1), "Quick quantity",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.PLAIN, 11), TEXT_MUTED));
        for (int i = 1; i <= 5; i++) {
            final int qty = i;
            JButton b = quickBtn(String.valueOf(qty));
            b.addActionListener(e -> { quantityField.setText(String.valueOf(qty)); calculateSubtotal(); });
            quick.add(b);
        }
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        form.add(quick, g);
        g.gridwidth = 1;

        // Quantity field
        quantityField = styledField();
        quantityField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) { calculateSubtotal(); }
        });
        addFormRow(form, g, 3, "Quantity", quantityField);

        // Subtotal row
        JPanel subRow = new JPanel(new BorderLayout());
        subRow.setBackground(SURFACE);
        subRow.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        JLabel subTitle = new JLabel("Subtotal");
        subTitle.setFont(FONT_LABEL);
        subTitle.setForeground(TEXT_MUTED);
        subtotalLabel = new JLabel("₱0.00");
        subtotalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        subtotalLabel.setForeground(PRIMARY);
        subtotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        subRow.add(subTitle,    BorderLayout.WEST);
        subRow.add(subtotalLabel, BorderLayout.EAST);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2;
        form.add(subRow, g);
        g.gridwidth = 1;

        // Add to cart button
        JButton addBtn = actionBtn("Add to Cart", PRIMARY);
        addBtn.setForeground(PRIMARY);
        addBtn.addActionListener(e -> addToCart());
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        form.add(addBtn, g);

        outer.add(form, BorderLayout.CENTER);
        return outer;
    }
    
    // ── Cart panel ────────────────────────────────────────────────────────────
    private JPanel buildCartPanel() {
        JPanel outer = card("Shopping Cart", DANGER);

        String[] cols = {"Product", "Unit", "Unit Price", "Qty", "Subtotal"};
        cartTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        cartTable = new JTable(cartTableModel);
        cartTable.setFont(FONT_BODY);
        cartTable.setRowHeight(32);
        cartTable.setShowGrid(false);
        cartTable.setIntercellSpacing(new Dimension(0, 0));
        cartTable.setSelectionBackground(new Color(213, 229, 250));
        cartTable.setSelectionForeground(TEXT_PRIMARY);

        // Striped renderer
        cartTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) {
                    setBackground(new Color(213, 229, 250));
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? CARD_BG : ROW_ALT);
                    setForeground(col == 4 ? SUCCESS : TEXT_PRIMARY);
                    if (col == 4) setFont(new Font("Arial", Font.BOLD, 13));
                }
                return this;
            }
        });

        JTableHeader header = cartTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setBackground(HEADER_BG);
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setPreferredSize(new Dimension(0, 34));

        // Column widths
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(55);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        scroll.getViewport().setBackground(CARD_BG);
        outer.add(scroll, BorderLayout.CENTER);

        // Summary bar
        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(SURFACE);
        summary.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftSide.setBackground(SURFACE);
        JLabel itemsLbl = new JLabel("Items in cart:");
        itemsLbl.setFont(FONT_BODY);
        itemsLbl.setForeground(TEXT_MUTED);
        itemCountLabel = new JLabel("0");
        itemCountLabel.setFont(FONT_LABEL);
        itemCountLabel.setForeground(TEXT_PRIMARY);
        leftSide.add(itemsLbl);
        leftSide.add(itemCountLabel);

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightSide.setBackground(SURFACE);
        JLabel totalLbl = new JLabel("Total:");
        totalLbl.setFont(FONT_LABEL);
        totalLbl.setForeground(TEXT_MUTED);
        totalAmountLabel = new JLabel("₱0.00");
        totalAmountLabel.setFont(FONT_TOTAL);
        totalAmountLabel.setForeground(SUCCESS);
        rightSide.add(totalLbl);
        rightSide.add(totalAmountLabel);

        summary.add(leftSide,  BorderLayout.WEST);
        summary.add(rightSide, BorderLayout.EAST);
        outer.add(summary, BorderLayout.SOUTH);

        return outer;
    }


    private JPanel buildBottom() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 0));
        wrapper.setBackground(SURFACE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        // Two-column row: customer | receipt
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setBackground(SURFACE);

        // Customer panel
        JPanel custPanel = card("Customer Information", new Color(100, 50, 160));
        JPanel custForm  = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        custForm.setBackground(CARD_BG);
        JLabel custLbl = new JLabel("Customer name:");
        custLbl.setFont(FONT_LABEL);
        custLbl.setForeground(TEXT_MUTED);
        customerNameField = styledField();
        customerNameField.setPreferredSize(new Dimension(280, 32));
        customerNameField.setForeground(TEXT_PRIMARY);
        customerNameField.putClientProperty("JTextField.placeholderText", "Walk-in customer");
        custForm.add(custLbl);
        custForm.add(customerNameField);
        custPanel.add(custForm, BorderLayout.CENTER);
        row.add(custPanel);

        // Receipt preview panel
        JPanel receiptPanel = card("Receipt Preview", new Color(180, 80, 0));
        receiptArea = new JTextArea(6, 40);
        receiptArea.setEditable(false);
        receiptArea.setFont(FONT_MONO);
        receiptArea.setBackground(new Color(252, 252, 248));
        receiptArea.setForeground(TEXT_PRIMARY);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JScrollPane rScroll = new JScrollPane(receiptArea);
        rScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        receiptPanel.add(rScroll, BorderLayout.CENTER);
        row.add(receiptPanel);

        wrapper.add(row, BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setBackground(SURFACE);



        JButton clearBtn    = outlineBtn("Clear Cart",      TEXT_MUTED);
        JButton cancelBtn   = outlineBtn("Cancel",          DANGER);
        JButton completeBtn = outlineBtn("Complete Sale", SUCCESS);

        clearBtn.addActionListener(e -> clearCart());
        cancelBtn.addActionListener(e -> dispose());
        completeBtn.addActionListener(e -> completeSale());

        actions.add(clearBtn);
        actions.add(cancelBtn);
        actions.add(completeBtn);

        wrapper.add(actions, BorderLayout.SOUTH);
        return wrapper;
    }

    
    private void loadProducts() {
        productCombo.removeAllItems();
        productIdMap.clear(); productPriceMap.clear();
        productStockMap.clear(); productUnitMap.clear();

        String sql = "SELECT p.product_id, p.product_name, c.category_name, p.unit, p.unit_price, p.stock_quantity " +
                     "FROM products p JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.user_id = ? ORDER BY p.product_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String display = rs.getString("product_name") + " (" + rs.getString("category_name") + ")";
                productCombo.addItem(display);
                productIdMap   .put(display, rs.getInt("product_id"));
                productPriceMap.put(display, rs.getDouble("unit_price"));
                productStockMap.put(display, rs.getInt("stock_quantity"));
                productUnitMap .put(display, rs.getString("unit"));
            }
            if (productCombo.getItemCount() > 0) updateProductDetails();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }

    private void updateProductDetails() {
        if (productCombo == null || productCombo.getItemCount() == 0) return;
        String sel = (String) productCombo.getSelectedItem();
        if (sel == null || !productPriceMap.containsKey(sel)) return;

        double  price = productPriceMap.get(sel);
        int     stock = productStockMap.get(sel);
        String  unit  = productUnitMap .get(sel);

        productPriceLabel.setText(String.format("₱%.2f", price));
        productUnitLabel .setText(unit != null ? unit : "—");
        currentStockLabel.setText(String.valueOf(stock));
        currentStockLabel.setForeground(stock <= 0 ? DANGER : stock <= 10 ? WARN_FG : SUCCESS);
        calculateSubtotal();
    }

    private void calculateSubtotal() {
        String sel = (String) productCombo.getSelectedItem();
        if (sel == null || !productPriceMap.containsKey(sel)) { subtotalLabel.setText("₱0.00"); return; }
        try {
            String t = quantityField.getText().trim();
            if (!t.isEmpty()) {
                int qty = Integer.parseInt(t);
                subtotalLabel.setText(qty > 0
                    ? String.format("₱%.2f", productPriceMap.get(sel) * qty) : "₱0.00");
            } else { subtotalLabel.setText("₱0.00"); }
        } catch (NumberFormatException e) { subtotalLabel.setText("₱0.00"); }
    }

    private void addToCart() {
        String sel = (String) productCombo.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Please select a product."); return; }

        int quantity;
        try {
            String t = quantityField.getText().trim();
            if (t.isEmpty()) { JOptionPane.showMessageDialog(this, "Please enter a quantity."); return; }
            quantity = Integer.parseInt(t);
            if (quantity <= 0) { JOptionPane.showMessageDialog(this, "Quantity must be greater than 0."); return; }
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Please enter a valid quantity."); return; }

        int    productId   = productIdMap   .get(sel);
        String productName = sel.split(" \\(")[0];
        String unit        = productUnitMap .get(sel);
        double price       = productPriceMap.get(sel);
        int    stock       = productStockMap.get(sel);

        if (quantity > stock) {
            JOptionPane.showMessageDialog(this,
                "Insufficient stock!\nAvailable: " + stock + " " + unit, "Stock Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (CartItem item : cartItems) {
            if (item.productId == productId) {
                int newQty = item.quantity + quantity;
                if (newQty > stock) {
                    JOptionPane.showMessageDialog(this,
                        "Total quantity would exceed stock.\nAvailable: " + stock, "Stock Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                item.quantity = newQty;
                item.subtotal = item.price * item.quantity;
                refreshCart();
                quantityField.setText("");
                JOptionPane.showMessageDialog(this, "Cart updated.");
                return;
            }
        }

        cartItems.add(new CartItem(productId, productName, unit, price, quantity));
        refreshCart();
        quantityField.setText("");
        JOptionPane.showMessageDialog(this, "Item added to cart.");
    }

    private void refreshCart() {
        cartTableModel.setRowCount(0);
        for (CartItem item : cartItems) {
            cartTableModel.addRow(new Object[]{
                item.productName,
                item.unit,
                String.format("₱%.2f", item.price),
                item.quantity,
                String.format("₱%.2f", item.subtotal)
            });
        }
        int total = cartItems.stream().mapToInt(i -> i.quantity).sum();
        itemCountLabel.setText(String.valueOf(total));
        totalAmount = cartItems.stream().mapToDouble(i -> i.subtotal).sum();
        totalAmountLabel.setText(String.format("₱%.2f", totalAmount));
    }

    private void clearCart() {
        if (cartItems.isEmpty()) return;
        if (JOptionPane.showConfirmDialog(this, "Clear the entire cart?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            cartItems.clear();
            refreshCart();
            receiptArea.setText("");
        }
    }

    private void completeSale() {
        if (cartItems.isEmpty()) { JOptionPane.showMessageDialog(this, "Cart is empty."); return; }

        String customer = customerNameField.getText().trim();
        if (customer.isEmpty()) customer = "Walk-in Customer";

        if (JOptionPane.showConfirmDialog(this,
                "Complete sale for " + customer + "?\nTotal: " + String.format("₱%.2f", totalAmount),
                "Confirm Sale", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                for (CartItem item : cartItems) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND user_id = ?")) {
                        ps.setInt(1, item.quantity);
                        ps.setInt(2, item.productId);
                        ps.setInt(3, currentUser.getUserId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                generateReceipt(customer);
                JOptionPane.showMessageDialog(this, "Sale completed successfully!");
                cartItems.clear();
                refreshCart();
                loadProducts();
                customerNameField.setText("");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error completing sale: " + ex.getMessage());
            }
        }
    }

    private void generateReceipt(String customer) {
        String dt           = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String businessName = (currentUser.getBusinessName() == null || currentUser.getBusinessName().isEmpty())
                              ? "Small Business" : currentUser.getBusinessName();

        StringBuilder r = new StringBuilder();
        r.append(rep("=", 50)).append("\n");
        r.append(center(businessName.toUpperCase(), 50)).append("\n");
        r.append(center("OFFICIAL RECEIPT", 50)).append("\n");
        r.append(rep("=", 50)).append("\n");
        r.append("Date: ").append(dt).append("\n");
        r.append("Customer: ").append(customer).append("\n");
        r.append(rep("-", 50)).append("\n");
        r.append(String.format("%-25s %5s %8s %10s\n", "Item", "Qty", "Price", "Subtotal"));
        r.append(rep("-", 50)).append("\n");
        for (CartItem item : cartItems) {
            String nm = item.productName.length() > 25 ? item.productName.substring(0, 22) + "..." : item.productName;
            r.append(String.format("%-25s %5d %8.2f %10.2f\n", nm, item.quantity, item.price, item.subtotal));
        }
        r.append(rep("-", 50)).append("\n");
        r.append(String.format("%-38s %10.2f\n", "TOTAL AMOUNT:", totalAmount));
        r.append(rep("=", 50)).append("\n");
        r.append(center("Thank you for your purchase!", 50)).append("\n");
        r.append(center("Please come again!", 50)).append("\n");
        r.append(rep("=", 50));
        receiptArea.setText(r.toString());
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    /** Titled card panel with left-accent border. */
    private JPanel card(String title, Color accent) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(accent);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    private void addFormRow(JPanel panel, GridBagConstraints g, int row, String labelText, JComponent field) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        panel.add(lbl, g);
        g.gridx = 1; g.weightx = 1;
        panel.add(field, g);
    }

    private JComboBox<String> styledCombo() {
        JComboBox<String> c = new JComboBox<>();
        c.setFont(FONT_BODY);
        c.setBackground(CARD_BG);
        c.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        return c;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        f.setBackground(CARD_BG);
        f.setForeground(TEXT_PRIMARY);
        return f;
    }

    private JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JLabel bold(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_VALUE);
        l.setForeground(color);
        return l;
    }

    private JButton quickBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(SURFACE);
        b.setForeground(PRIMARY);
        b.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Filled action button (primary/success/danger). */
    private JButton actionBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(FONT_LABEL);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(170, 40));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Outline button. */
    private JButton outlineBtn(String text, Color accent) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(CARD_BG);
        b.setForeground(accent);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(accent, 1));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(130, 38));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String rep(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    private String center(String s, int width) {
        if (s.length() >= width) return s;
        int pad = (width - s.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) sb.append(' ');
        sb.append(s);
        return sb.toString();
    }
}