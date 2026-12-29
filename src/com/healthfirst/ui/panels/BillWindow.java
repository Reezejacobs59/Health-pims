package com.healthfirst.ui.panels;

import com.healthfirst.util.Session;
import com.healthfirst.util.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Shows a printable/saveable bill for a completed sale. */
public class BillWindow extends JDialog {

    public BillWindow(int saleId, List<CartLine> lines, BigDecimal total) {
        super((Frame) null, "Bill / Receipt #" + saleId, true);
        setSize(420, 560);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_PANEL);
        setLayout(new BorderLayout());

        JTextArea receipt = new JTextArea(buildReceiptText(saleId, lines, total));
        receipt.setEditable(false);
        receipt.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receipt.setBackground(Theme.BG_PANEL);
        receipt.setForeground(Theme.CREAM);
        receipt.setBorder(new EmptyBorder(16, 16, 16, 16));

        JScrollPane sp = new JScrollPane(receipt);
        Theme.styleScroll(sp);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        buttons.setBackground(Theme.BG_PANEL);
        JButton saveBtn = Theme.goldButton("Save Bill (.txt)");
        JButton closeBtn = Theme.outlineButton("Close");
        saveBtn.addActionListener(e -> saveToFile(saleId, receipt.getText()));
        closeBtn.addActionListener(e -> dispose());
        buttons.add(saveBtn);
        buttons.add(closeBtn);

        add(sp, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private String buildReceiptText(int saleId, List<CartLine> lines, BigDecimal total) {
        StringBuilder sb = new StringBuilder();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        sb.append("==========================================\n");
        sb.append("           HEALTHFIRST PHARMACY\n");
        sb.append("==========================================\n");
        sb.append("Bill No : ").append(saleId).append("\n");
        sb.append("Date    : ").append(now).append("\n");
        sb.append("Cashier : ").append(Session.getFullName()).append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-18s %4s %8s %9s%n", "Item", "Qty", "Price", "Total"));
        sb.append("------------------------------------------\n");
        for (CartLine l : lines) {
            sb.append(String.format("%-18s %4d %8.2f %9.2f%n",
                    truncate(l.name, 18), l.quantity, l.price, l.lineTotal()));
        }
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-31s R %9.2f%n", "TOTAL", total));
        sb.append("==========================================\n");
        sb.append("      Thank you for choosing HealthFirst!\n");
        return sb.toString();
    }

    private String truncate(String s, int len) {
        return s.length() <= len ? s : s.substring(0, len - 1) + ".";
    }

    private void saveToFile(int saleId, String text) {
        String fileName = "bill_" + saleId + ".txt";
        try (FileWriter fw = new FileWriter(Paths.get(fileName).toFile())) {
            fw.write(text);
            JOptionPane.showMessageDialog(this, "Bill saved as " + fileName +
                    "\n(in the folder the application was launched from)");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save bill: " + ex.getMessage());
        }
    }
}
