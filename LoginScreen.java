package inventorysystem;

import inventorysystem.models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

@SuppressWarnings("unused")
public class LoginScreen extends JFrame {

    // ── Design tokens ─────────────────────────────────────────────────────────
    private static final Color BRAND_BLUE    = new Color(0x1D4ED8);   // deep blue
    private static final Color BRAND_ACCENT  = new Color(0x3B82F6);   // medium blue
    private static final Color BRAND_GREEN   = new Color(0x4ADE80);   // feature highlight
    private static final Color OVERLAY_DARK  = new Color(10, 20, 60, 210); // left panel overlay

    private static final Color WHITE         = Color.WHITE;
    private static final Color FIELD_BG      = new Color(0xF8FAFC);
    private static final Color FIELD_BORDER  = new Color(0xE2E8F0);
    private static final Color FIELD_FOCUS   = new Color(0x3B82F6);
    private static final Color TEXT_DARK     = new Color(0x0F172A);
    private static final Color TEXT_MUTED    = new Color(0x64748B);
    private static final Color TEXT_LINK     = new Color(0x2563EB);

    private static final Color BTN_PRIMARY   = new Color(0x2563EB);
    private static final Color BTN_PRIMARY_H = new Color(0x1D4ED8);
    private static final Color BTN_OUTLINE   = new Color(0xF1F5F9);
    private static final Color BTN_OUTLINE_H = new Color(0xE2E8F0);

    private static final Font FONT_HERO   = new Font("Segoe UI", Font.BOLD,  28);
    private static final Font FONT_SUB    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_FIELD  = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BRAND  = new Font("Segoe UI", Font.BOLD,  22);

    // ── Widgets ───────────────────────────────────────────────────────────────
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton, registerButton, exitButton, forgotPasswordButton;
    private JPanel         loginPanel, registerPanel, forgotPasswordPanel;
    private CardLayout     cardLayout;
    private JPanel         mainCardPanel;

    // Register fields
    private JTextField     regUsernameField, regFullNameField, regBusinessNameField;
    private JPasswordField regPasswordField;
    private JButton        submitRegisterButton, backToLoginButton;

    // Forgot password fields
    private JTextField     forgotUsernameField, forgotFullNameField;
    private JPasswordField newPasswordField, confirmPasswordField;
    private JButton        resetPasswordButton, backToLoginFromForgotButton;

    // State
    private int    failedAttempts        = 0;
    private String lastAttemptedUsername = "";

