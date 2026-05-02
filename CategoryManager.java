package inventorysystem;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import inventorysystem.models.User;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;

public class CategoryManager extends JFrame {

    
    private static final Color BG_PRIMARY    = new Color(0xFFFFFF);
    private static final Color BG_SECONDARY  = new Color(0xF7F6F3);
    private static final Color BG_HOVER      = new Color(0xF1EFE8);
    private static final Color BG_SELECTED   = new Color(0xE6F1FB);

    private static final Color BORDER_LIGHT  = new Color(0xE0DFDA);

    private static final Color BTN_PRIMARY   = new Color(0x185FA5);
    private static final Color BTN_PRIMARY_H = new Color(0x0C447C);
    private static final Color BTN_PRIMARY_T = new Color(0xE6F1FB);
    private static final Color BTN_DANGER    = new Color(0xFCEBEB);
    private static final Color BTN_DANGER_BD = new Color(0xF09595);
    private static final Color BTN_DANGER_T  = new Color(0xA32D2D);

    private static final Color TEXT_PRIMARY   = new Color(0x1A1A18);
    private static final Color TEXT_SECONDARY = new Color(0x5F5E5A);
    private static final Color TEXT_MUTED     = new Color(0x888780);

    private static final Color BADGE_BLUE_BG  = new Color(0xE6F1FB);
    private static final Color BADGE_BLUE_FG  = new Color(0x0C447C);
    private static final Color BADGE_TEAL_BG  = new Color(0xE1F5EE);
    private static final Color BADGE_TEAL_FG  = new Color(0x0F6E56);
    private static final Color BADGE_AMBER_BG = new Color(0xFAEEDA);
    private static final Color BADGE_AMBER_FG = new Color(0x854F0B);
    private static final Color BADGE_GRAY_BG  = new Color(0xF1EFE8);
    private static final Color BADGE_GRAY_FG  = new Color(0x5F5E5A);

