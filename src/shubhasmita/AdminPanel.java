package shubhasmita;

import java.awt.*;
import javax.swing.*;
import shreyali.Destination;
import shreyali.PackageManager;
import shreyali.TravelPackage;
import siddhi.Booking;
import siddhi.BookingManager;
import siddhi.CustomerPanel;

/**
 * The admin section of TripNest. The admin logs in, then can:
 * - add and remove destinations
 * - add packages, update their price, and remove them
 * - see all bookings, change a booking's status and view its bill
 * - see a summary of bookings and revenue
 *
 * Concepts: Swing (tabs, lists, forms), event handling, object interaction
 * (calls Shreyali's PackageManager and Siddhi's BookingManager), ArrayList,
 * and exception handling (bad input shows a message instead of crashing).
 */
public class AdminPanel extends JPanel {

    private final Admin admin = new Admin("admin", "admin123");
    private final PackageManager packageManager;
    private final BookingManager bookingManager;
    private final CardLayout cardLayout = new CardLayout();

    // Lists shown in the tabs
    private final DefaultListModel<Destination> destinationModel = new DefaultListModel<>();
    private final DefaultListModel<TravelPackage> packageModel = new DefaultListModel<>();
    private final DefaultListModel<Booking> bookingModel = new DefaultListModel<>();
    private final JList<Destination> destinationList = new JList<>(destinationModel);
    private final JList<TravelPackage> packageList = new JList<>(packageModel);
    private final JList<Booking> bookingList = new JList<>(bookingModel);
    private final JComboBox<Destination> packageDestinationBox = new JComboBox<>();

    // Summary tab
    private final JLabel totalBookingsLabel = new JLabel();
    private final JLabel confirmedLabel = new JLabel();
    private final JLabel completedLabel = new JLabel();
    private final JLabel cancelledLabel = new JLabel();
    private final JLabel revenueLabel = new JLabel();
    private final JLabel destinationCountLabel = new JLabel();
    private final JLabel packageCountLabel = new JLabel();

    public AdminPanel() {
        this(new PackageManager(), new BookingManager());
    }

    public AdminPanel(PackageManager packageManager, BookingManager bookingManager) {
        this.packageManager = packageManager;
        this.bookingManager = bookingManager;
        setLayout(cardLayout);
        add(createLoginPanel(), "login");
        add(createDashboard(), "dashboard");
        cardLayout.show(this, "login");
    }

    // ------------------------------------------------------------------
    // Login
    // ------------------------------------------------------------------

