package shubhasmita;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Method;
import java.util.Collection;

public class AdminPanel extends JPanel {
    private final Admin admin = new Admin("admin", "admin123");
    private final Object packageManager;
    private final Object bookingManager;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    public AdminPanel() {
        this(null, null);
    }

    public AdminPanel(Object packageManager, Object bookingManager) {
        this.packageManager = packageManager;
        this.bookingManager = bookingManager;
        setLayout(new BorderLayout());
        add(cards, BorderLayout.CENTER);
        cards.add(createLoginPanel(), "login");
        cards.add(createDashboard(), "dashboard");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");

        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(new JLabel(""));
        form.add(loginButton);
        panel.add(form);

        loginButton.addActionListener(e -> {
            if (admin.validateLogin(usernameField.getText(), new String(passwordField.getPassword()))) {
                cardLayout.show(cards, "dashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        });
        return panel;
    }

    private JPanel createDashboard() {
        JTabbedPane tabs = new JTabbedPane();

        JPanel packagePanel = new JPanel(new BorderLayout());
        JTextArea packageList = new JTextArea();
        packageList.setEditable(false);
        JTextField packageName = new JTextField();
        JTextField destinationName = new JTextField();
        JTextField packagePrice = new JTextField();
        JTextField packageDays = new JTextField();
        JComboBox<String> packageType = new JComboBox<>(new String[]{"Budget", "Standard", "Luxury"});
        JButton addPackage = new JButton("Add");
        JButton removePackage = new JButton("Remove");

        JPanel packageForm = new JPanel(new GridLayout(3, 4, 6, 6));
        packageForm.add(new JLabel("Type"));
        packageForm.add(packageType);
        packageForm.add(new JLabel("Name"));
        packageForm.add(packageName);
        packageForm.add(new JLabel("Destination"));
        packageForm.add(destinationName);
        packageForm.add(new JLabel("Price"));
        packageForm.add(packagePrice);
        packageForm.add(new JLabel("Days"));
        packageForm.add(packageDays);
        packageForm.add(addPackage);
        packageForm.add(removePackage);

        packagePanel.add(new JScrollPane(packageList), BorderLayout.CENTER);
        packagePanel.add(packageForm, BorderLayout.SOUTH);

        Runnable refreshPackages = () -> {
            packageList.setText("");
            Object result = invoke(packageManager, "getPackages");
            if (result instanceof Collection<?> items) {
                for (Object item : items) packageList.append(item.toString() + "\n");
            }
        };
        refreshPackages.run();

        addPackage.addActionListener(e -> {
            try {
                invoke(packageManager, "addPackage",
                        new Object[]{
                                packageType.getSelectedItem().toString(),
                                packageName.getText(),
                                destinationName.getText(),
                                Double.parseDouble(packagePrice.getText()),
                                Integer.parseInt(packageDays.getText()),
                                "Hotel and transport"
                        });
                refreshPackages.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Enter valid package details.");
            }
        });
        removePackage.addActionListener(e -> {
            invoke(packageManager, "removePackage", new Object[]{packageName.getText()});
            refreshPackages.run();
        });

        JPanel bookingPanel = new JPanel(new BorderLayout());
        JTextArea bookingList = new JTextArea();
        bookingList.setEditable(false);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"CONFIRMED", "COMPLETED", "CANCELLED"});
        JTextField bookingId = new JTextField();
        JButton updateStatus = new JButton("Update status");

        JPanel bookingForm = new JPanel(new GridLayout(1, 4, 6, 6));
        bookingForm.add(new JLabel("Booking ID"));
        bookingForm.add(bookingId);
        bookingForm.add(statusBox);
        bookingForm.add(updateStatus);
        bookingPanel.add(new JScrollPane(bookingList), BorderLayout.CENTER);
        bookingPanel.add(bookingForm, BorderLayout.SOUTH);

        Runnable refreshBookings = () -> {
            bookingList.setText("");
            Object result = invoke(bookingManager, "getAllBookings");
            if (result instanceof Collection<?> items) {
                for (Object item : items) bookingList.append(item.toString() + "\n");
            }
        };
        refreshBookings.run();

        updateStatus.addActionListener(e -> {
            invoke(bookingManager, "updateBookingStatus",
                    new Object[]{bookingId.getText(), statusBox.getSelectedItem().toString()});
            refreshBookings.run();
        });

        JPanel summaryPanel = new JPanel(new GridLayout(2, 1));
        JLabel bookingCount = new JLabel();
        JLabel revenue = new JLabel();
        JButton refreshSummary = new JButton("Refresh summary");
        JPanel labels = new JPanel(new GridLayout(2, 1));
        labels.add(bookingCount);
        labels.add(revenue);
        summaryPanel.add(labels);
        summaryPanel.add(refreshSummary);

        Runnable refreshSummaryData = () -> {
            Object allBookings = invoke(bookingManager, "getAllBookings");
            int count = allBookings instanceof Collection<?> items ? items.size() : 0;
            Object total = invoke(bookingManager, "getTotalRevenue");
            bookingCount.setText("Total bookings: " + count);
            revenue.setText("Total revenue: Rs " + (total == null ? "0" : total));
        };
        refreshSummaryData.run();
        refreshSummary.addActionListener(e -> refreshSummaryData.run());

        tabs.addTab("Packages", packagePanel);
        tabs.addTab("Bookings", bookingPanel);
        tabs.addTab("Summary", summaryPanel);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private Object invoke(Object target, String methodName, Object[] arguments) {
        if (target == null) return null;
        try {
            for (Method method : target.getClass().getMethods()) {
                if (!method.getName().equals(methodName) || method.getParameterCount() != arguments.length) {
                    continue;
                }
                boolean matches = true;
                Class<?>[] types = method.getParameterTypes();
                for (int i = 0; i < arguments.length; i++) {
                    Object argument = arguments[i];
                    if (argument != null && !isCompatible(types[i], argument)) {
                        matches = false;
                        break;
                    }
                }
                if (matches) return method.invoke(target, arguments);
            }
        } catch (ReflectiveOperationException e) {
            JOptionPane.showMessageDialog(this, "Admin action could not be completed.");
        }
        return null;
    }

    private Object invoke(Object target, String methodName) {
        if (target == null) return null;
        try {
            return target.getClass().getMethod(methodName).invoke(target);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private boolean isCompatible(Class<?> type, Object value) {
        if (!type.isPrimitive()) return type.isInstance(value);
        if (type == int.class) return value instanceof Integer;
        if (type == double.class) return value instanceof Double;
        return false;
    }
}
