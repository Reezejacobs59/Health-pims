package com.healthfirst.ui.panels;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/** Admin > Manage Suppliers: full CRUD over the `suppliers` table. */
public class SupplierPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Contact Person", "Phone", "Email", "Address"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField nameField = Theme.textField();
    private final JTextField contactField = Theme.textField();
    private final JTextField phoneField = Theme.textField();
    private final JTextField emailField = Theme.textField();
    private final JTextArea addressArea = new JTextArea(3, 20);

    private Integer editingId = null;

    public SupplierPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildFormCard(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        refreshTable();
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) populateFormFromSelection();
        });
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
        addField(card, c, row++, "Supplier Name", nameField);
        addField(card, c, row++, "Contact Person", contactField);
        addField(card, c, row++, "Phone", phoneField);
        addField(card, c, row++, "Email", emailField);

        c.gridx = 0; c.gridy = row; card.add(Theme.label("Address"), c);
        addressArea.setBackground(Theme.BG_PANEL_ALT);
        addressArea.setForeground(Theme.CREAM);
        addressArea.setCaretColor(Theme.GOLD);
        addressArea.setFont(Theme.FONT_LABEL);
        addressArea.setLineWrap(true);
        JScrollPane addrScroll = new JScrollPane(addressArea);
        Theme.styleScroll(addrScroll);
        c.gridx = 1; c.gridy = row++; card.add(addrScroll, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton addBtn = Theme.goldButton("Save Supplier");
        JButton clearBtn = Theme.outlineButton("Clear");
        JButton deleteBtn = Theme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> saveSupplier());
        clearBtn.addActionListener(e -> clearForm());
        deleteBtn.addActionListener(e -> deleteSelected());
        buttons.add(addBtn);
        buttons.add(clearBtn);
        buttons.add(deleteBtn);

        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        card.add(buttons, c);

        return card;
    }

    private void addField(JPanel card, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1;
        card.add(Theme.label(label), c);
        c.gridx = 1; c.gridy = row;
        field.setPreferredSize(new Dimension(260, 32));
        card.add(field, c);
    }

    private JComponent buildTableCard() {
        Theme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        Theme.styleScroll(sp);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        JLabel heading = new JLabel("Suppliers");
        heading.setForeground(Theme.CREAM);
        heading.setFont(Theme.FONT_HEADING);
        heading.setBorder(new EmptyBorder(0, 0, 8, 0));
        wrap.add(heading, BorderLayout.NORTH);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    private void refreshTable() {
        model.setRowCount(0);
        String sql = "SELECT * FROM suppliers ORDER BY supplier_id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("supplier_id"), rs.getString("name"),
                        rs.getString("contact_person"), rs.getString("phone"),
                        rs.getString("email"), rs.getString("address")});
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        editingId = (Integer) model.getValueAt(row, 0);
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        contactField.setText(String.valueOf(model.getValueAt(row, 2)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 3)));
        emailField.setText(String.valueOf(model.getValueAt(row, 4)));
        addressArea.setText(String.valueOf(model.getValueAt(row, 5)));
    }

    private void saveSupplier() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier name is required.");
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            if (editingId == null) {
                String sql = "INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, contactField.getText().trim());
                    ps.setString(3, phoneField.getText().trim());
                    ps.setString(4, emailField.getText().trim());
                    ps.setString(5, addressArea.getText().trim());
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE suppliers SET name=?, contact_person=?, phone=?, email=?, address=? WHERE supplier_id=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, contactField.getText().trim());
                    ps.setString(3, phoneField.getText().trim());
                    ps.setString(4, emailField.getText().trim());
                    ps.setString(5, addressArea.getText().trim());
                    ps.setInt(6, editingId);
                    ps.executeUpdate();
                }
            }
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a supplier to delete first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this supplier?\n" +
                "(Medicines linked to this supplier will need reassigning first.)", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM suppliers WHERE supplier_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void clearForm() {
        editingId = null;
        nameField.setText("");
        contactField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        table.clearSelection();
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