    // ── Constructor ───────────────────────────────────────────────────────────
    public LoginScreen() {
        setTitle("Small Business Inventory System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout    = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);

        loginPanel          = createLoginPanel();
        registerPanel       = createRegisterPanel();
        forgotPasswordPanel = createForgotPasswordPanel();

        mainCardPanel.add(loginPanel,          "LOGIN");
        mainCardPanel.add(registerPanel,       "REGISTER");
        mainCardPanel.add(forgotPasswordPanel, "FORGOT");

        add(mainCardPanel);
        cardLayout.show(mainCardPanel, "LOGIN");
    }

    // =========================================================================
    //  LOGIN PANEL
    // =========================================================================
    private JPanel createLoginPanel() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        root.add(buildLeftBranding(
            "Small Business\nInventory System",
            "Manage your stock, track products,\nand grow your business with confidence.",
            new String[]{"Real-time stock tracking", "Sales & purchase reports", "Low stock alerts"}
        ));

        // ── Right white form ──────────────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(WHITE);
        right.setBorder(new EmptyBorder(50, 60, 50, 60));

        GridBagConstraints g = new GridBagConstraints();
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.weightx   = 1;
        g.gridx     = 0;
        g.gridwidth = 1;

        // Icon badge
        g.gridy = 0; g.insets = new Insets(0, 0, 20, 0);
        right.add(makeIconBadge(), g);

        // Welcome heading
        g.gridy = 1; g.insets = new Insets(0, 0, 4, 0);
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(FONT_HERO);
        welcome.setForeground(TEXT_DARK);
        right.add(welcome, g);

        // Subtitle
        g.gridy = 2; g.insets = new Insets(0, 0, 28, 0);
        JLabel sub = new JLabel("Sign in to your inventory account");
        sub.setFont(FONT_SUB);
        sub.setForeground(TEXT_MUTED);
        right.add(sub, g);

        // Username
        g.gridy = 3; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Username"), g);
        g.gridy = 4; g.insets = new Insets(0, 0, 16, 0);
        usernameField = makeTextField("Enter your username", false);
        right.add(wrapWithIcon(usernameField, "\uD83D\uDC64"), g);  // 👤

        // Password
        g.gridy = 5; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Password"), g);
        g.gridy = 6; g.insets = new Insets(0, 0, 4, 0);
        passwordField = (JPasswordField) makeTextField("Enter your password", true);
        right.add(wrapPasswordField(passwordField), g);

        // Forgot password link
        g.gridy = 7; g.insets = new Insets(0, 0, 24, 0);
        forgotPasswordButton = linkButton("Forgot password?");
        JPanel forgotRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotRow.setOpaque(false);
        forgotRow.add(forgotPasswordButton);
        right.add(forgotRow, g);
        forgotPasswordButton.addActionListener(e -> {
            resetFailedAttempts();
            cardLayout.show(mainCardPanel, "FORGOT");
        });

        // Sign In button
        g.gridy = 8; g.insets = new Insets(0, 0, 20, 0);
        loginButton = primaryBtn("  \u2192  Sign In");
        right.add(loginButton, g);
        loginButton.addActionListener(new LoginAction());
        getRootPane().setDefaultButton(loginButton);

        // Divider
        g.gridy = 9; g.insets = new Insets(0, 0, 20, 0);
        right.add(orDivider(), g);

        // Create account button
        g.gridy = 10; g.insets = new Insets(0, 0, 0, 0);
        registerButton = outlineBtn("\uD83D\uDC64  Create New Account");
        right.add(registerButton, g);
        registerButton.addActionListener(e -> {
            resetFailedAttempts();
            cardLayout.show(mainCardPanel, "REGISTER");
        });

        root.add(right);
        return root;
    }

    // =========================================================================
    //  REGISTER PANEL
    // =========================================================================
    private JPanel createRegisterPanel() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        root.add(buildLeftBranding(
            "Create Your\nAccount",
            "Join thousands of small business owners\nmanaging inventory with ease.",
            new String[]{"Free to get started", "Secure & private data", "Easy product management"}
        ));

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(WHITE);
        right.setBorder(new EmptyBorder(40, 60, 40, 60));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1; g.gridx = 0;

        g.gridy = 0; g.insets = new Insets(0, 0, 6, 0);
        JLabel title = new JLabel("Create new account");
        title.setFont(FONT_HERO);
        title.setForeground(TEXT_DARK);
        right.add(title, g);

        g.gridy = 1; g.insets = new Insets(0, 0, 24, 0);
        JLabel sub = new JLabel("Fill in the details below to get started");
        sub.setFont(FONT_SUB);
        sub.setForeground(TEXT_MUTED);
        right.add(sub, g);

        // Full Name
        g.gridy = 2; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Full Name"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 14, 0);
        regFullNameField = (JTextField) makeTextField("Enter your full name", false);
        right.add(regFullNameField, g);

        // Business Name
        g.gridy = 4; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Business Name"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 14, 0);
        regBusinessNameField = (JTextField) makeTextField("Enter your business name", false);
        right.add(regBusinessNameField, g);

        // Username
        g.gridy = 6; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Username"), g);
        g.gridy = 7; g.insets = new Insets(0, 0, 14, 0);
        regUsernameField = (JTextField) makeTextField("Choose a username", false);
        right.add(regUsernameField, g);

        // Password
        g.gridy = 8; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Password"), g);
        g.gridy = 9; g.insets = new Insets(0, 0, 24, 0);
        regPasswordField = (JPasswordField) makeTextField("Create a password", true);
        right.add(regPasswordField, g);

        // Register button
        g.gridy = 10; g.insets = new Insets(0, 0, 16, 0);
        submitRegisterButton = primaryBtn("Create Account");
        right.add(submitRegisterButton, g);
        submitRegisterButton.addActionListener(e -> registerUser());

