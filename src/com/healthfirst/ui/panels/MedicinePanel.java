package com.healthfirst.ui.panels;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Admin > Manage Medicines: full CRUD over the `medicines` table. */
public class MedicinePanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Company", "Type", "Price", "Qty", "Reorder", "Expiry", "Supplier"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField nameField = Theme.textField();
    private final JTextField companyField = Theme.textField();
    private final JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"Tablet", "Capsule", "Syrup", "Injection", "Cream"});
    private final JTextField priceField = Theme.textField();
    private final JTextField qtyField = Theme.textField();
    private final JTextField reorderField = Theme.textField();
    private final JTextField expiryField = Theme.textField(); // yyyy-MM-dd
    private final JComboBox<String> supplierBox = new JComboBox<>();
    private final Map<String, Integer> supplierIdByLabel = new LinkedHashMap<>();

    private Integer editingId = null;

    public MedicinePanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildFormCard(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        loadSuppliers();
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
        addField(card, c, row++, "Name", nameField);
        addField(card, c, row++, "Company", companyField);

        c.gridx = 0; c.gridy = row; card.add(Theme.label("Type"), c);
        c.gridx = 1; c.gridy = row++; typeBox.setFont(Theme.FONT_LABEL); card.add(typeBox, c);

        addField(card, c, row++, "Price (R)", priceField);
        addField(card, c, row++, "Quantity in Stock", qtyField);
        addField(card, c, row++, "Reorder Level", reorderField);
        addField(card, c, row++, "Expiry Date (yyyy-mm-dd)", expiryField);

        c.gridx = 0; c.gridy = row; card.add(Theme.label("Supplier"), c);
        c.gridx = 1; c.gridy = row++; supplierBox.setFont(Theme.FONT_LABEL); card.add(supplierBox, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton addBtn = Theme.goldButton("Save Medicine");
        JButton clearBtn = Theme.outlineButton("Clear");
        JButton deleteBtn = Theme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> saveMedicine());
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
        field.setPreferredSize(new Dimension(220, 32));
        card.add(field, c);
    }

    private JComponent buildTableCard() {
        Theme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        Theme.styleScroll(sp);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        JLabel heading = new JLabel("Medicine Inventory");
        heading.setForeground(Theme.CREAM);
        heading.setFont(Theme.FONT_HEADING);
        heading.setBorder(new EmptyBorder(0, 0, 8, 0));
        wrap.add(heading, BorderLayout.NORTH);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    private void loadSuppliers() {
        supplierBox.removeAllItems();
        supplierIdByLabel.clear();
        String sql = "SELECT supplier_id, name FROM suppliers ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String label = rs.getString("name");
                supplierIdByLabel.put(label, rs.getInt("supplier_id"));
                supplierBox.addItem(label);
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        String sql = "SELECT m.medicine_id, m.name, m.company, m.medicine_type, m.price, " +
                "m.quantity_in_stock, m.reorder_level, m.expiry_date, s.name AS supplier_name " +
                "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id ORDER BY m.medicine_id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("medicine_id"), rs.getString("name"), rs.getString("company"),
                        rs.getString("medicine_type"), rs.getBigDecimal("price"),
                        rs.getInt("quantity_in_stock"), rs.getInt("reorder_level"),
                        rs.getDate("expiry_date"), rs.getString("supplier_name")
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        editingId = (Integer) model.getValueAt(row, 0);
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        companyField.setText(String.valueOf(model.getValueAt(row, 2)));
        typeBox.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
        priceField.setText(String.valueOf(model.getValueAt(row, 4)));
        qtyField.setText(String.valueOf(model.getValueAt(row, 5)));
        reorderField.setText(String.valueOf(model.getValueAt(row, 6)));
        expiryField.setText(String.valueOf(model.getValueAt(row, 7)));
        Object supplierName = model.getValueAt(row, 8);
        if (supplierName != null) supplierBox.setSelectedItem(supplierName.toString());
    }

    private void saveMedicine() {
        try {
            String name = nameField.getText().trim();
            String company = companyField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            int reorder = Integer.parseInt(reorderField.getText().trim());
            Date expiry = Date.valueOf(expiryField.getText().trim());
            String supplierLabel = (String) supplierBox.getSelectedItem();

            if (name.isEmpty() || supplierLabel == null) {
                JOptionPane.showMessageDialog(this, "Name and Supplier are required.");
                return;
            }
            Integer supplierId = supplierIdByLabel.get(supplierLabel);

            Connection conn = DBConnection.getConnection();
            if (editingId == null) {
                String sql = "INSERT INTO medicines (name, company, medicine_type, price, " +
                        "quantity_in_stock, reorder_level, expiry_date, supplier_id) VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, company);
                    ps.setString(3, type);
                    ps.setBigDecimal(4, price);
                    ps.setInt(5, qty);
                    ps.setInt(6, reorder);
                    ps.setDate(7, expiry);
                    ps.setInt(8, supplierId);
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE medicines SET name=?, company=?, medicine_type=?, price=?, " +
                        "quantity_in_stock=?, reorder_level=?, expiry_date=?, supplier_id=? WHERE medicine_id=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, company);
                    ps.setString(3, type);
                    ps.setBigDecimal(4, price);
                    ps.setInt(5, qty);
                    ps.setInt(6, reorder);
                    ps.setDate(7, expiry);
                    ps.setInt(8, supplierId);
                    ps.setInt(9, editingId);
                    ps.executeUpdate();
                }
            }
            clearForm();
            refreshTable();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Price, Quantity and Reorder Level must be numbers.");
        } catch (IllegalArgumentException dateEx) {
            JOptionPane.showMessageDialog(this, "Expiry date must be in yyyy-mm-dd format.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a medicine to delete first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this medicine?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM medicines WHERE medicine_id=?")) {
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
        companyField.setText("");
        typeBox.setSelectedIndex(0);
        priceField.setText("");
        qtyField.setText("");
        reorderField.setText("");
        expiryField.setText("");
        table.clearSelection();
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
