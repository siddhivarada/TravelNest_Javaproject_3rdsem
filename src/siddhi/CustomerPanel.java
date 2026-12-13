package siddhi;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import shreyali.Destination;
import shreyali.DestinationPanel;
import shreyali.PackageManager;
import shreyali.TravelPackage;
import shubhasmita.TripCustomization;
import siddhi.BookingManager.BookingException;

/**
 * The customer pages of TripNest: log in or register, the dashboard,
 * review and book, the bill and My Bookings.
 *
 * Main.java shows this panel next to the sidebar. When the customer wants
 * another module's page (Shreyali's destinations, Shubhasmita's
 * customization, the admin section), this panel asks Main.java to open it.
 *
 * It also has small helper methods (buttons, icons, cards, the step bar)
 * that the other screens use, so the whole app looks the same.
 *
 * Concepts:
 * - Inheritance: CustomerPanel extends JPanel; small classes override paintComponent.
 * - Interfaces: GlyphIcon implements Icon, FitWidthPanel implements Scrollable.
 * - Event handling: ActionListeners for clicks, MouseAdapters for hover effects.
 * - Objects working together: Customer, Booking, BookingManager, PackageManager.
 * - Multithreading: the payment is simulated on a separate thread.
 */
public class CustomerPanel extends JPanel {

    // Names of the screens inside this panel
    public static final String LOGIN = "login";
    public static final String DASHBOARD = "dashboard";
    public static final String BOOKING = "booking";
    public static final String BILL = "bill";
    public static final String MY_BOOKINGS = "myBookings";

    // Requests this panel sends to Main.java
    public static final String GO_CUSTOMIZE = "customize";
    public static final String GO_ADMIN = "admin";

    // Colours and fonts. Public so the other screens can use the same style.
    public static final Color PRIMARY = new Color(13, 148, 136);
    public static final Color DARK = new Color(17, 94, 89);
    public static final Color LIGHT_TEXT = new Color(204, 251, 241);
    public static final Color HOVER = new Color(240, 253, 250);
    public static final Color PAGE = new Color(241, 245, 249);
    public static final Color BORDER = new Color(203, 213, 225);
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color MUTED = new Color(100, 116, 139);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    // Icons: each one is a character in Windows' built-in "Segoe MDL2 Assets" font
    public static final char ICON_HOME = '\uE80F';
    public static final char ICON_PLANE = '\uE709';
    public static final char ICON_LIST = '\uE8FD';
    public static final char ICON_BILL = '\uE8A5';
    public static final char ICON_LOGOUT = '\uF3B1';
    public static final char ICON_ADMIN = '\uE7EF';
    public static final char ICON_PIN = '\uE707';
    public static final char ICON_PAY = '\uE8C7';
    public static final char ICON_BACK = '\uE72B';
    public static final char ICON_NEXT = '\uE72A';
    public static final char ICON_CANCEL = '\uE711';
    public static final char ICON_CALENDAR = '\uE787';
    public static final char ICON_PEOPLE = '\uE716';
    public static final char ICON_ADD = '\uE710';
    private static final String ICON_FONT = "Segoe MDL2 Assets";
    private static final boolean ICONS_INSTALLED = Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains(ICON_FONT);

    private final BookingManager bookingManager;
    private final PackageManager packageManager;
    private final CardLayout cardLayout = new CardLayout();

    // Main.java sets these so it hears about requests and screen changes
    private Consumer<String> navigationHandler = request -> { };
    private Consumer<Destination> exploreHandler = destination -> { };
    private Consumer<String> screenListener = screen -> { };
    private String currentScreen = LOGIN;

    // Who is logged in, and the trip they are booking
    private Customer currentCustomer;
    private TravelPackage selectedPackage;
    private TripCustomization selectedCustomization;

    // Log in and register
    private final JTabbedPane loginTabs = new JTabbedPane();
    private final JTextField loginEmailField = new JTextField(22);
    private final JPasswordField loginPasswordField = new JPasswordField(22);
    private final JTextField registerNameField = new JTextField(22);
    private final JTextField registerEmailField = new JTextField(22);
    private final JTextField registerPhoneField = new JTextField(22);
    private final JPasswordField registerPasswordField = new JPasswordField(22);

    // Dashboard
    private final JLabel welcomeLabel = createTitle("");
    private final JLabel welcomeSubtitle = createMutedLabel("");
    private final JLabel upcomingValue = createStatValue();
    private final JLabel bookingsValue = createStatValue();
    private final JLabel spentValue = createStatValue();
    private final JPanel nextTripCard = createCard();
    private final JPanel destinationsGrid = new JPanel(new GridLayout(0, 3, 16, 16));

    // Review and book
    private final JLabel tripSummaryLabel = new JLabel();
    private final JTextField leadTravellerField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField travelDateField = new JTextField(18);
    private final JButton confirmButton = createButton("Confirm and pay", true, ICON_PAY);
    private final JButton backFromBookingButton = createButton("Back to customize", false, ICON_BACK);
    private final JProgressBar paymentProgress = new JProgressBar();