        // Back link
        g.gridy = 11; g.insets = new Insets(0, 0, 0, 0);
        backToLoginButton = outlineBtn("\u2190  Back to Sign In");
        right.add(backToLoginButton, g);
        backToLoginButton.addActionListener(e -> {
            clearRegisterFields();
            cardLayout.show(mainCardPanel, "LOGIN");
        });

        root.add(right);
        return root;
    }

    // =========================================================================
    //  FORGOT PASSWORD PANEL
    // =========================================================================
    private JPanel createForgotPasswordPanel() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        root.add(buildLeftBranding(
            "Reset Your\nPassword",
            "Verify your identity to securely reset\nyour account password.",
            new String[]{"Identity verification", "Instant password reset", "Secure & encrypted"}
        ));

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(WHITE);
        right.setBorder(new EmptyBorder(40, 60, 40, 60));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1; g.gridx = 0;

        g.gridy = 0; g.insets = new Insets(0, 0, 6, 0);
        JLabel title = new JLabel("Reset password");
        title.setFont(FONT_HERO);
        title.setForeground(TEXT_DARK);
        right.add(title, g);

        g.gridy = 1; g.insets = new Insets(0, 0, 24, 0);
        JLabel sub = new JLabel("Enter your username and full name to verify");
        sub.setFont(FONT_SUB);
        sub.setForeground(TEXT_MUTED);
        right.add(sub, g);

        // Username
        g.gridy = 2; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Username"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 14, 0);
        forgotUsernameField = (JTextField) makeTextField("Enter your username", false);
        right.add(forgotUsernameField, g);

        // Full Name
        g.gridy = 4; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Full Name"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 14, 0);
        forgotFullNameField = (JTextField) makeTextField("Enter your registered full name", false);
        right.add(forgotFullNameField, g);

        // New Password
        g.gridy = 6; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("New Password"), g);
        g.gridy = 7; g.insets = new Insets(0, 0, 14, 0);
        newPasswordField = (JPasswordField) makeTextField("Enter new password", true);
        right.add(newPasswordField, g);

        // Confirm Password
        g.gridy = 8; g.insets = new Insets(0, 0, 6, 0);
        right.add(fieldLabel("Confirm Password"), g);
        g.gridy = 9; g.insets = new Insets(0, 0, 24, 0);
        confirmPasswordField = (JPasswordField) makeTextField("Confirm new password", true);
        right.add(confirmPasswordField, g);

        // Reset button
        g.gridy = 10; g.insets = new Insets(0, 0, 16, 0);
        resetPasswordButton = primaryBtn("Reset Password");
        right.add(resetPasswordButton, g);
        resetPasswordButton.addActionListener(e -> resetPassword());

        // Back link
        g.gridy = 11; g.insets = new Insets(0, 0, 0, 0);
        backToLoginFromForgotButton = outlineBtn("\u2190  Back to Sign In");
        right.add(backToLoginFromForgotButton, g);
        backToLoginFromForgotButton.addActionListener(e -> {
            clearForgotFields();
            cardLayout.show(mainCardPanel, "LOGIN");
        });

        root.add(right);
        return root;
    }

    // =========================================================================
    //  LEFT BRANDING PANEL
    // =========================================================================
    private JPanel buildLeftBranding(String titleText, String bodyText, String[] features) {
        // Custom-painted panel with dark overlay gradient
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Dark blue overlay (solid, since we have no real image in Swing)
                GradientPaint gp = new GradientPaint(
                    0, 0,               new Color(8, 18, 66),
                    getWidth(), getHeight(), new Color(15, 52, 96)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Subtle grid pattern overlay
                g2.setColor(new Color(255, 255, 255, 8));
                for (int x = 0; x < getWidth(); x += 30) {
                    g2.drawLine(x, 0, x, getHeight());
                }
                for (int y = 0; y < getHeight(); y += 30) {
                    g2.drawLine(0, y, getWidth(), y);
                }

                // Decorative circle (bottom right)
                g2.setColor(new Color(59, 130, 246, 40));
                g2.fillOval(getWidth() - 200, getHeight() - 200, 340, 340);

                // Decorative circle (top left)
                g2.setColor(new Color(29, 78, 216, 50));
                g2.fillOval(-80, -80, 280, 280);
            }
        };
        panel.setOpaque(true);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(50, 44, 44, 44));

        // Logo row
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(LEFT_ALIGNMENT);

        // Logo box
        JLabel logoBox = new JLabel("\uD83D\uDCE6") {   // 📦
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        logoBox.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        logoBox.setPreferredSize(new Dimension(40, 40));
        logoBox.setHorizontalAlignment(SwingConstants.CENTER);
        logoBox.setOpaque(false);

        JLabel appName = new JLabel("INVENTTRACK");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        appName.setForeground(new Color(255, 255, 255, 200));
        appName.setAlignmentX(LEFT_ALIGNMENT);

        logoRow.add(logoBox);
        logoRow.add(appName);
        panel.add(logoRow);
        panel.add(Box.createVerticalGlue());

        // Title (supports \n)
        String[] titleLines = titleText.split("\n");
        for (int i = 0; i < titleLines.length; i++) {
            JLabel tl = new JLabel(titleLines[i]);
            tl.setAlignmentX(LEFT_ALIGNMENT);
            if (i == titleLines.length - 1) {
                // Last line in accent green
                tl.setFont(new Font("Segoe UI", Font.BOLD, 32));
                tl.setForeground(BRAND_GREEN);
            } else {
                tl.setFont(new Font("Segoe UI", Font.BOLD, 32));
                tl.setForeground(WHITE);
            }
            panel.add(tl);
        }
        panel.add(Box.createVerticalStrut(12));

        // Body text
        for (String line : bodyText.split("\n")) {
            JLabel bl = new JLabel(line);
            bl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            bl.setForeground(new Color(188, 210, 255));
            bl.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(bl);
        }
        panel.add(Box.createVerticalStrut(30));

        // Feature list
        String[] icons = {"\uD83D\uDCE6", "\uD83D\uDCC8", "\uD83D\uDD14"};  // 📦 📈 🔔
        for (int i = 0; i < features.length; i++) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);

            JLabel ico = new JLabel(i < icons.length ? icons[i] : "\u2022");
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

            JLabel txt = new JLabel(features[i]);
            txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            txt.setForeground(new Color(226, 232, 240));

            row.add(ico);
            row.add(txt);
            panel.add(row);
        }

        panel.add(Box.createVerticalGlue());

        // Copyright
        JLabel copy = new JLabel("\u00A9 2026 InvenTrack. All rights reserved.");
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        copy.setForeground(new Color(148, 163, 184));
        copy.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(copy);

        return panel;
    }

    // =========================================================================
    //  LOGIC (unchanged)
    // =========================================================================
    private void resetPassword() {
        String username  = forgotUsernameField.getText().trim();
        String fullName  = forgotFullNameField.getText().trim();
        String newPass   = new String(newPasswordField.getPassword());
        String confPass  = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || fullName.isEmpty()) {
            error("Please enter both username and full name."); return;
        }
        if (newPass.isEmpty()) { error("Please enter a new password."); return; }
        if (newPass.length() < 4) { error("Password must be at least 4 characters."); return; }
        if (!newPass.equals(confPass)) { error("Passwords do not match."); return; }

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(
                "SELECT user_id FROM users WHERE username = ? AND full_name = ?")) {
            ps.setString(1, username); ps.setString(2, fullName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int uid = rs.getInt("user_id");
                try (PreparedStatement up = DatabaseConnection.getConnection().prepareStatement(
                        "UPDATE users SET password = ? WHERE user_id = ?")) {
                    up.setString(1, DatabaseConnection.hashPassword(newPass));
                    up.setInt(2, uid);
                    up.executeUpdate();
                    info("Password reset successfully!\nYou can now sign in with your new password.");
                    clearForgotFields();
                    resetFailedAttempts();
                    cardLayout.show(mainCardPanel, "LOGIN");
                }
            } else {
                error("Username and Full Name do not match our records.");
            }
        } catch (SQLException ex) { error("Error: " + ex.getMessage()); }
    }

    private void registerUser() {
        String fullName     = regFullNameField.getText().trim();
        String businessName = regBusinessNameField.getText().trim();
        String username     = regUsernameField.getText().trim();
        String password     = new String(regPasswordField.getPassword());

        if (fullName.isEmpty() || businessName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            error("Please fill in all fields."); return;
        }
        if (password.length() < 4) { error("Password must be at least 4 characters."); return; }

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(
                "INSERT INTO users (username, password, full_name, business_name) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, DatabaseConnection.hashPassword(password));
            ps.setString(3, fullName);
            ps.setString(4, businessName);
            ps.executeUpdate();
            info("Account created successfully!\nWelcome, " + fullName + "!");
            clearRegisterFields();
            cardLayout.show(mainCardPanel, "LOGIN");
        } catch (SQLException ex) {
            error(ex.getMessage().contains("Duplicate")
                ? "Username already taken. Please choose another."
                : "Error: " + ex.getMessage());
        }
    }

    private void clearRegisterFields() {
        regFullNameField.setText(""); regBusinessNameField.setText("");
        regUsernameField.setText(""); regPasswordField.setText("");
    }

    private void clearForgotFields() {
        forgotUsernameField.setText(""); forgotFullNameField.setText("");
        newPasswordField.setText(""); confirmPasswordField.setText("");
    }

    private void resetFailedAttempts() { failedAttempts = 0; lastAttemptedUsername = ""; }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Login action ──────────────────────────────────────────────────────────
    private class LoginAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                error("Please enter both username and password."); return;
            }
            authenticateUser(username, password);
        }

        private void authenticateUser(String username, String password) {
            String hashed = DatabaseConnection.hashPassword(password);
            try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(
                    "SELECT user_id, username, full_name, business_name FROM users WHERE username=? AND password=?")) {
                ps.setString(1, username); ps.setString(2, hashed);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    resetFailedAttempts();
                    User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("business_name")
                    );
                    info("Welcome back, " + user.getFullName() + "!\nBusiness: " + user.getBusinessName());
                    new Dashboard(user).setVisible(true);
                    dispose();
                } else {
                    failedAttempts++;
                    lastAttemptedUsername = username;
                    int remaining = 3 - failedAttempts;

                    if (failedAttempts >= 3) {
                        int opt = JOptionPane.showConfirmDialog(LoginScreen.this,
                            "Invalid credentials.\nYou have reached 3 failed attempts.\n\nGo to Reset Password?",
                            "Too Many Attempts", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        if (opt == JOptionPane.YES_OPTION) {
                            forgotUsernameField.setText(username);
                            cardLayout.show(mainCardPanel, "FORGOT");
                        }
                    } else {
                        error("Invalid username or password.\nAttempts remaining: " + remaining);
                    }
                }
            } catch (SQLException ex) { error("Database error: " + ex.getMessage()); }
        }
    }

    // =========================================================================
    //  UI HELPERS
    // =========================================================================

    /** Rounded blue icon badge at top of right panel. */
    private JLabel makeIconBadge() {
        JLabel badge = new JLabel("\u2192") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BTN_PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 22));
        badge.setForeground(WHITE);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setPreferredSize(new Dimension(54, 54));
        badge.setMaximumSize(new Dimension(54, 54));
        badge.setOpaque(false);
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrap.setOpaque(false);
        wrap.add(badge);
        // Return wrapped inside a label-like component
        JLabel outer = new JLabel() {
            @Override public Dimension getPreferredSize() { return new Dimension(54, 64); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BTN_PRIMARY);
                g2.fillRoundRect(0, 0, 54, 54, 16, 16);
                g2.setColor(WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                FontMetrics fm = g2.getFontMetrics();
                String arrow = "\u2192";
                g2.drawString(arrow, (54 - fm.stringWidth(arrow)) / 2,
                    (54 + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        outer.setOpaque(false);
        return outer;
    }

    /** Bold field label. */
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_DARK);
        return l;
    }

    /** Styled text or password field. */
    private JTextField makeTextField(String placeholder, boolean isPassword) {
        JTextField f = isPassword ? new JPasswordField() : new JTextField();
        f.setFont(FONT_FIELD);
        f.setForeground(TEXT_DARK);
        f.setBackground(FIELD_BG);
        f.setCaretColor(BTN_PRIMARY);
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1),
            new EmptyBorder(10, 14, 10, 14)
        ));
        f.setPreferredSize(new Dimension(0, 46));

        // Focus highlight
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(FIELD_FOCUS, 2),
                    new EmptyBorder(9, 13, 9, 13)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(FIELD_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
            }
        });
        return f;
    }

    /** Wraps a text field with a leading icon label. */
    private JPanel wrapWithIcon(JTextField field, String iconText) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FIELD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1),
            new EmptyBorder(0, 0, 0, 0)
        ));
        field.setBorder(new EmptyBorder(10, 8, 10, 14));
        field.setBackground(FIELD_BG);

        JLabel icon = new JLabel(iconText);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
        icon.setForeground(TEXT_MUTED);
        icon.setBorder(new EmptyBorder(0, 12, 0, 4));
        icon.setBackground(FIELD_BG);
        icon.setOpaque(true);

        p.add(icon,  BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(0, 46));
        return p;
    }

    /** Wraps a password field with a leading lock icon + show/hide toggle. */
    private JPanel wrapPasswordField(JPasswordField pf) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FIELD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1),
            new EmptyBorder(0, 0, 0, 0)
        ));
        pf.setBorder(new EmptyBorder(10, 8, 10, 8));
        pf.setBackground(FIELD_BG);

        JLabel lockIcon = new JLabel("\uD83D\uDD12");   // 🔒
        lockIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
        lockIcon.setForeground(TEXT_MUTED);
        lockIcon.setBorder(new EmptyBorder(0, 12, 0, 4));
        lockIcon.setBackground(FIELD_BG);
        lockIcon.setOpaque(true);

        JButton toggle = new JButton("\uD83D\uDC41");   // 👁
        toggle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        toggle.setForeground(TEXT_MUTED);
        toggle.setBackground(FIELD_BG);
        toggle.setBorder(new EmptyBorder(0, 6, 0, 12));
        toggle.setFocusPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.addActionListener(e -> {
            if (pf.getEchoChar() == '\u2022' || pf.getEchoChar() == (char) 0) {
                pf.setEchoChar((char) 0);
            } else {
                pf.setEchoChar('\u2022');
            }
        });

        p.add(lockIcon, BorderLayout.WEST);
        p.add(pf,       BorderLayout.CENTER);
        p.add(toggle,   BorderLayout.EAST);
        p.setPreferredSize(new Dimension(0, 46));
        return p;
    }

    /** Filled primary button. */
    private JButton primaryBtn(String text) {
        JButton b = new JButton(text) {
            private boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hov = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hov ? BTN_PRIMARY_H : BTN_PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BTN);
        b.setForeground(WHITE);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(0, 48));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Outline secondary button. */
    private JButton outlineBtn(String text) {
        JButton b = new JButton(text) {
            private boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hov = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hov ? BTN_OUTLINE_H : BTN_OUTLINE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(FIELD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BTN);
        b.setForeground(TEXT_DARK);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(0, 48));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Link-style button. */
    private JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setForeground(TEXT_LINK);
        b.setBackground(WHITE);
        b.setBorder(new EmptyBorder(0, 0, 0, 0));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** "─── or ───" divider panel. */
    private JPanel orDivider() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(WHITE);
        JSeparator l = new JSeparator();
        JSeparator r = new JSeparator();
        l.setForeground(FIELD_BORDER);
        r.setForeground(FIELD_BORDER);
        JLabel or = new JLabel("or");
        or.setFont(FONT_SMALL);
        or.setForeground(TEXT_MUTED);
        or.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(l,  BorderLayout.WEST);
        p.add(or, BorderLayout.CENTER);
        p.add(r,  BorderLayout.EAST);
        return p;
    }

    // ── Main ──────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            if (DatabaseConnection.getConnection() != null) {
                new LoginScreen().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Failed to connect to database.\nPlease ensure XAMPP/MySQL is running.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}