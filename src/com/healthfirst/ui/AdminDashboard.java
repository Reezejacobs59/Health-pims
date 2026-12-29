package com.healthfirst.ui;

import com.healthfirst.ui.panels.MedicinePanel;
import com.healthfirst.ui.panels.ReportsPanel;
import com.healthfirst.ui.panels.SupplierPanel;
import com.healthfirst.ui.panels.UserPanel;
import com.healthfirst.util.Session;
import com.healthfirst.util.Theme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        super("HealthFirst PIMS - Administrator Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_PANEL);
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("HEALTHFIRST  |  Admin Dashboard");
        title.setForeground(Theme.GOLD);
        title.setFont(new Font("Serif", Font.BOLD, 20));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        JLabel who = new JLabel("Signed in as " + Session.getFullName() + " (Admin)");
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

        tabs.addTab("Manage Medicines", new MedicinePanel());
        tabs.addTab("Manage Suppliers", new SupplierPanel());
        tabs.addTab("Manage Users", new UserPanel());
        tabs.addTab("Reports", new ReportsPanel());
        return tabs;
    }

    private void logout() {
        Session.end();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