    // Bill
    private final JLabel billTitleLabel = createTitle("");
    private final JLabel billSubtitleLabel = createMutedLabel("");
    private final JTextArea billArea = new JTextArea();

    // My Bookings
    private final DefaultTableModel bookingsModel = new DefaultTableModel(
            new String[] {"Booking ID", "Package", "Travel date", "Travellers", "Amount", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the table is only for viewing
        }
    };
    private final JTable bookingsTable = new JTable(bookingsModel);
    private final JComboBox<String> bookingsFilter =
            new JComboBox<>(new String[] {"All bookings", "Upcoming trips", "Past and cancelled"});
    private final JLabel noBookingsLabel = createMutedLabel("");
    private final ArrayList<Booking> shownBookings = new ArrayList<>();

    public CustomerPanel(BookingManager bookingManager, PackageManager packageManager) {
        this.bookingManager = bookingManager;
        this.packageManager = packageManager;
        setLayout(cardLayout);
        setBackground(PAGE);

        add(createLoginScreen(), LOGIN);
        add(createDashboardScreen(), DASHBOARD);
        add(createBookingScreen(), BOOKING);
        add(createBillScreen(), BILL);
        add(createMyBookingsScreen(), MY_BOOKINGS);

        showScreen(LOGIN);
    }

    // ==================================================================
    // Methods Main.java uses
    // ==================================================================

    /** Main.java gets requests like GO_CUSTOMIZE through this. */
    public void setNavigationHandler(Consumer<String> handler) {
        navigationHandler = handler;
    }

    /** Main.java opens the Explore page through this (with a destination to show first, or null). */
    public void setExploreHandler(Consumer<Destination> handler) {
        exploreHandler = handler;
    }

