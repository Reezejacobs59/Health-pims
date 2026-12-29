package com.healthfirst.ui;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Session;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** HealthFirst PIMS - Login screen. Authenticates against the `users` table
 *  and redirects to AdminDashboard or CashierDashboard based on role. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = Theme.textField();
    private final JPasswordField passwordField = Theme.passwordField();
    private final JLabel messageLabel = new JLabel(" ");

    public LoginFrame() {
        super("HealthFirst PIMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 560);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_DARK);

        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);
    }

    /** Left-hand dark brand panel, echoing the reference hero design. */
    private JComponent buildBrandPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(0x0C, 0x0C, 0x0C),
                        0, getHeight(), new Color(0x28, 0x22, 0x14)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setPreferredSize(new Dimension(360, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(60, 40, 40, 40));

        JLabel brand = new JLabel("HEALTHFIRST");
        brand.setForeground(Theme.GOLD);
        brand.setFont(new Font("Serif", Font.BOLD, 26));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Pharmacy Inventory Management System");
        sub.setForeground(Theme.MUTED);
        sub.setFont(Theme.FONT_SUBTLE);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(8, 0, 30, 0));

        JLabel tagline = new JLabel("<html><div style='width:220px'>Manage stock, process sales "
                + "and keep your pharmacy running smoothly - all in one place.</div></html>");
        tagline.setForeground(Theme.CREAM);
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(brand);
        panel.add(sub);
        panel.add(Box.createVerticalGlue());
        panel.add(tagline);
        panel.add(Box.createVerticalStrut(20));
        return panel;
    }

    private JComponent buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BG_DARK);

        JPanel card = new JPanel();
        card.setBackground(Theme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(36, 40, 36, 40)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 320));

        JLabel title = new JLabel("Welcome Back");
        title.setForeground(Theme.CREAM);
        title.setFont(Theme.FONT_HEADING);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setForeground(Theme.MUTED);
        subtitle.setFont(Theme.FONT_SUBTLE);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setBorder(new EmptyBorder(2, 0, 24, 0));

        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(500, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(500, 40));

        JLabel userLbl = Theme.label("USERNAME");
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel passLbl = Theme.label("PASSWORD");
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        passLbl.setBorder(new EmptyBorder(14, 0, 4, 0));

        messageLabel.setForeground(Theme.DANGER);
        messageLabel.setFont(Theme.FONT_SUBTLE);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        messageLabel.setBorder(new EmptyBorder(14, 0, 6, 0));

        JButton loginBtn = Theme.goldButton("Login");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(500, 44));
        loginBtn.addActionListener(e -> attemptLogin());

        passwordField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) attemptLogin();
            }
        });

        JLabel hint = new JLabel("Default admin: admin / a1dmin23");
        hint.setForeground(Theme.MUTED);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        hint.setBorder(new EmptyBorder(16, 0, 0, 0));

        card.add(title);
        card.add(subtitle);
        card.add(userLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(usernameField);
        card.add(passLbl);
        card.add(passwordField);
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);
        card.add(hint);

        wrapper.add(card);
        return wrapper;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both username and password.");
            return;
        }

        String sql = "SELECT user_id, username, password, role, full_name FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    if (storedPassword.equals(password)) {
                        Session.start(rs.getInt("user_id"), rs.getString("username"),
                                rs.getString("full_name"), rs.getString("role"));
                        openDashboard(rs.getString("role"));
                        return;
                    }
                }
                messageLabel.setText("Invalid username or password.");
            }
        } catch (SQLException ex) {
            messageLabel.setText("Database error: " + ex.getMessage());
        }
    }

    private void openDashboard(String role) {
        dispose();
        if ("Admin".equalsIgnoreCase(role)) {
            new AdminDashboard().setVisible(true);
        } else {
            new CashierDashboard().setVisible(true);
        }
    }
}
