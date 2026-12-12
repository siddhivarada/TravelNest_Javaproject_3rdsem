import shubhasmita.AdminPanel;
import shubhasmita.CustomizationPanel;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("TripNest");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(700, 450);
            window.setLocationRelativeTo(null);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Customize Trip", new CustomizationPanel());
            tabs.addTab("Admin", new AdminPanel());

            window.add(tabs, BorderLayout.CENTER);
            window.setVisible(true);
        });
    }
}