    // fonts
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 12);

    // ui components
    private JTable categoryTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, searchField;
    private JTextArea  descArea;
    private JLabel     statusLabel, selectedLabel, countLabel;
    private int        selectedCategoryId = -1;
    private int        selectedRowNumber = -1;
    private HashMap<String, Integer> categoryMap;
    private final User currentUser;

    // constructor
    public CategoryManager(User currentUser) {
        this.currentUser = currentUser;

        setTitle("Manage Categories");
        setSize(920, 560);
        setMinimumSize(new Dimension(720, 440));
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
        split.setDividerLocation(300);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(BORDER_LIGHT);

        root.add(split,            BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
        loadCategories();
    }

    // title bar with traffic-light dots, centered title, and user badge
    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_SECONDARY);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        bar.setPreferredSize(new Dimension(0, 38));

        // Traffic-light dots (decorative)
        JPanel dots = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        dots.setOpaque(false);
        dots.setBorder(new EmptyBorder(0, 14, 0, 0));
        int[] dotColors = {0xE24B4A, 0xEF9F27, 0x639922};
        for (int c : dotColors) {
            dots.add(new JLabel() {
                { setPreferredSize(new Dimension(11, 11)); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(c));
                    g2.fillOval(0, 0, 11, 11);
                }
            });
        }

        // Centered title
        JLabel title = new JLabel("Manage categories", SwingConstants.CENTER);
        title.setFont(FONT_BOLD);
        title.setForeground(TEXT_SECONDARY);

        // User avatar + name
        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        userBadge.setOpaque(false);
        userBadge.setBorder(new EmptyBorder(0, 0, 0, 14));

        String initials = currentUser.getUsername().length() >= 2
            ? currentUser.getUsername().substring(0, 2).toUpperCase()
            : currentUser.getUsername().toUpperCase();

        userBadge.add(new JLabel() {
            { setPreferredSize(new Dimension(22, 22)); setToolTipText(currentUser.getUsername()); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xE6F1FB));
                g2.fillOval(0, 0, 22, 22);
                g2.setColor(new Color(0x185FA5));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                FontMetrics fm = g2.getFontMetrics();
                int x = (22 - fm.stringWidth(initials)) / 2;
                int y = (22 + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(initials, x, y);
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

   
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PRIMARY);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(sectionLabel("Category details"));
        panel.add(Box.createVerticalStrut(14));

        panel.add(fieldLabel("Category name"));
        panel.add(Box.createVerticalStrut(5));
        nameField = styledTextField();
        panel.add(nameField);

        panel.add(Box.createVerticalStrut(14));
        panel.add(fieldLabel("Description"));
        panel.add(Box.createVerticalStrut(5));

        descArea = new JTextArea(4, 20);
        descArea.setFont(FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(BG_PRIMARY);
        descArea.setForeground(TEXT_PRIMARY);
        descArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(6, 8, 6, 8)
        ));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        descScroll.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(descScroll);

        panel.add(Box.createVerticalStrut(20));

        // Buttons: 2×2 grid
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 7, 7));
        btnGrid.setOpaque(false);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        btnGrid.setAlignmentX(LEFT_ALIGNMENT);

        JButton addBtn    = buildButton("+ Add",   BTN_PRIMARY,   BTN_PRIMARY_H,  BTN_PRIMARY_T, true);
        JButton updateBtn = buildButton("Update",  BG_PRIMARY,    BG_HOVER,       BTN_PRIMARY,   false);
        JButton deleteBtn = buildButton("Delete",  BTN_DANGER,    new Color(0xF7C1C1), BTN_DANGER_T, false);
        JButton clearBtn  = buildButton("Clear",   BG_PRIMARY,    BG_HOVER,       TEXT_SECONDARY, false);

        // Add a border accent to Update button
        updateBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BTN_PRIMARY),
            new EmptyBorder(5, 10, 5, 10)
        ));
        deleteBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BTN_DANGER_BD),
            new EmptyBorder(5, 10, 5, 10)
        ));

        addBtn.addActionListener(e -> addCategory());
        updateBtn.addActionListener(e -> updateCategory());
        deleteBtn.addActionListener(e -> deleteCategory());
        clearBtn.addActionListener(e -> clearForm());

        btnGrid.add(addBtn);
        btnGrid.add(updateBtn);
        btnGrid.add(deleteBtn);
        btnGrid.add(clearBtn);
        panel.add(btnGrid);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_PRIMARY);

        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(BG_SECONDARY);
        searchBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
            new EmptyBorder(10, 14, 10, 14)
        ));
        searchField = styledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search categories...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filterTable(); }
        });
        countLabel = new JLabel("0 categories");
        countLabel.setFont(FONT_SMALL);
        countLabel.setForeground(TEXT_MUTED);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(countLabel,  BorderLayout.EAST);
        panel.add(searchBar, BorderLayout.NORTH);

        // Table - with Category Number column
        String[] cols = {"#", "Name", "Description", "Products"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        categoryTable = new JTable(tableModel);
        categoryTable.setFont(FONT_BODY);
        categoryTable.setRowHeight(38);
        categoryTable.setShowGrid(false);
        categoryTable.setIntercellSpacing(new Dimension(0, 0));
        categoryTable.setSelectionBackground(BG_SELECTED);
        categoryTable.setSelectionForeground(TEXT_PRIMARY);
        categoryTable.setBackground(BG_PRIMARY);
        categoryTable.setFillsViewportHeight(true);
        categoryTable.setBorder(null);

        // Header styling
        JTableHeader header = categoryTable.getTableHeader();
        header.setFont(FONT_SMALL);
        header.setBackground(BG_SECONDARY);
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        // Column widths
        categoryTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        categoryTable.getColumnModel().getColumn(0).setMaxWidth(60);
        categoryTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        categoryTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        categoryTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        categoryTable.getColumnModel().getColumn(3).setMaxWidth(90);

        // Custom renderers
        categoryTable.getColumnModel().getColumn(0).setCellRenderer(new NumberRenderer());
        categoryTable.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer());
        categoryTable.getColumnModel().getColumn(2).setCellRenderer(new SecondaryRenderer());
        categoryTable.getColumnModel().getColumn(3).setCellRenderer(new CenteredRenderer());

        // Selection listener
        categoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedCategory();
        });

        // Row hover effect via mouse motion
        categoryTable.addMouseMotionListener(new MouseMotionAdapter() {
            int lastRow = -1;
            @Override public void mouseMoved(MouseEvent e) {
                int row = categoryTable.rowAtPoint(e.getPoint());
                if (row != lastRow) { lastRow = row; categoryTable.repaint(); }
            }
        });

        JScrollPane scroll = new JScrollPane(categoryTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PRIMARY);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_SECONDARY);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
            new EmptyBorder(6, 16, 6, 16)
        ));
        statusLabel = new JLabel("Select a row to edit");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_MUTED);

        selectedLabel = new JLabel();
        selectedLabel.setFont(FONT_SMALL);
        selectedLabel.setForeground(BTN_PRIMARY);

        bar.add(statusLabel,  BorderLayout.WEST);
        bar.add(selectedLabel, BorderLayout.EAST);
        return bar;
    }

    
    private void loadCategories() {
        tableModel.setRowCount(0);
        categoryMap = new HashMap<>();
        String sql = "SELECT c.category_id, c.category_name, c.description, " +
                     "COUNT(p.product_id) as product_count " +
                     "FROM categories c LEFT JOIN products p ON c.category_id = p.category_id " +
                     "WHERE c.user_id = ? " +
                     "GROUP BY c.category_id, c.category_name, c.description " +
                     "ORDER BY c.category_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            int rowNumber = 1;
            while (rs.next()) {
                int id        = rs.getInt("category_id");
                String name   = rs.getString("category_name");
                String desc   = rs.getString("description");
                int count     = rs.getInt("product_count");
                tableModel.addRow(new Object[]{rowNumber, name, desc == null ? "" : desc, count});
                categoryMap.put(name, id);
                rowNumber++;
            }
        } catch (SQLException ex) {
            setStatus("Error loading categories: " + ex.getMessage(), true);
        }
        updateCount();
    }

    private void loadSelectedCategory() {
        int row = categoryTable.getSelectedRow();
        if (row >= 0) {
            // Get category ID from the map using the name
            String categoryName = (String) tableModel.getValueAt(row, 1);
            selectedCategoryId = categoryMap.get(categoryName);
            selectedRowNumber = (int) tableModel.getValueAt(row, 0);
            nameField.setText(categoryName);
            descArea.setText((String) tableModel.getValueAt(row, 2));
            selectedLabel.setText("Selected: #" + selectedRowNumber + " - " + categoryName);
            setStatus("Editing \"" + categoryName + "\"", false);
        }
    }

    private void addCategory() {
        String name = nameField.getText().trim();
        String desc = descArea.getText().trim();
        if (name.isEmpty()) { setStatus("Category name is required!", true); return; }
        String sql = "INSERT INTO categories (category_name, description, user_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, desc.isEmpty() ? null : desc);
            ps.setInt(3, currentUser.getUserId());
            ps.executeUpdate();
            setStatus("Category \"" + name + "\" added successfully", false);
            clearForm();
            loadCategories();
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate"))
                setStatus("Category name already exists!", true);
            else
                setStatus("Error: " + ex.getMessage(), true);
        }
    }

    private void updateCategory() {
        if (selectedCategoryId == -1) { setStatus("Please select a category to update!", true); return; }
        String name = nameField.getText().trim();
        String desc = descArea.getText().trim();
        if (name.isEmpty()) { setStatus("Category name is required!", true); return; }
        String sql = "UPDATE categories SET category_name=?, description=? WHERE category_id=? AND user_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, desc.isEmpty() ? null : desc);
            ps.setInt(3, selectedCategoryId);
            ps.setInt(4, currentUser.getUserId());
            ps.executeUpdate();
            setStatus("Category updated successfully", false);
            clearForm();
            loadCategories();
        } catch (SQLException ex) {
            setStatus("Error: " + ex.getMessage(), true);
        }
    }

    private void deleteCategory() {
        if (selectedCategoryId == -1) { setStatus("Please select a category to delete!", true); return; }
        String checkSql = "SELECT COUNT(*) FROM products WHERE category_id=? AND user_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(checkSql)) {
            ps.setInt(1, selectedCategoryId);
            ps.setInt(2, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            if (count > 0) {
                setStatus("Cannot delete — " + count + " product(s) still assigned.", true);
                return;
            }
        } catch (SQLException ex) {
            setStatus("Error: " + ex.getMessage(), true);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this category?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM categories WHERE category_id=? AND user_id=?";
            try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
                ps.setInt(1, selectedCategoryId);
                ps.setInt(2, currentUser.getUserId());
                ps.executeUpdate();
                setStatus("Category deleted", false);
                clearForm();
                loadCategories();
            } catch (SQLException ex) {
                setStatus("Error: " + ex.getMessage(), true);
            }
        }
    }

    private void clearForm() {
        selectedCategoryId = -1;
        selectedRowNumber = -1;
        nameField.setText("");
        descArea.setText("");
        categoryTable.clearSelection();
        selectedLabel.setText("");
        setStatus("Select a row to edit", false);
    }

    private void filterTable() {
        String q = searchField.getText().trim().toLowerCase();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        categoryTable.setRowSorter(sorter);
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + q, 1, 2));
        }
        updateCount();
    }

    private void updateCount() {
        int n = categoryTable.getRowCount();
        countLabel.setText(n + " categor" + (n == 1 ? "y" : "ies"));
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setForeground(isError ? BTN_DANGER_T : TEXT_MUTED);
    }

    public void refreshCategories() {
        loadCategories();
    }

    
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
            new EmptyBorder(6, 8, 6, 8)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JButton buildButton(String text, Color bg, Color hoverBg, Color fg, boolean bold) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            }); }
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
            new EmptyBorder(5, 10, 5, 10)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Custom cell renderers ─────────────────────────────────────────────────

    /** Number renderer for Category # column */
    private class NumberRenderer extends DefaultTableCellRenderer {
        NumberRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_SMALL);
            setForeground(TEXT_MUTED);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            return this;
        }
    }

    /** Colored pill badge (Name column) */
    private class BadgeRenderer extends JPanel implements TableCellRenderer {
        private final JLabel pill = new JLabel();
        BadgeRenderer() {
            setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
            setOpaque(true);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setOpaque(true);
            pill.setBorder(new EmptyBorder(3, 9, 3, 9));
            add(pill);
        }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            String name = v == null ? "" : v.toString();
            // Cycle badge color based on hash so same category always gets same color
            Color bgColor, fgColor;
            int bucket = Math.abs(name.hashCode()) % 4;
            if (bucket == 0)      { bgColor = BADGE_BLUE_BG;  fgColor = BADGE_BLUE_FG; }
            else if (bucket == 1) { bgColor = BADGE_TEAL_BG;  fgColor = BADGE_TEAL_FG; }
            else if (bucket == 2) { bgColor = BADGE_AMBER_BG; fgColor = BADGE_AMBER_FG; }
            else                  { bgColor = BADGE_GRAY_BG;  fgColor = BADGE_GRAY_FG; }
            pill.setText(name);
            pill.setBackground(bgColor);
            pill.setForeground(fgColor);
            // Rounded pill shape
            pill.setBorder(new EmptyBorder(3, 9, 3, 9));
            pill.setOpaque(false);
            // Draw pill background manually
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Paint pill background for child label
            Component child = getComponent(0);
            if (child instanceof JLabel) {
                JLabel lbl = (JLabel) child;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Rectangle b = lbl.getBounds();
                // offset by parent insets
                g2.setColor(lbl.getBackground() != null ? lbl.getBackground() : BADGE_GRAY_BG);
                g2.fillRoundRect(b.x, b.y, b.width, b.height, 12, 12);
                g2.dispose();
            }
        }
    }

    /** Secondary/muted text (Description column) */
    private class SecondaryRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_BODY);
            setForeground(TEXT_SECONDARY);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 6, 0, 6));
            return this;
        }
    }

    /** Right-aligned centered (Products column) */
    private class CenteredRenderer extends DefaultTableCellRenderer {
        CenteredRenderer() { setHorizontalAlignment(SwingConstants.CENTER); }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(FONT_BODY);
            int count = v instanceof Integer ? (int) v : 0;
            setForeground(count == 0 ? TEXT_MUTED : TEXT_PRIMARY);
            setBackground(sel ? BG_SELECTED : BG_PRIMARY);
            setBorder(new EmptyBorder(0, 0, 0, 14));
            return this;
        }
    }
}