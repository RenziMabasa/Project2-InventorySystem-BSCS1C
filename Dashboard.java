package inventorysystem;

import inventorysystem.models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Dashboard extends JFrame {

    private static final Color BG_PRIMARY    = new Color(0xFFFFFF);
    private static final Color BG_SECONDARY  = new Color(0xF7F6F3);
    private static final Color BG_HOVER      = new Color(0xF1EFE8);
    private static final Color BORDER_LIGHT  = new Color(0xE0DFDA);

    private static final Color BTN_PRIMARY   = new Color(0x185FA5);
    private static final Color BTN_PRIMARY_D = new Color(0x660066);
    private static final Color BTN_PRIMARY_H = new Color(0x0C447C);
    private static final Color BTN_PRIMARY_T = new Color(0xE6F1FB);

    private static final Color TEXT_PRIMARY   = new Color(0x1A1A18);
    private static final Color TEXT_SECONDARY = new Color(0x5F5E5A);
    private static final Color TEXT_MUTED     = new Color(0x888780);

    private static final Color CARD_BLUE_BG  = new Color(0xE6F1FB);
    private static final Color CARD_BLUE_FG  = new Color(0x185FA5);
    private static final Color CARD_GREEN_BG = new Color(0xEAF3DE);
    private static final Color CARD_GREEN_FG = new Color(0x3B6D11);
    private static final Color CARD_AMBER_BG = new Color(0xFAEEDA);
    private static final Color CARD_AMBER_FG = new Color(0x854F0B);
    private static final Color CARD_RED_BG   = new Color(0xFCEBEB);
    private static final Color CARD_RED_FG   = new Color(0xA32D2D);

    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 12);

    private final User currentUser;
    private JLabel totalProductsLabel;
    private JLabel totalStockLabel;
    private JLabel totalValueLabel;
    private JLabel lowStockLabel;

    public Dashboard(User loggedInUser) {
        this.currentUser = loggedInUser;
        setTitle("Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setBackground(BG_PRIMARY);

        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_SECONDARY);
        root.add(buildTitleBar(),   BorderLayout.NORTH);
        root.add(buildMainContent(), BorderLayout.CENTER);

        setContentPane(root);
        loadStatistics();

        Timer timer = new Timer(30000, e -> loadStatistics());
        timer.start();
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(38, 230, 243));
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));
        bar.setPreferredSize(new Dimension(0, 60));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        String biz = currentUser.getBusinessName();
        if (biz == null || biz.isEmpty()) biz = "My Business";
        JLabel bizLabel = new JLabel(biz);
        bizLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bizLabel.setForeground(Color.BLACK);

        JLabel sep = new JLabel("|");
        sep.setFont(FONT_BODY);
        sep.setForeground(Color.BLACK);

        JLabel sysLabel = new JLabel("Inventory Management System");
        sysLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sysLabel.setForeground(Color.BLACK);

        left.add(bizLabel);
        left.add(sep);
        left.add(sysLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        String raw = currentUser.getUsername();
        final String initials = (raw.length() >= 2 ? raw.substring(0, 2) : raw).toUpperCase();

        JLabel avatar = new JLabel() {
            { setPreferredSize(new Dimension(28, 28)); setToolTipText(currentUser.getFullName()); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BTN_PRIMARY_D);
                g2.fillOval(0, 0, 28, 28);
                g2.setColor(BTN_PRIMARY_T);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (28 - fm.stringWidth(initials)) / 2,
                              (28 + fm.getAscent() - fm.getDescent()) / 2);
            }
        };

        JLabel nameLabel = new JLabel(currentUser.getFullName());
        nameLabel.setFont(FONT_SMALL);
        nameLabel.setForeground(TEXT_MUTED);

        right.add(avatar);
        right.add(nameLabel);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(BG_SECONDARY);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        menuBar.setFont(FONT_BODY);

        JMenu mgmtMenu = styledMenu("Management");
        mgmtMenu.add(styledItem("Manage Products",    e -> new ProductManager(currentUser).setVisible(true)));
        mgmtMenu.add(styledItem("Manage Categories",  e -> new CategoryManager(currentUser).setVisible(true)));
        mgmtMenu.addSeparator();
        mgmtMenu.add(styledItem("Stock Management",   e -> new StockManager(currentUser).setVisible(true)));
        mgmtMenu.add(styledItem("Low Stock View",     e -> new LowStockView(currentUser).setVisible(true)));
        mgmtMenu.add(styledItem("Record Sale",        e -> new RecordSale(currentUser).setVisible(true)));

        JMenu userMenu = styledMenu(currentUser.getFullName());
        userMenu.add(styledItem("My Profile",         e -> showUserProfile()));
        userMenu.add(styledItem("Change Password",    e -> showChangePasswordDialog()));
        userMenu.addSeparator();
        userMenu.add(styledItem("Logout",             e -> logout()));

        JMenu helpMenu = styledMenu("Help");
        helpMenu.add(styledItem("About",              e -> showAboutDialog()));

        menuBar.add(mgmtMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(userMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private JMenu styledMenu(String text) {
        JMenu m = new JMenu(text);
        m.setFont(FONT_BOLD);
        m.setForeground(TEXT_PRIMARY);
        return m;
    }

    private JMenuItem styledItem(String text, ActionListener al) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(FONT_BODY);
        item.setForeground(TEXT_PRIMARY);
        item.addActionListener(al);
        return item;
    }

    private JPanel buildMainContent() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(new EmptyBorder(20, 28, 20, 28));

        panel.add(buildWelcomePanel(), BorderLayout.NORTH);
        panel.add(buildStatsGrid(),    BorderLayout.CENTER);
        panel.add(buildActionsPanel(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildWelcomePanel() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_PRIMARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(18, 22, 18, 22)));

        String biz = currentUser.getBusinessName();
        if (biz == null || biz.isEmpty()) biz = "Your Business";

        JLabel welcome = new JLabel("Welcome back, " + currentUser.getFullName());
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcome.setForeground(TEXT_PRIMARY);

        JLabel bizLine = new JLabel(biz);
        bizLine.setFont(FONT_LABEL);
        bizLine.setForeground(TEXT_SECONDARY);

        JLabel dateLine = new JLabel(new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new Date()));
        dateLine.setFont(FONT_SMALL);
        dateLine.setForeground(TEXT_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(welcome);
        text.add(Box.createVerticalStrut(4));
        text.add(bizLine);

        card.add(text,     BorderLayout.WEST);
        card.add(dateLine, BorderLayout.EAST);
        return card;
    }

    private JPanel buildStatsGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel c1 = buildStatCard("Total products",       "0", CARD_BLUE_BG,  CARD_BLUE_FG);
        JPanel c2 = buildStatCard("Total stock items",    "0", CARD_GREEN_BG, CARD_GREEN_FG);
        JPanel c3 = buildStatCard("Inventory value",      "₱0", CARD_AMBER_BG, CARD_AMBER_FG);
        JPanel c4 = buildStatCard("Low stock items",      "0", CARD_RED_BG,   CARD_RED_FG);

        totalProductsLabel = getValueLabel(c1);
        totalStockLabel    = getValueLabel(c2);
        totalValueLabel    = getValueLabel(c3);
        lowStockLabel      = getValueLabel(c4);

        grid.add(c1); grid.add(c2); grid.add(c3); grid.add(c4);
        return grid;
    }

    private JPanel buildStatCard(String title, String value, Color bg, Color fg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_PRIMARY);
        card.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));

        JPanel accent = new JPanel();
        accent.setBackground(bg);
        accent.setPreferredSize(new Dimension(0, 5));
        card.add(accent, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SMALL);
        titleLbl.setForeground(TEXT_MUTED);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(fg);
        valueLbl.setAlignmentX(LEFT_ALIGNMENT);

        content.add(titleLbl);
        content.add(Box.createVerticalStrut(8));
        content.add(valueLbl);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel getValueLabel(JPanel card) {
        JPanel content = (JPanel) card.getComponent(1);
        return (JLabel) content.getComponent(2);
    }

    private JPanel buildActionsPanel() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_PRIMARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(16, 20, 16, 20)));

        JLabel sectionLbl = new JLabel("QUICK ACTIONS");
        sectionLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sectionLbl.setForeground(TEXT_MUTED);
        sectionLbl.setBorder(new EmptyBorder(0, 0, 12, 0));
        card.add(sectionLbl, BorderLayout.NORTH);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);

        btns.add(buildActionButton("Restock product",     BTN_PRIMARY,         BTN_PRIMARY_H,  BTN_PRIMARY_T));
        btns.add(buildActionButton("Record sale",         new Color(0x3B6D11), new Color(0x27500A), new Color(0xEAF3DE)));
        btns.add(buildActionButton("View low stock",      new Color(0x854F0B), new Color(0x633806), new Color(0xFAEEDA)));
        btns.add(buildActionButton("Manage products",     new Color(0x444441), new Color(0x2C2C2A), new Color(0xF1EFE8)));
        btns.add(buildActionButton("Manage categories",   new Color(0x444441), new Color(0x2C2C2A), new Color(0xF1EFE8)));

        Component[] c = btns.getComponents();
        ((JButton) c[0]).addActionListener(e -> new StockManager(currentUser).setVisible(true));
        ((JButton) c[1]).addActionListener(e -> new RecordSale(currentUser).setVisible(true));
        ((JButton) c[2]).addActionListener(e -> new LowStockView(currentUser).setVisible(true));
        ((JButton) c[3]).addActionListener(e -> new ProductManager(currentUser).setVisible(true));
        ((JButton) c[4]).addActionListener(e -> new CategoryManager(currentUser).setVisible(true));

        card.add(btns, BorderLayout.CENTER);
        return card;
    }

    private JButton buildActionButton(String text, Color bg, Color hoverBg, Color fg) {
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
        btn.setFont(FONT_BOLD);
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.setPreferredSize(new Dimension(160, 38));
        return btn;
    }

    private void showUserProfile() {
        JDialog dlg = new JDialog(this, "My profile", true);
        dlg.setSize(380, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setBackground(BG_PRIMARY);

        JPanel panel = new JPanel();
        panel.setBackground(BG_PRIMARY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 28, 8, 28));

        JLabel avatar = new JLabel() {
            { setPreferredSize(new Dimension(52, 52)); setMaximumSize(new Dimension(52, 52)); setAlignmentX(CENTER_ALIGNMENT); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BLUE_BG);
                g2.fillOval(0, 0, 52, 52);
                g2.setColor(BTN_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String ini = currentUser.getUsername().length() >= 2
                    ? currentUser.getUsername().substring(0, 2).toUpperCase()
                    : currentUser.getUsername().toUpperCase();
                g2.drawString(ini, (52 - fm.stringWidth(ini)) / 2,
                              (52 + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        panel.add(avatar);
        panel.add(Box.createVerticalStrut(12));

        String[][] rows = {
            {"Username",      currentUser.getUsername()},
            {"Full name",     currentUser.getFullName()},
            {"Business",      firstNonEmpty(currentUser.getBusinessName(), "Not specified")},
            {"User ID",       String.valueOf(currentUser.getUserId())},
        };
        for (String[] row : rows) {
            panel.add(profileRow(row[0], row[1]));
            panel.add(Box.createVerticalStrut(8));
        }

        String sql = "SELECT created_at FROM users WHERE user_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                panel.add(profileRow("Member since", rs.getString("created_at")));
            }
        } catch (SQLException ex) { ex.printStackTrace(); }

        panel.add(Box.createVerticalStrut(16));
        JButton close = buildActionButton("Close", BG_SECONDARY, BG_HOVER, TEXT_SECONDARY);
        close.setAlignmentX(CENTER_ALIGNMENT);
        close.addActionListener(e -> dlg.dispose());
        panel.add(close);

        dlg.add(panel);
        dlg.setVisible(true);
    }

    private JPanel profileRow(String key, String val) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JLabel k = new JLabel(key);
        k.setFont(FONT_SMALL);
        k.setForeground(TEXT_MUTED);
        k.setPreferredSize(new Dimension(90, 18));
        JLabel v = new JLabel(val);
        v.setFont(FONT_LABEL);
        v.setForeground(TEXT_PRIMARY);
        row.add(k, BorderLayout.WEST);
        row.add(v, BorderLayout.CENTER);
        return row;
    }

    private void showChangePasswordDialog() {
        JDialog dlg = new JDialog(this, "Change password", true);
        dlg.setSize(360, 280);
        dlg.setLocationRelativeTo(this);
        dlg.setBackground(BG_PRIMARY);

        JPanel panel = new JPanel();
        panel.setBackground(BG_PRIMARY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 28, 20, 28));

        JLabel heading = new JLabel("Change password");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(TEXT_PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(heading);
        panel.add(Box.createVerticalStrut(16));

        JPasswordField currField    = styledPasswordField();
        JPasswordField newField     = styledPasswordField();
        JPasswordField confirmField = styledPasswordField();

        panel.add(pwdRow("Current password", currField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(pwdRow("New password",     newField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(pwdRow("Confirm",          confirmField));
        panel.add(Box.createVerticalStrut(20));

        JButton updateBtn = buildActionButton("Update password", BTN_PRIMARY, BTN_PRIMARY_H, BTN_PRIMARY_T);
        updateBtn.setAlignmentX(LEFT_ALIGNMENT);
        updateBtn.addActionListener(e -> {
            String curr    = new String(currField.getPassword());
            String newPwd  = new String(newField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (curr.isEmpty() || newPwd.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Please fill in all fields."); return;
            }
            if (!newPwd.equals(confirm)) {
                JOptionPane.showMessageDialog(dlg, "New passwords do not match."); return;
            }
            if (newPwd.length() < 4) {
                JOptionPane.showMessageDialog(dlg, "Password must be at least 4 characters."); return;
            }
            String sql = "SELECT password FROM users WHERE user_id = ?";
            try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
                ps.setInt(1, currentUser.getUserId());
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getString("password").equals(DatabaseConnection.hashPassword(curr))) {
                    String upd = "UPDATE users SET password = ? WHERE user_id = ?";
                    try (PreparedStatement ups = DatabaseConnection.getConnection().prepareStatement(upd)) {
                        ups.setString(1, DatabaseConnection.hashPassword(newPwd));
                        ups.setInt(2, currentUser.getUserId());
                        ups.executeUpdate();
                        JOptionPane.showMessageDialog(dlg, "Password updated successfully.");
                        dlg.dispose();
                    }
                } else {
                    JOptionPane.showMessageDialog(dlg, "Current password is incorrect.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
            }
        });
        panel.add(updateBtn);

        dlg.add(panel);
        dlg.setVisible(true);
    }

    private JPanel pwdRow(String label, JPasswordField field) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_SECONDARY);
        row.add(lbl,   BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(FONT_BODY);
        f.setBackground(BG_PRIMARY);
        f.setForeground(TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(6, 8, 6, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return f;
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
            "Small Business Inventory Management System\n\n" +
            "Version: 1.0\n" +
            "Developer: RenZedNa\n" +
            "(1st Year Computer Science Block C — Gordon College)\n" +
            "Course: Computer Programming 2 & Information Management\n\n" +
            "© 2026 RenZedNa. All Rights Reserved.",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadStatistics() {
        String sql = "SELECT COUNT(DISTINCT p.product_id) as total_products, " +
                     "SUM(p.stock_quantity) as total_stock, " +
                     "SUM(p.unit_price * p.stock_quantity) as total_value, " +
                     "COUNT(CASE WHEN p.stock_quantity <= p.low_stock_threshold " +
                     "AND p.stock_quantity >= 0 THEN 1 END) as low_stock_count " +
                     "FROM products p WHERE p.user_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                totalProductsLabel.setText(String.valueOf(rs.getInt("total_products")));
                totalStockLabel.setText(String.valueOf(rs.getInt("total_stock")));
                totalValueLabel.setText(String.format("₱%,.2f", rs.getDouble("total_value")));
                lowStockLabel.setText(String.valueOf(rs.getInt("low_stock_count")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginScreen().setVisible(true);
        }
    }

    private String firstNonEmpty(String a, String fallback) {
        return (a != null && !a.isEmpty()) ? a : fallback;
    }
}