package com.healthfirst.ui;

import com.healthfirst.ui.panels.POSPanel;
import com.healthfirst.ui.panels.StockCheckPanel;
import com.healthfirst.util.Session;
import com.healthfirst.util.Theme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CashierDashboard extends JFrame {

    public CashierDashboard() {
        super("HealthFirst PIMS - Cashier Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_PANEL);
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("HEALTHFIRST  |  Cashier Dashboard");
        title.setForeground(Theme.GOLD);
        title.setFont(new Font("Serif", Font.BOLD, 20));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        JLabel who = new JLabel("Signed in as " + Session.getFullName() + " (Cashier)");
        who.setForeground(Theme.MUTED);
        who.setFont(Theme.FONT_SUBTLE);
        JButton logout = Theme.outlineButton("Logout");
        logout.addActionListener(e -> logout());
        right.add(who);
        right.add(logout);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BUTTON);
        tabs.setBackground(Theme.BG_DARK);
        tabs.setForeground(Theme.CREAM);
        tabs.setBorder(new EmptyBorder(10, 10, 10, 10));

        tabs.addTab("Point of Sale", new POSPanel());
        tabs.addTab("Stock Check", new StockCheckPanel());
        return tabs;
    }

    private void logout() {
        Session.end();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