    /** Main.java is told the screen name every time this panel changes screen. */
    public void setScreenListener(Consumer<String> listener) {
        screenListener = listener;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public String getCurrentScreen() {
        return currentScreen;
    }

    /** Shows the dashboard, or the login screen if nobody is logged in. */
    public void showDashboard() {
        if (currentCustomer == null) {
            showScreen(LOGIN);
            return;
        }
        refreshDashboard();
        showScreen(DASHBOARD);
    }

    public void showMyBookings() {
        if (currentCustomer == null) {
            showScreen(LOGIN);
            return;
        }
        refreshBookingsTable();
        showScreen(MY_BOOKINGS);
    }

    /**
     * Opens Review and book. Main.java calls this after the customer has
     * chosen a package (DestinationPanel) and customized it (CustomizationPanel).
     */
    public void startBooking(TravelPackage travelPackage, TripCustomization customization) {
        if (currentCustomer == null) {
            showError("Please log in before booking a trip.");
            showScreen(LOGIN);
            return;
        }
        selectedPackage = travelPackage;
        selectedCustomization = customization;
        leadTravellerField.setText(currentCustomer.getName());
        phoneField.setText(currentCustomer.getPhone());
        travelDateField.setText(LocalDate.now().plusDays(7).toString());
        tripSummaryLabel.setText(buildTripSummary());
        showScreen(BOOKING);
    }

    public void logout() {
        currentCustomer = null;
        selectedPackage = null;
        selectedCustomization = null;
        loginEmailField.setText("");
        loginPasswordField.setText("");
        showScreen(LOGIN);
    }

    // ==================================================================
    // Building the screens
    // ==================================================================

    private JPanel createLoginScreen() {
        // Left half: the TripNest welcome panel
        JLabel logo = new JLabel("TripNest", icon(ICON_PLANE, 40, Color.WHITE), SwingConstants.LEFT);
        logo.setIconTextGap(14);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 44));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("<html><body style='width:330px'>"
                + "Plan, customize and book your holidays in one place.</body></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        tagline.setForeground(LIGHT_TEXT);

        JPanel brandText = createColumn();
        addToColumn(brandText, logo, 10);
        addToColumn(brandText, tagline, 30);
        addToColumn(brandText, createFeature(ICON_PIN, "Explore Goa, Manali, Kerala and more"), 14);
        addToColumn(brandText, createFeature(ICON_PEOPLE, "Choose your hotel, transport and activities"), 14);
        addToColumn(brandText, createFeature(ICON_BILL, "Get your bill instantly and track your trips"), 0);

        JPanel brand = new JPanel(new GridBagLayout());   // GridBagLayout centres its content
        brand.setBackground(DARK);
        brand.add(brandText);

        // Right half: the log in / register card
        loginTabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginTabs.addTab("  Log in  ", createLoginForm());
        loginTabs.addTab("  Create account  ", createRegisterForm());

        JLabel demoHint = new JLabel("<html>Just trying it out? Use the demo account:<br><b>"
                + BookingManager.DEMO_EMAIL + "</b> &nbsp;/&nbsp; <b>" + BookingManager.DEMO_PASSWORD + "</b></html>");
        demoHint.setFont(BODY_FONT);
        demoHint.setForeground(TEXT);
        demoHint.setOpaque(true);
        demoHint.setBackground(HOVER);
        demoHint.setBorder(new CompoundBorder(new LineBorder(LIGHT_TEXT), new EmptyBorder(8, 12, 8, 12)));

        JButton adminButton = createButton("Admin login", false, ICON_ADMIN);
        adminButton.addActionListener(e -> navigationHandler.accept(GO_ADMIN));

        JPanel bottom = createColumn();
        addToColumn(bottom, demoHint, 14);
        addToColumn(bottom, flow(FlowLayout.LEFT, createMutedLabel("Travel agency staff?"), adminButton), 0);

        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 16));
        card.add(createPageTitle("Welcome", "Log in, or create a free account in a few seconds."),
                BorderLayout.NORTH);
        card.add(loginTabs, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        JPanel formSide = new JPanel(new GridBagLayout());
        formSide.setBackground(PAGE);
        formSide.add(card);

        JPanel screen = new JPanel(new GridLayout(1, 2));
        screen.add(brand);
        screen.add(formSide);
        return screen;
    }

    private JPanel createLoginForm() {
        JButton loginButton = createButton("Log in", true, ICON_NEXT);
        loginButton.addActionListener(e -> login());
        loginPasswordField.addActionListener(e -> login());   // pressing Enter also logs in

        JButton newAccountButton = createLinkButton("New here? Create an account");
        newAccountButton.addActionListener(e -> loginTabs.setSelectedIndex(1));

        JPanel form = createForm();
        addFormRow(form, 0, "Email", loginEmailField);
        addFormRow(form, 1, "Password", loginPasswordField);
        addFormButtons(form, 2, newAccountButton, loginButton);
        return form;
    }

    private JPanel createRegisterForm() {
        JButton registerButton = createButton("Create account", true, ICON_ADD);
        registerButton.addActionListener(e -> register());

        JPanel form = createForm();
        addFormRow(form, 0, "Full name", registerNameField);
        addFormRow(form, 1, "Email", registerEmailField);
        addFormRow(form, 2, "Phone", registerPhoneField);
        addFormRow(form, 3, "Password", registerPasswordField);
        addFormButtons(form, 4, registerButton);
        return form;
    }

    private JComponent createDashboardScreen() {
        JButton planButton = createButton("Plan a new trip", true, ICON_PLANE);
        planButton.addActionListener(e -> exploreHandler.accept(null));

        JPanel titles = createColumn();
        addToColumn(titles, welcomeLabel, 4);
        addToColumn(titles, welcomeSubtitle, 0);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(titles, BorderLayout.WEST);
        titleRow.add(planButton, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(createStatCard("Upcoming trips", upcomingValue, ICON_CALENDAR));
        stats.add(createStatCard("Total bookings", bookingsValue, ICON_LIST));
        stats.add(createStatCard("Total spent", spentValue, ICON_PAY));

        nextTripCard.setLayout(new BorderLayout(16, 0));
        destinationsGrid.setOpaque(false);

        JPanel column = createColumn();
        addToColumn(column, titleRow, 20);
        addToColumn(column, stats, 24);
        addToColumn(column, createHeading("Your next trip"), 10);
        addToColumn(column, nextTripCard, 24);
        addToColumn(column, createHeading("Popular destinations  (click one to see its packages)"), 10);
        addToColumn(column, destinationsGrid, 0);
        return scrollable(column);
    }

    private JComponent createBookingScreen() {
        tripSummaryLabel.setFont(BODY_FONT);
        tripSummaryLabel.setForeground(TEXT);
        tripSummaryLabel.setVerticalAlignment(SwingConstants.TOP);

        JPanel summaryCard = createCard();
        summaryCard.setLayout(new BorderLayout(0, 10));
        summaryCard.add(createHeading("Your trip"), BorderLayout.NORTH);
        summaryCard.add(tripSummaryLabel, BorderLayout.CENTER);

        JPanel form = createForm();
        addFormRow(form, 0, "Lead traveller", leadTravellerField);
        addFormRow(form, 1, "Phone", phoneField);
        addFormRow(form, 2, "Travel date", travelDateField);
        addFormHint(form, 3, "Format: YYYY-MM-DD");

        JPanel detailsCard = createCard();
        detailsCard.setLayout(new BorderLayout(0, 10));
        detailsCard.add(createHeading("Traveller details"), BorderLayout.NORTH);
        detailsCard.add(form, BorderLayout.CENTER);

        JPanel columns = new JPanel(new GridLayout(1, 2, 20, 0));
        columns.setOpaque(false);
        columns.add(summaryCard);
        columns.add(detailsCard);

        paymentProgress.setIndeterminate(true);
        paymentProgress.setStringPainted(true);
        paymentProgress.setString("Processing payment...");
        paymentProgress.setFont(BODY_FONT);
        paymentProgress.setPreferredSize(new Dimension(220, 30));
        paymentProgress.setVisible(false);
        confirmButton.addActionListener(e -> confirmBooking());
        backFromBookingButton.addActionListener(e -> navigationHandler.accept(GO_CUSTOMIZE));

        JPanel column = createColumn();
        addToColumn(column, createStepper(3), 18);
        addToColumn(column, createPageTitle("Review and book",
                "Check your trip, add the traveller details and confirm."), 18);
        addToColumn(column, columns, 18);
        addToColumn(column, flow(FlowLayout.RIGHT, paymentProgress, backFromBookingButton, confirmButton), 0);
        return scrollable(column);
    }

    private JPanel createBillScreen() {
        billArea.setEditable(false);
        billArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        billArea.setForeground(TEXT);
        billArea.setBorder(new EmptyBorder(16, 20, 16, 20));
        billArea.setLineWrap(true);
        billArea.setWrapStyleWord(true);

        JScrollPane billScroll = new JScrollPane(billArea);
        billScroll.setBorder(new LineBorder(BORDER));
        billScroll.setPreferredSize(new Dimension(520, 300));

        JButton myBookingsButton = createButton("Go to My Bookings", false, ICON_LIST);
        myBookingsButton.addActionListener(e -> showMyBookings());
        JButton dashboardButton = createButton("Back to dashboard", true, ICON_HOME);
        dashboardButton.addActionListener(e -> showDashboard());

        JPanel titles = createColumn();
        addToColumn(titles, billTitleLabel, 4);
        addToColumn(titles, billSubtitleLabel, 0);

        JPanel billColumn = new JPanel(new BorderLayout());
        billColumn.setOpaque(false);
        billColumn.add(billScroll, BorderLayout.WEST);   // WEST keeps the bill at its own width

        JPanel screen = new JPanel(new BorderLayout(0, 16));
        screen.setBackground(PAGE);
        screen.setBorder(new EmptyBorder(24, 32, 20, 32));
        screen.add(titles, BorderLayout.NORTH);
        screen.add(billColumn, BorderLayout.CENTER);
        screen.add(flow(FlowLayout.LEFT, myBookingsButton, dashboardButton), BorderLayout.SOUTH);
        return screen;
    }

    private JPanel createMyBookingsScreen() {
        styleBookingsTable();
        bookingsFilter.setFont(BODY_FONT);
        bookingsFilter.addActionListener(e -> refreshBookingsTable());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(createPageTitle("My Bookings", "Your upcoming trips and past bookings."), BorderLayout.WEST);
        top.add(flow(FlowLayout.RIGHT, createMutedLabel("Show:"), bookingsFilter), BorderLayout.EAST);

        JScrollPane tableScroll = new JScrollPane(bookingsTable);
        tableScroll.setBorder(new LineBorder(BORDER));
        tableScroll.getViewport().setBackground(Color.WHITE);

        JButton viewBillButton = createButton("View bill", true, ICON_BILL);
        viewBillButton.addActionListener(e -> viewSelectedBill());
        JButton cancelButton = createButton("Cancel booking", false, ICON_CANCEL);
        cancelButton.addActionListener(e -> cancelSelectedBooking());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(noBookingsLabel, BorderLayout.WEST);
        bottom.add(flow(FlowLayout.RIGHT, cancelButton, viewBillButton), BorderLayout.EAST);

        JPanel screen = new JPanel(new BorderLayout(0, 16));
        screen.setBackground(PAGE);
        screen.setBorder(new EmptyBorder(24, 32, 20, 32));
        screen.add(top, BorderLayout.NORTH);
        screen.add(tableScroll, BorderLayout.CENTER);
        screen.add(bottom, BorderLayout.SOUTH);
        return screen;
    }

    private void styleBookingsTable() {
        bookingsTable.setFont(BODY_FONT);
        bookingsTable.setRowHeight(34);
        bookingsTable.setForeground(TEXT);
        bookingsTable.setGridColor(new Color(226, 232, 240));
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingsTable.setSelectionBackground(LIGHT_TEXT);
        bookingsTable.setSelectionForeground(TEXT);
        bookingsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookingsTable.getTableHeader().setReorderingAllowed(false);
        bookingsTable.getColumnModel().getColumn(1).setPreferredWidth(240);

        // Colour the Status column: green = confirmed, red = cancelled, grey = completed
        bookingsTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(BUTTON_FONT);
                if (value == Booking.Status.CONFIRMED) {
                    setForeground(new Color(21, 128, 61));
                } else if (value == Booking.Status.CANCELLED) {
                    setForeground(new Color(185, 28, 28));
                } else {
                    setForeground(MUTED);
                }
                return this;
            }
        });
    }

    // ==================================================================
    // Filling the dashboard
    // ==================================================================

    private void refreshDashboard() {
        ArrayList<Booking> myBookings = bookingManager.search(currentCustomer);
        int upcoming = 0;
        double spent = 0;
        Booking nextTrip = null;
        for (Booking booking : myBookings) {
            if (booking.isUpcoming()) {
                upcoming++;
                if (nextTrip == null || booking.getTravelDate().isBefore(nextTrip.getTravelDate())) {
                    nextTrip = booking;
                }
            }
            if (booking.getStatus() != Booking.Status.CANCELLED) {
                spent += booking.getTotalAmount();
            }
        }

        welcomeLabel.setText("Welcome, " + currentCustomer.getName() + "!");
        welcomeSubtitle.setText(upcoming == 0
                ? "Where would you like to go next?"
                : "You have " + upcoming + (upcoming == 1 ? " upcoming trip." : " upcoming trips."));
        upcomingValue.setText(String.valueOf(upcoming));
        bookingsValue.setText(String.valueOf(myBookings.size()));
        spentValue.setText(String.format("₹%,.0f", spent));

        fillNextTripCard(nextTrip);
        fillDestinations();
        revalidate();
        repaint();
    }

    private void fillNextTripCard(Booking nextTrip) {
        nextTripCard.removeAll();
        JLabel calendar = createCircle("", LIGHT_TEXT, 48);
        calendar.setIcon(icon(ICON_CALENDAR, 22, DARK));
        nextTripCard.add(calendar, BorderLayout.WEST);

        if (nextTrip == null) {
            JButton exploreButton = createButton("Explore destinations", false, ICON_PLANE);
            exploreButton.addActionListener(e -> exploreHandler.accept(null));
            nextTripCard.add(createMutedLabel("No upcoming trips yet. Explore a destination to plan one."),
                    BorderLayout.CENTER);
            nextTripCard.add(exploreButton, BorderLayout.EAST);
            return;
        }

        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), nextTrip.getTravelDate());
        JLabel countdown = new JLabel(daysLeft == 0 ? "Today!" : "in " + daysLeft + (daysLeft == 1 ? " day" : " days"));
        countdown.setFont(new Font("Segoe UI", Font.BOLD, 22));
        countdown.setForeground(PRIMARY);

        JLabel details = new JLabel("<html><span style='font-size:15px'><b>"
                + escape(nextTrip.getPackageName()) + "</b></span><br>"
                + nextTrip.getTravelDate().format(Booking.DATE_FORMAT) + " to "
                + nextTrip.getEndDate().format(Booking.DATE_FORMAT) + " &nbsp;·&nbsp; "
                + nextTrip.getTravellers() + (nextTrip.getTravellers() == 1 ? " traveller" : " travellers")
                + " &nbsp;·&nbsp; Booking " + nextTrip.getBookingId() + "</html>");
        details.setFont(BODY_FONT);
        details.setForeground(TEXT);

        Booking trip = nextTrip;
        JButton billButton = createButton("View bill", false, ICON_BILL);
        billButton.addActionListener(e -> showBill(trip, false));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        right.add(countdown);
        right.add(billButton);

        nextTripCard.add(details, BorderLayout.CENTER);
        nextTripCard.add(right, BorderLayout.EAST);
    }

    private void fillDestinations() {
        destinationsGrid.removeAll();
        for (Destination destination : packageManager.getDestinations()) {
            destinationsGrid.add(createDestinationCard(destination));
        }
        if (destinationsGrid.getComponentCount() == 0) {
            destinationsGrid.add(createMutedLabel("No destinations yet."));
        }
    }

    /** One destination on the dashboard: its picture, details and a button. Clicking anywhere opens it. */
    private JPanel createDestinationCard(Destination destination) {
        ArrayList<TravelPackage> packages = packageManager.getPackagesForDestination(destination);
        double cheapest = 0;
        for (TravelPackage travelPackage : packages) {
            double price = travelPackage.calculatePrice();
            if (cheapest == 0 || price < cheapest) {
                cheapest = price;
            }
        }

        JLabel name = new JLabel(destination.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(TEXT);

        String priceText = packages.isEmpty()
                ? "Packages coming soon"
                : packages.size() + (packages.size() == 1 ? " package" : " packages")
                        + " &nbsp;·&nbsp; from <b>" + Booking.rupees(cheapest) + "</b>";
        JLabel details = new JLabel("<html><span style='color:#64748b'>" + escape(destination.getLocation())
                + " &nbsp;·&nbsp; " + escape(destination.getCategory()) + "</span><br>" + priceText + "</html>");
        details.setFont(BODY_FONT);
        details.setForeground(TEXT);

        JButton viewButton = createButton("View packages", false, ICON_NEXT);
        viewButton.addActionListener(e -> exploreHandler.accept(destination));

        JPanel body = createColumn();
        addToColumn(body, name, 4);
        addToColumn(body, details, 12);
        addToColumn(body, viewButton, 0);
        body.setBorder(new EmptyBorder(12, 16, 16, 16));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.add(DestinationPanel.createPicture(destination, 130), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        makeClickableCard(card, () -> exploreHandler.accept(destination));
        return card;
    }

    // ==================================================================
    // What happens when the customer clicks things (event handling)
    // ==================================================================

    private void login() {
        try {
            Customer customer = bookingManager.login(loginEmailField.getText(),
                    new String(loginPasswordField.getPassword()));
            onLoggedIn(customer);
        } catch (BookingException e) {
            showError(e.getMessage());
        }
    }

    private void register() {
        try {
            Customer customer = bookingManager.registerCustomer(registerNameField.getText(),
                    registerEmailField.getText(), registerPhoneField.getText(),
                    new String(registerPasswordField.getPassword()));
            JOptionPane.showMessageDialog(this,
                    "Welcome to TripNest, " + customer.getName() + "! Your account is ready.");
            onLoggedIn(customer);
        } catch (BookingException e) {
            showError(e.getMessage());
        }
    }

    private void onLoggedIn(Customer customer) {
        currentCustomer = customer;
        loginPasswordField.setText("");
        registerNameField.setText("");
        registerEmailField.setText("");
        registerPhoneField.setText("");
        registerPasswordField.setText("");
        showDashboard();
    }

    private void confirmBooking() {
        // Exception handling: a badly typed date throws DateTimeParseException
        LocalDate travelDate;
        try {
            travelDate = LocalDate.parse(travelDateField.getText().trim());
        } catch (DateTimeParseException e) {
            showError("Please enter the travel date as YYYY-MM-DD, for example 2026-12-25.");
            return;
        }

        String leadTraveller = leadTravellerField.getText();
        String phone = phoneField.getText();
        try {
            bookingManager.checkBookingDetails(currentCustomer, selectedPackage, selectedCustomization,
                    leadTraveller, phone, travelDate);
        } catch (BookingException e) {
            showError(e.getMessage());
            return;
        }

        // Multithreading: the "payment" runs on its own thread, so the window
        // keeps responding (the progress bar keeps moving) while we wait.
        setPaymentInProgress(true);
        Thread paymentThread = new Thread(() -> {
            try {
                Thread.sleep(2000);   // pretend we are waiting for the payment gateway
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // Swing screens must only be changed on Swing's own thread
            SwingUtilities.invokeLater(() -> finishBooking(leadTraveller, phone, travelDate));
        });
        paymentThread.start();
    }

    private void finishBooking(String leadTraveller, String phone, LocalDate travelDate) {
        setPaymentInProgress(false);
        try {
            Booking booking = bookingManager.createBooking(currentCustomer, selectedPackage,
                    selectedCustomization, leadTraveller, phone, travelDate);
            showBill(booking, true);
        } catch (BookingException e) {
            showError(e.getMessage());
        }
    }

    private void setPaymentInProgress(boolean inProgress) {
        paymentProgress.setVisible(inProgress);
        confirmButton.setEnabled(!inProgress);
        backFromBookingButton.setEnabled(!inProgress);
        revalidate();
    }

    private void showBill(Booking booking, boolean justBooked) {
        if (justBooked) {
            billTitleLabel.setText("Booking confirmed!");
            billTitleLabel.setIcon(icon('\uE73E', 26, PRIMARY));   // a tick
            billSubtitleLabel.setText("Your booking ID is " + booking.getBookingId()
                    + ". Keep it for any questions about your trip.");
        } else {
            billTitleLabel.setText("Booking " + booking.getBookingId());
            billTitleLabel.setIcon(icon(ICON_BILL, 26, PRIMARY));
            billSubtitleLabel.setText(booking.getPackageName() + "  ·  " + booking.getStatus());
        }
        billArea.setText(booking.getBillText());
        billArea.setCaretPosition(0);   // scroll back to the top of the bill
        showScreen(BILL);
    }

    private void refreshBookingsTable() {
        if (currentCustomer == null) {
            return;
        }
        bookingsModel.setRowCount(0);
        shownBookings.clear();
        int filter = bookingsFilter.getSelectedIndex();   // 0 = all, 1 = upcoming, 2 = past and cancelled

        for (Booking booking : bookingManager.search(currentCustomer)) {
            boolean upcoming = booking.isUpcoming();
            if ((filter == 1 && !upcoming) || (filter == 2 && upcoming)) {
                continue;
            }
            shownBookings.add(booking);
            bookingsModel.addRow(new Object[] {
                booking.getBookingId(),
                booking.getPackageName(),
                booking.getTravelDate().format(Booking.DATE_FORMAT),
                booking.getTravellers(),
                Booking.rupees(booking.getTotalAmount()),
                booking.getStatus()
            });
        }

        if (shownBookings.isEmpty()) {
            noBookingsLabel.setText(filter == 0
                    ? "No bookings yet. Use Explore destinations to plan your first trip."
                    : "No bookings match this filter.");
        } else {
            noBookingsLabel.setText("Click a booking, then View bill or Cancel booking.");
        }
    }

    /** The booking selected in the table, or null (with a message) if none is selected. */
    private Booking getSelectedBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            showError("Please click a booking in the table first.");
            return null;
        }
        return shownBookings.get(row);
    }

    private void viewSelectedBill() {
        Booking booking = getSelectedBooking();
        if (booking != null) {
            showBill(booking, false);
        }
    }

    private void cancelSelectedBooking() {
        Booking booking = getSelectedBooking();
        if (booking == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + booking.getBookingId() + " (" + booking.getPackageName() + ")?",
                "Cancel booking", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            bookingManager.cancelBooking(booking.getBookingId());
            JOptionPane.showMessageDialog(this, "Booking " + booking.getBookingId() + " has been cancelled.");
            refreshBookingsTable();
        } catch (BookingException e) {
            showError(e.getMessage());
        }
    }

    private String buildTripSummary() {
        int travellers = selectedCustomization.getTravellers();
        double pricePerPerson = selectedPackage.calculatePrice();
        double packageCost = bookingManager.calculatePackageCost(selectedPackage, selectedCustomization);
        double extras = selectedCustomization.calculateExtraCost();
        double gst = (packageCost + extras) * Booking.GST_RATE;
        double total = bookingManager.calculateBill(selectedPackage, selectedCustomization);

        return "<html><table width='360' cellpadding='4' cellspacing='0'>"
                + summaryRow("Package", escape(selectedPackage.getName()))
                + summaryRow("Your choices", escape(Booking.describeChoices(selectedCustomization)))
                + summaryRow("Travellers", String.valueOf(travellers))
                + summaryRow("Days", String.valueOf(selectedCustomization.getDays()))
                + summaryRow("Package cost", Booking.rupees(pricePerPerson) + " x " + travellers
                        + " = " + Booking.rupees(packageCost))
                + summaryRow("Extras", Booking.rupees(extras))
                + summaryRow("GST (5%)", Booking.rupees(gst))
                + summaryRow("<b>Total</b>", "<b style='font-size:14px; color:#0f766e'>" + Booking.rupees(total) + "</b>")
                + "</table></html>";
    }

    private void showScreen(String name) {
        cardLayout.show(this, name);
        currentScreen = name;
        screenListener.accept(name);   // tell Main.java, so the sidebar can update
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "TripNest", JOptionPane.WARNING_MESSAGE);
    }

    // ==================================================================
    // Helper methods that build and style components.
    // Public ones are also used by Main.java and the other modules.
    // ==================================================================

    public static JButton createButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Color normal;
        Color hover;
        if (primary) {
            normal = PRIMARY;
            hover = DARK;
            button.setForeground(Color.WHITE);
            button.setBorder(new EmptyBorder(10, 20, 10, 20));
        } else {
            normal = Color.WHITE;
            hover = HOVER;
            button.setForeground(DARK);
            button.setBorder(new CompoundBorder(new LineBorder(PRIMARY), new EmptyBorder(9, 19, 9, 19)));
        }
        button.setBackground(normal);

        // Hover effect: the button changes colour while the mouse is over it
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normal);
            }
        });
        return button;
    }

    /** A button with an icon in front of the text. */
    public static JButton createButton(String text, boolean primary, char iconChar) {
        JButton button = createButton(text, primary);
        button.setIcon(icon(iconChar, 16, primary ? Color.WHITE : DARK));
        button.setIconTextGap(8);
        return button;
    }

    /** A button that looks like a link. */
    private static JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(PRIMARY);
        button.setBorder(new EmptyBorder(4, 0, 4, 0));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** An icon drawn from the Windows icon font. Returns null (no icon) if the font is missing. */
    public static Icon icon(char iconChar, int size, Color colour) {
        return ICONS_INSTALLED ? new GlyphIcon(iconChar, size, colour) : null;
    }

    /** A round coloured label, for example a step number or a profile letter. */
    public static JLabel createCircle(String text, Color fill, int size) {
        JLabel circle = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fill);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);   // then draw the text or icon on top
            }
        };
        circle.setPreferredSize(new Dimension(size, size));
        circle.setFont(BUTTON_FONT);
        circle.setForeground(Color.WHITE);
        return circle;
    }

    /** The bar that shows the three booking steps, with the current one highlighted. */
    public static JPanel createStepper(int currentStep) {
        String[] names = {"Choose a package", "Customize your trip", "Review and pay"};
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        for (int step = 1; step <= names.length; step++) {
            boolean reached = step <= currentStep;
            JLabel circle = createCircle(String.valueOf(step), reached ? PRIMARY : BORDER, 30);
            JLabel name = new JLabel(names[step - 1]);
            name.setFont(step == currentStep ? BUTTON_FONT : BODY_FONT);
            name.setForeground(reached ? TEXT : MUTED);
            name.setBorder(new EmptyBorder(0, 8, 0, 0));
            row.add(circle);
            row.add(name);

            if (step < names.length) {
                JPanel line = new JPanel();
                line.setBackground(step < currentStep ? PRIMARY : BORDER);
                line.setPreferredSize(new Dimension(48, 3));
                JPanel lineHolder = new JPanel(new GridBagLayout());
                lineHolder.setOpaque(false);
                lineHolder.setBorder(new EmptyBorder(0, 14, 0, 14));
                lineHolder.add(line);
                row.add(lineHolder);
            }
        }
        return row;
    }

    /** Lets a whole card be clicked, with a highlighted border while the mouse is over it. */
    public static void makeClickableCard(JPanel card, Runnable onClick) {
        card.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(1, 1, 1, 1)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(new LineBorder(PRIMARY, 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(1, 1, 1, 1)));
            }
        });
    }

    /**
     * Puts a page's content inside a scroll pane. On a small screen the page
     * scrolls instead of hiding its buttons below the edge of the window.
     */
    public static JScrollPane scrollable(JComponent content) {
        FitWidthPanel page = new FitWidthPanel(new BorderLayout());
        page.setBackground(PAGE);
        page.setBorder(new EmptyBorder(24, 32, 24, 32));
        page.add(content, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** A white box with a thin border and padding. */
    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(18, 22, 18, 22)));
        return card;
    }

    /** A page title with a smaller grey line under it. */
    public static JPanel createPageTitle(String title, String subtitle) {
        JPanel column = createColumn();
        addToColumn(column, createTitle(title), 4);
        addToColumn(column, createMutedLabel(subtitle), 0);
        return column;
    }

    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT);
        return label;
    }

    /** A see-through panel that stacks its parts from top to bottom. */
    public static JPanel createColumn() {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setOpaque(false);
        return column;
    }

    public static void addToColumn(JPanel column, JComponent part, int gapAfter) {
        part.setAlignmentX(Component.LEFT_ALIGNMENT);
        column.add(part);
        if (gapAfter > 0) {
            column.add(Box.createVerticalStrut(gapAfter));
        }
    }

    /** A see-through row of components. */
    public static JPanel flow(int alignment, JComponent... parts) {
        JPanel row = new JPanel(new FlowLayout(alignment, 10, 0));
        row.setOpaque(false);
        for (JComponent part : parts) {
            row.add(part);
        }
        return row;
    }

    private static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        label.setIconTextGap(10);
        return label;
    }

    private static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(MUTED);
        return label;
    }

    private static JLabel createFeature(char iconChar, String text) {
        JLabel label = new JLabel(text, icon(iconChar, 20, LIGHT_TEXT), SwingConstants.LEFT);
        label.setIconTextGap(14);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        label.setForeground(Color.WHITE);
        return label;
    }

    private static JLabel createStatValue() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label.setForeground(TEXT);
        return label;
    }

    private static JPanel createStatCard(String title, JLabel value, char iconChar) {
        JLabel iconCircle = createCircle("", LIGHT_TEXT, 48);
        iconCircle.setIcon(icon(iconChar, 22, DARK));

        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(createMutedLabel(title), BorderLayout.NORTH);
        text.add(value, BorderLayout.CENTER);

        JPanel card = createCard();
        card.setLayout(new BorderLayout(14, 0));
        card.add(iconCircle, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private static JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(14, 8, 8, 8));
        return form;
    }

    private static void addFormRow(JPanel form, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT);

        field.setFont(BODY_FONT);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(7, 9, 7, 9)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(6, 4, 6, 12);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(label, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
    }

    private static void addFormHint(JPanel form, int row, String text) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.insets = new Insets(0, 4, 6, 12);
        c.weighty = 1;   // pushes the rows above to the top
        c.anchor = GridBagConstraints.NORTHWEST;
        JLabel hint = createMutedLabel(text);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        form.add(hint, c);
    }

    private static void addFormButtons(JPanel form, int row, JButton... buttons) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.insets = new Insets(14, 4, 4, 12);
        c.weightx = 1;
        c.weighty = 1;   // pushes the rows above to the top
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;

        JPanel row2 = new JPanel(new BorderLayout());
        row2.setOpaque(false);
        row2.add(buttons[buttons.length - 1], BorderLayout.EAST);   // main button on the right
        if (buttons.length > 1) {
            row2.add(buttons[0], BorderLayout.WEST);
        }
        form.add(row2, c);
    }

    private static String summaryRow(String label, String value) {
        return "<tr><td width='110' style='color:#64748b'>" + label + "</td><td>" + value + "</td></tr>";
    }

    /** Makes text safe to put inside the HTML used by Swing labels. */
    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Draws one symbol from Windows' "Segoe MDL2 Assets" icon font.
     * Concept: a class that implements an interface (Icon).
     */
    private static class GlyphIcon implements Icon {
        private final String glyph;
        private final Font font;
        private final Color colour;
        private final int size;

        GlyphIcon(char glyph, int size, Color colour) {
            this.glyph = String.valueOf(glyph);
            this.font = new Font(ICON_FONT, Font.PLAIN, size);
            this.colour = colour;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(font);
            g2.setColor(colour);
            FontMetrics metrics = g2.getFontMetrics();
            int textX = x + (size - metrics.stringWidth(glyph)) / 2;
            int textY = y + (size - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(glyph, textX, textY);
            g2.dispose();
        }
    }

    /**
     * A panel that always matches the width of its scroll pane, so pages
     * only scroll up and down, never sideways.
     * Concept: a class that implements an interface (Scrollable).
     */
    private static class FitWidthPanel extends JPanel implements Scrollable {
        FitWidthPanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