    private JPanel createLoginPanel() {
        JTextField usernameField = new JTextField(16);
        JPasswordField passwordField = new JPasswordField(16);
        JButton loginButton = CustomerPanel.createButton("Log in", true, CustomerPanel.ICON_NEXT);

        JLabel title = new JLabel("Admin login");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel hint = new JLabel("Only travel agency staff can use this section.");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        panel.add(title, c);
        c.gridy = 1;
        panel.add(hint, c);

        c.gridwidth = 1;
        c.gridy = 2;
        panel.add(new JLabel("Username"), c);
        c.gridx = 1;
        panel.add(usernameField, c);

        c.gridx = 0;
        c.gridy = 3;
        panel.add(new JLabel("Password"), c);
        c.gridx = 1;
        panel.add(passwordField, c);

        c.gridy = 4;
        c.anchor = GridBagConstraints.EAST;
        panel.add(loginButton, c);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            if (admin.validateLogin(username, password)) {
                passwordField.setText("");
                refreshAll();
                cardLayout.show(this, "dashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        });
        passwordField.addActionListener(e -> loginButton.doClick());   // Enter also logs in
        return panel;
    }

    // ------------------------------------------------------------------
    // Dashboard with four tabs
    // ------------------------------------------------------------------

    private JPanel createDashboard() {
        JLabel title = new JLabel("Admin dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JButton logoutButton = CustomerPanel.createButton("Log out", false, CustomerPanel.ICON_LOGOUT);
        logoutButton.addActionListener(e -> cardLayout.show(this, "login"));

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(logoutButton, BorderLayout.EAST);

        Color iconColour = CustomerPanel.DARK;
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD));
        tabs.addTab(" Destinations ", CustomerPanel.icon(CustomerPanel.ICON_PIN, 16, iconColour),
                createDestinationsTab());
        tabs.addTab(" Packages ", CustomerPanel.icon(CustomerPanel.ICON_PLANE, 16, iconColour),
                createPackagesTab());
        tabs.addTab(" Bookings ", CustomerPanel.icon(CustomerPanel.ICON_LIST, 16, iconColour),
                createBookingsTab());
        tabs.addTab(" Summary ", CustomerPanel.icon(CustomerPanel.ICON_PAY, 16, iconColour),
                createSummaryTab());
        tabs.addChangeListener(e -> refreshAll());   // fresh data every time a tab is opened

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.add(top, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDestinationsTab() {
        JTextField nameField = new JTextField();
        JTextField locationField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField descriptionField = new JTextField();
        JButton addButton = CustomerPanel.createButton("Add destination", true, CustomerPanel.ICON_ADD);
        JButton removeButton = CustomerPanel.createButton("Remove selected", false, CustomerPanel.ICON_CANCEL);

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Location"));
        form.add(locationField);
        form.add(new JLabel("Category"));
        form.add(categoryField);
        form.add(new JLabel("Description"));
        form.add(descriptionField);
        form.add(new JLabel());
        form.add(new JLabel());
        form.add(addButton);
        form.add(removeButton);

        addButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Please enter a destination name.");
                }
                Destination destination = new Destination(name, locationField.getText().trim(),
                        descriptionField.getText().trim(), categoryField.getText().trim(),
                        "resources/" + name.toLowerCase() + ".jpg");
                packageManager.addDestination(destination);
                nameField.setText("");
                locationField.setText("");
                categoryField.setText("");
                descriptionField.setText("");
                refreshAll();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        removeButton.addActionListener(e -> {
            Destination selected = destinationList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a destination first.");
                return;
            }
            int answer = JOptionPane.showConfirmDialog(this,
                    "Remove " + selected.getName() + " and all its packages?", "Remove destination",
                    JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                packageManager.removeDestination(selected.getName());
                refreshAll();
            }
        });

        return createTab(destinationList, form);
    }

    private JPanel createPackagesTab() {
        JComboBox<String> typeBox = new JComboBox<>(new String[] {"Budget", "Standard", "Luxury"});
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField daysField = new JTextField();
        JTextField includesField = new JTextField();
        JButton addButton = CustomerPanel.createButton("Add package", true, CustomerPanel.ICON_ADD);
        JButton updateButton = CustomerPanel.createButton("Update selected", false);
        JButton removeButton = CustomerPanel.createButton("Remove selected", false, CustomerPanel.ICON_CANCEL);

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.add(new JLabel("Type"));
        form.add(typeBox);
        form.add(new JLabel("Destination"));
        form.add(packageDestinationBox);
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Base price (₹)"));
        form.add(priceField);
        form.add(new JLabel("Days"));
        form.add(daysField);
        form.add(new JLabel("Includes"));
        form.add(includesField);
        form.add(new JLabel());
        form.add(addButton);
        form.add(updateButton);
        form.add(removeButton);

        JLabel note = new JLabel("Standard packages add 25% to the base price, Luxury packages add 50%.");

        // Clicking a package fills the form, so it is easy to update
        packageList.addListSelectionListener(e -> {
            TravelPackage selected = packageList.getSelectedValue();
            if (selected != null) {
                typeBox.setSelectedItem(selected.getType());
                packageDestinationBox.setSelectedItem(selected.getDestination());
                nameField.setText(selected.getName());
                priceField.setText(String.valueOf(selected.getBasePrice()));
                daysField.setText(String.valueOf(selected.getDays()));
                includesField.setText(selected.getInclusions());
            }
        });

        addButton.addActionListener(e -> {
            try {
                Destination destination = (Destination) packageDestinationBox.getSelectedItem();
                double basePrice = Double.parseDouble(priceField.getText().trim());
                int days = Integer.parseInt(daysField.getText().trim());
                if (nameField.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Please enter a package name.");
                }
                packageManager.addPackage((String) typeBox.getSelectedItem(), nameField.getText().trim(),
                        destination, basePrice, days, includesField.getText().trim());
                refreshAll();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price and days must be numbers.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        updateButton.addActionListener(e -> {
            TravelPackage selected = packageList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a package first.");
                return;
            }
            try {
                selected.setPrice(Double.parseDouble(priceField.getText().trim()));
                selected.setDays(Integer.parseInt(daysField.getText().trim()));
                selected.setInclusions(includesField.getText().trim());
                packageManager.updatePackage(selected);
                refreshAll();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price and days must be numbers.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        removeButton.addActionListener(e -> {
            TravelPackage selected = packageList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a package first.");
                return;
            }
            packageManager.removePackage(selected.getName(), selected.getDestination().getName());
            refreshAll();
        });

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.add(note, BorderLayout.NORTH);
        bottom.add(form, BorderLayout.CENTER);
        return createTab(packageList, bottom);
    }

    private JPanel createBookingsTab() {
        JComboBox<Booking.Status> statusBox = new JComboBox<>(Booking.Status.values());
        JButton updateButton = CustomerPanel.createButton("Update status", true);
        JButton billButton = CustomerPanel.createButton("View bill", false, CustomerPanel.ICON_BILL);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        form.add(new JLabel("New status"));
        form.add(statusBox);
        form.add(updateButton);
        form.add(billButton);

        updateButton.addActionListener(e -> {
            Booking selected = bookingList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a booking first.");
                return;
            }
            try {
                bookingManager.updateStatus(selected.getBookingId(), (Booking.Status) statusBox.getSelectedItem());
                refreshAll();
            } catch (BookingManager.BookingException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        billButton.addActionListener(e -> {
            Booking selected = bookingList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a booking first.");
                return;
            }
            JTextArea bill = new JTextArea(selected.getBillText());
            bill.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            bill.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(bill), "Bill " + selected.getBookingId(),
                    JOptionPane.PLAIN_MESSAGE);
        });

        return createTab(bookingList, form);
    }

    private JPanel createSummaryTab() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 12));
        addSummaryRow(grid, "Total bookings", totalBookingsLabel);
        addSummaryRow(grid, "Confirmed", confirmedLabel);
        addSummaryRow(grid, "Completed", completedLabel);
        addSummaryRow(grid, "Cancelled", cancelledLabel);
        addSummaryRow(grid, "Total revenue (not counting cancelled)", revenueLabel);
        addSummaryRow(grid, "Destinations", destinationCountLabel);
        addSummaryRow(grid, "Packages", packageCountLabel);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(grid, BorderLayout.NORTH);
        return panel;
    }

    private void addSummaryRow(JPanel grid, String title, JLabel value) {
        value.setFont(value.getFont().deriveFont(Font.BOLD, 16f));
        grid.add(new JLabel(title));
        grid.add(value);
    }

    /** A tab with a list at the top and a form underneath. */
    private JPanel createTab(JList<?> list, JComponent form) {
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(28);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ------------------------------------------------------------------
    // Loading fresh data into the lists and the summary
    // ------------------------------------------------------------------

    private void refreshAll() {
        destinationModel.clear();
        packageDestinationBox.removeAllItems();
        for (Destination destination : packageManager.getDestinations()) {
            destinationModel.addElement(destination);
            packageDestinationBox.addItem(destination);
        }

        packageModel.clear();
        for (TravelPackage travelPackage : packageManager.getPackages()) {
            packageModel.addElement(travelPackage);
        }

        bookingModel.clear();
        for (Booking booking : bookingManager.getAllBookings()) {
            bookingModel.addElement(booking);
        }

        totalBookingsLabel.setText(String.valueOf(bookingManager.getAllBookings().size()));
        confirmedLabel.setText(String.valueOf(bookingManager.countBookings(Booking.Status.CONFIRMED)));
        completedLabel.setText(String.valueOf(bookingManager.countBookings(Booking.Status.COMPLETED)));
        cancelledLabel.setText(String.valueOf(bookingManager.countBookings(Booking.Status.CANCELLED)));
        revenueLabel.setText(Booking.rupees(bookingManager.getTotalRevenue()));
        destinationCountLabel.setText(String.valueOf(packageManager.getDestinations().size()));
        packageCountLabel.setText(String.valueOf(packageManager.getPackages().size()));
    }
}
