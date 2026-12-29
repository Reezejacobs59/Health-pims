package com.healthfirst.ui.panels;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Session;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Cashier > Point of Sale: search medicines, build a cart, checkout and print a bill. */
public class POSPanel extends JPanel {

    private final DefaultTableModel searchModel = new DefaultTableModel(
            new Object[]{"ID", "Name", "Price (R)", "In Stock"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable searchTable = new JTable(searchModel);

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"Name", "Qty", "Unit Price", "Line Total"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);

    private final List<CartLine> cart = new ArrayList<>();
    private final JTextField searchField = Theme.textField();
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JLabel totalLabel = new JLabel("Total: R 0.00");

    public POSPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildSearchSide(), BorderLayout.CENTER);
        add(buildCartSide(), BorderLayout.EAST);

        search();
    }

    private JComponent buildSearchSide() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        searchField.setPreferredSize(new Dimension(260, 34));
        JButton searchBtn = Theme.goldButton("Search");
        searchBtn.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        top.add(Theme.label("Find medicine:"));
        top.add(searchField);
        top.add(searchBtn);

        Theme.styleTable(searchTable);
        JScrollPane sp = new JScrollPane(searchTable);
        Theme.styleScroll(sp);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addRow.setOpaque(false);
        addRow.add(Theme.label("Quantity:"));
        qtySpinner.setPreferredSize(new Dimension(70, 30));
        addRow.add(qtySpinner);
        JButton addBtn = Theme.goldButton("Add to Cart");
        addBtn.addActionListener(e -> addSelectedToCart());
        addRow.add(addBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        panel.add(addRow, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent buildCartSide() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setPreferredSize(new Dimension(420, 0));
        panel.setOpaque(false);

        JLabel heading = new JLabel("Current Sale (Cart)");
        heading.setForeground(Theme.CREAM);
        heading.setFont(Theme.FONT_HEADING);

        Theme.styleTable(cartTable);
        JScrollPane sp = new JScrollPane(cartTable);
        Theme.styleScroll(sp);

        totalLabel.setForeground(Theme.GOLD);
        totalLabel.setFont(new Font("Serif", Font.BOLD, 20));
        totalLabel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        JButton removeBtn = Theme.outlineButton("Remove Line");
        JButton clearBtn = Theme.dangerButton("Clear Cart");
        removeBtn.addActionListener(e -> removeSelectedLine());
        clearBtn.addActionListener(e -> clearCart());
        buttons.add(removeBtn);
        buttons.add(clearBtn);

        JButton checkoutBtn = Theme.goldButton("Checkout & Generate Bill");
        checkoutBtn.setFont(Theme.FONT_BUTTON.deriveFont(Font.BOLD, 15f));
        checkoutBtn.addActionListener(e -> checkout());

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(totalLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.CENTER);
        south.add(checkoutBtn, BorderLayout.SOUTH);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void search() {
        searchModel.setRowCount(0);
        String term = searchField.getText().trim();
        String sql = "SELECT medicine_id, name, price, quantity_in_stock FROM medicines " +
                "WHERE name LIKE ? AND quantity_in_stock > 0 ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + term + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    searchModel.addRow(new Object[]{rs.getInt("medicine_id"), rs.getString("name"),
                            rs.getBigDecimal("price"), rs.getInt("quantity_in_stock")});
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void addSelectedToCart() {
        int row = searchTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a medicine from the search results first.");
            return;
        }
        int id = (Integer) searchModel.getValueAt(row, 0);
        String name = (String) searchModel.getValueAt(row, 1);
        BigDecimal price = (BigDecimal) searchModel.getValueAt(row, 2);
        int stock = (Integer) searchModel.getValueAt(row, 3);
        int qty = (Integer) qtySpinner.getValue();

        if (qty > stock) {
            JOptionPane.showMessageDialog(this, "Only " + stock + " units available in stock.");
            return;
        }

        for (CartLine line : cart) {
            if (line.medicineId == id) {
                if (line.quantity + qty > stock) {
                    JOptionPane.showMessageDialog(this, "Only " + stock + " units available in stock.");
                    return;
                }
                line.quantity += qty;
                refreshCartTable();
                return;
            }
        }

        CartLine line = new CartLine();
        line.medicineId = id;
        line.name = name;
        line.price = price;
        line.quantity = qty;
        line.availableStock = stock;
        cart.add(line);
        refreshCartTable();
    }

    private void removeSelectedLine() {
        int row = cartTable.getSelectedRow();
        if (row == -1) return;
        cart.remove(row);
        refreshCartTable();
    }

    private void clearCart() {
        cart.clear();
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (CartLine line : cart) {
            cartModel.addRow(new Object[]{line.name, line.quantity, line.price, line.lineTotal()});
            total = total.add(line.lineTotal());
        }
        totalLabel.setText("Total: R " + total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    /** Runs the whole sale as one database transaction: insert sale header,
     *  insert each sale item, and decrement stock - then shows the bill. */
    private void checkout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.");
            return;
        }
        BigDecimal total = cart.stream().map(CartLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int saleId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO sales (total_amount, user_id) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setBigDecimal(1, total);
                ps.setInt(2, Session.getUserId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    saleId = keys.getInt(1);
                }
            }

            try (PreparedStatement itemPs = conn.prepareStatement(
                    "INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale) VALUES (?,?,?,?)");
                 PreparedStatement stockPs = conn.prepareStatement(
                    "UPDATE medicines SET quantity_in_stock = quantity_in_stock - ? WHERE medicine_id = ? AND quantity_in_stock >= ?")) {

                for (CartLine line : cart) {
                    itemPs.setInt(1, saleId);
                    itemPs.setInt(2, line.medicineId);
                    itemPs.setInt(3, line.quantity);
                    itemPs.setBigDecimal(4, line.price);
                    itemPs.addBatch();

                    stockPs.setInt(1, line.quantity);
                    stockPs.setInt(2, line.medicineId);
                    stockPs.setInt(3, line.quantity);
                    int updated = stockPs.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Not enough stock for " + line.name + " anymore. Sale cancelled.");
                    }
                }
                itemPs.executeBatch();
            }

            conn.commit();
            conn.setAutoCommit(true);

            new BillWindow(saleId, new ArrayList<>(cart), total).setVisible(true);
            clearCart();
            search();
        } catch (SQLException ex) {
            try {
                if (conn != null) { conn.rollback(); conn.setAutoCommit(true); }
            } catch (SQLException ignored) {}
            JOptionPane.showMessageDialog(this, "Checkout failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}
