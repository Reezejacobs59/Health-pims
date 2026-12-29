package com.healthfirst;

import com.healthfirst.ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setExtendedState(JFrame.MAXIMIZED_BOTH);
            login.setVisible(true);
        });
    }
}