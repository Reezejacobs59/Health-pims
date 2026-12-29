package com.healthfirst.ui.panels;

import com.healthfirst.util.DBConnection;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/** Admin > Reports: Sales report, Item-wise report, Low-stock report, Expiry report. */
public class ReportsPanel extends JPanel {

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BUTTON);
        tabs.addTab("Sales Report", buildSalesReport());
        tabs.addTab("Item-Wise Report", buildItemWiseReport());
        tabs.addTab("Low Stock Report", buildLowStockReport());
        tabs.addTab("Expiry Report", buildExpiryReport());
        add(tabs, BorderLayout.CENTER);
    }

    // ---------- 1. Sales report: one row per completed sale ----------
    private JComponent buildSalesReport() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Sale ID", "Date", "Cashier", "Total (R)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        String sql = "SELECT s.sale_id, s.sale_date, u.full_name, s.total_amount " +
                "FROM sales s JOIN users u ON s.user_id = u.user_id ORDER BY s.sale_date DESC";
        fill(model, sql, rs -> new Object[]{rs.getInt("sale_id"), rs.getTimestamp("sale_date"),
                rs.getString("full_name"), rs.getBigDecimal("total_amount")});
        return wrapWithTotals(model, "Every completed sale, most recent first.");
    }

    // ---------- 2. Item-wise report: quantity & revenue per medicine ----------
    private JComponent buildItemWiseReport() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Medicine", "Units Sold", "Revenue (R)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        String sql = "SELECT m.name, SUM(si.quantity_sold) AS units, " +
                "SUM(si.quantity_sold * si.price_at_sale) AS revenue " +
                "FROM sale_items si JOIN medicines m ON si.medicine_id = m.medicine_id " +
                "GROUP BY m.medicine_id, m.name ORDER BY units DESC";
        fill(model, sql, rs -> new Object[]{rs.getString("name"), rs.getInt("units"), rs.getBigDecimal("revenue")});
        return wrapWithTotals(model, "Best (and worst) selling medicines, by units sold.");
    }

    // ---------- 3. Low stock report: quantity at/below reorder level ----------
    private JComponent buildLowStockReport() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Medicine", "In Stock", "Reorder Level", "Supplier"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        String sql = "SELECT m.name, m.quantity_in_stock, m.reorder_level, s.name AS supplier_name " +
                "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id " +
                "WHERE m.quantity_in_stock <= m.reorder_level ORDER BY m.quantity_in_stock ASC";
        fill(model, sql, rs -> new Object[]{rs.getString("name"), rs.getInt("quantity_in_stock"),
                rs.getInt("reorder_level"), rs.getString("supplier_name")});
        return wrapWithTotals(model, "Medicines at or below their reorder level - order more soon.");
    }

    // ---------- 4. Expiry report: expiring within the next 30 days ----------
    private JComponent buildExpiryReport() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Medicine", "Expiry Date", "Days Left", "In Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // BETWEEN CURDATE() ... excludes medicines that have already expired,
        // so this only shows what's expiring in the NEXT 30 days, not the past.
        String sql = "SELECT name, expiry_date, quantity_in_stock, " +
                "DATEDIFF(expiry_date, CURDATE()) AS days_left FROM medicines " +
                "WHERE expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                "ORDER BY expiry_date ASC";
        fill(model, sql, rs -> new Object[]{rs.getString("name"), rs.getDate("expiry_date"),
                rs.getInt("days_left"), rs.getInt("quantity_in_stock")});
        return wrapWithTotals(model, "Medicines expiring within the next 30 days.");
    }

    private interface RowMapper { Object[] map(ResultSet rs) throws SQLException; }

    private void fill(DefaultTableModel model, String sql, RowMapper mapper) {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) model.addRow(mapper.map(rs));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private JComponent wrapWithTotals(DefaultTableModel model, String caption) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel captionLbl = Theme.label(caption);
        JTable table = new JTable(model);
        Theme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        Theme.styleScroll(sp);

        JButton refresh = Theme.outlineButton("Refresh");
        refresh.addActionListener(e -> {
            Container parent = panel.getParent();
            if (parent instanceof JTabbedPane tp) {
                int idx = tp.indexOfComponent(panel);
                String title = tp.getTitleAt(idx);
                tp.setComponentAt(idx, rebuild(title));
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(captionLbl, BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JComponent rebuild(String title) {
        return switch (title) {
            case "Sales Report" -> buildSalesReport();
            case "Item-Wise Report" -> buildItemWiseReport();
            case "Low Stock Report" -> buildLowStockReport();
            case "Expiry Report" -> buildExpiryReport();
            default -> new JPanel();
        };
    }
}
