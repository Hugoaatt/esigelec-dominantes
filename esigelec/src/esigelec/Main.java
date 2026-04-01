package esigelec;

import esigelec.ui.auth.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Apparence moderne
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
