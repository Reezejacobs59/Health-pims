package com.healthfirst.ui.panels;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/** Admin > Manage Users: create/delete Cashier (and Admin) accounts. */
public class UserPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Username", "Full Name", "Role"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField usernameField = Theme.textField();
    private final JTextField fullNameField = Theme.textField();
    private final JPasswordField passwordField = Theme.passwordField();
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Cashier", "Admin"});

    public UserPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildFormCard(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        refreshTable();
    }

    private JComponent buildFormCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER), new EmptyBorder(16, 18, 16, 18)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(card, c, row++, "Username", usernameField);
        addField(card, c, row++, "Full Name", fullNameField);
        addField(card, c, row++, "Password", passwordField);

        c.gridx = 0; c.gridy = row; card.add(Theme.label("Role"), c);
        c.gridx = 1; c.gridy = row++; roleBox.setFont(Theme.FONT_LABEL); card.add(roleBox, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton addBtn = Theme.goldButton("Create User");
        JButton deleteBtn = Theme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> createUser());
        deleteBtn.addActionListener(e -> deleteSelected());
        buttons.add(addBtn);
        buttons.add(deleteBtn);

        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        card.add(buttons, c);

        return card;
    }

    private void addField(JPanel card, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1;
        card.add(Theme.label(label), c);
        c.gridx = 1; c.gridy = row;
        field.setPreferredSize(new Dimension(220, 32));
        card.add(field, c);
    }

    private JComponent buildTableCard() {
        Theme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        Theme.styleScroll(sp);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        JLabel heading = new JLabel("System Users");
        heading.setForeground(Theme.CREAM);
        heading.setFont(Theme.FONT_HEADING);
        heading.setBorder(new EmptyBorder(0, 0, 8, 0));
        wrap.add(heading, BorderLayout.NORTH);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    private void refreshTable() {
        model.setRowCount(0);
        String sql = "SELECT user_id, username, full_name, role FROM users ORDER BY user_id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("user_id"), rs.getString("username"),
                        rs.getString("full_name"), rs.getString("role")});
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void createUser() {
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }
        String sql = "INSERT INTO users (username, password, role, full_name) VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.setString(4, fullName);
            ps.executeUpdate();
            usernameField.setText("");
            fullNameField.setText("");
            passwordField.setText("");
            refreshTable();
        } catch (SQLIntegrityConstraintViolationException dup) {
            JOptionPane.showMessageDialog(this, "That username already exists.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user to delete first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this user?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            refreshTable();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
