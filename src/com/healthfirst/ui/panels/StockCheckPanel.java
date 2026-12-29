package com.healthfirst.ui.panels;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/** Cashier > Stock Check: search-only view; cashiers cannot add/edit medicines here. */
public class StockCheckPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Name", "Company", "Type", "Price (R)", "In Stock", "Expiry"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = Theme.textField();

    public StockCheckPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JLabel heading = new JLabel("Quickly check price and availability - no sale required");
        heading.setForeground(Theme.MUTED);
        heading.setFont(Theme.FONT_SUBTLE);

        searchField.setPreferredSize(new Dimension(320, 34));
        JButton searchBtn = Theme.goldButton("Search");
        searchBtn.addActionListener(e -> search());
        searchField.addActionListener(e -> search());

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        searchRow.add(Theme.label("Medicine name:"));
        searchRow.add(searchField);
        searchRow.add(searchBtn);

        top.add(heading, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        Theme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        Theme.styleScroll(sp);

        add(top, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);

        search(); // show everything initially
    }

    private void search() {
        model.setRowCount(0);
        String term = searchField.getText().trim();
        String sql = "SELECT name, company, medicine_type, price, quantity_in_stock, expiry_date " +
                "FROM medicines WHERE name LIKE ? ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + term + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString("name"), rs.getString("company"),
                            rs.getString("medicine_type"), rs.getBigDecimal("price"),
                            rs.getInt("quantity_in_stock"), rs.getDate("expiry_date")});
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}
