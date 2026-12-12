import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import shreyali.Destination;
import shreyali.DestinationPanel;
import shreyali.PackageManager;
import shreyali.TravelPackage;
import shubhasmita.AdminPanel;
import shubhasmita.CustomizationPanel;
import shubhasmita.TripCustomization;
import siddhi.Booking;
import siddhi.BookingManager;
import siddhi.Customer;
import siddhi.CustomerPanel;

/**
 * Starts TripNest and connects everyone's screens.
 *
 * After logging in, a sidebar on the left links to the main pages:
 *   Dashboard, Explore destinations, My Bookings.
 *
 * Booking a trip takes three steps:
 *   1. Choose a package   - DestinationPanel   (Shreyali)
 *   2. Customize the trip - CustomizationPanel (Shubhasmita)
 *   3. Review and pay     - CustomerPanel      (Siddhi)
 *
 * The admin section (AdminPanel, Shubhasmita) opens from the login page.
 */
public class Main {

    // Pages shown next to the sidebar
    private static final String CUSTOMER_PAGES = "customer";
    private static final String EXPLORE = "explore";
    private static final String CUSTOMIZE = "customize";

    // Whole-window screens
    private static final String APP = "app";
    private static final String ADMIN = "admin";

    // Sidebar links
    private static final String NAV_DASHBOARD = "dashboard";
    private static final String NAV_EXPLORE = "explore";
    private static final String NAV_BOOKINGS = "bookings";

    // One copy of the data, shared by every screen
    private final PackageManager packageManager = new PackageManager();
    private final BookingManager bookingManager = new BookingManager();
    private final CustomerPanel customerPanel = new CustomerPanel(bookingManager, packageManager);

    private final CardLayout windowLayout = new CardLayout();
    private final JPanel root = new JPanel(windowLayout);
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final HashMap<String, JComponent> openPages = new HashMap<>();

    // Sidebar
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private final HashMap<String, JButton> navButtons = new HashMap<>();
    private String activeNav = NAV_DASHBOARD;
    private final JLabel userNameLabel = new JLabel();
    private final JLabel userEmailLabel = new JLabel();
    private final JLabel avatarLabel = CustomerPanel.createCircle("", CustomerPanel.PRIMARY, 40);

    // The trip being planned
    private TravelPackage chosenPackage;
    private CustomizationPanel customizationPanel;
    private final JLabel estimateLabel = new JLabel();
    private JComponent adminScreen;

    public static void main(String[] args) {
        applyTheme();
        // Swing windows must be created on Swing's own thread
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            JFrame window = new JFrame("TripNest - plan, customize and book your holidays");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(app.root);

            // Fit the window to this screen (laptops with display scaling have less room)
            Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            window.setSize(Math.min(1280, screen.width), Math.min(800, screen.height));
            window.setMinimumSize(new Dimension(900, 560));
            window.setLocationRelativeTo(null);
            window.setExtendedState(JFrame.MAXIMIZED_BOTH);   // open filling the screen
            window.setVisible(true);
        });
    }

    Main() {
        pages.add(customerPanel, CUSTOMER_PAGES);

        JPanel app = new JPanel(new BorderLayout());
        app.add(createSidebar(), BorderLayout.WEST);
        app.add(pages, BorderLayout.CENTER);
        root.add(app, APP);

        customerPanel.setNavigationHandler(this::handleRequest);
        customerPanel.setExploreHandler(this::openExplore);
        customerPanel.setScreenListener(this::onCustomerScreenChanged);
        onCustomerScreenChanged(customerPanel.getCurrentScreen());
        windowLayout.show(root, APP);
    }

    // ==================================================================
    // Moving between pages
    // ==================================================================

    /** CustomerPanel asks for another module's page through this. */
    private void handleRequest(String request) {
        if (request.equals(CustomerPanel.GO_CUSTOMIZE)) {
            if (customizationPanel != null) {
                pageLayout.show(pages, CUSTOMIZE);
                highlight(NAV_EXPLORE);
            } else {
                openExplore(null);
            }
        } else if (request.equals(CustomerPanel.GO_ADMIN)) {
            openAdmin();
        }
    }

    /** Called every time CustomerPanel changes screen. Updates the sidebar. */
    private void onCustomerScreenChanged(String screen) {
        Customer customer = customerPanel.getCurrentCustomer();
        sidebar.setVisible(customer != null);   // no sidebar on the login page
        sidebar.getParent().revalidate();
        if (customer != null) {
            userNameLabel.setText(customer.getName());
            userEmailLabel.setText(customer.getEmail());
            avatarLabel.setText(customer.getName().substring(0, 1).toUpperCase());
        }

        pageLayout.show(pages, CUSTOMER_PAGES);
        if (screen.equals(CustomerPanel.DASHBOARD)) {
            highlight(NAV_DASHBOARD);
        } else if (screen.equals(CustomerPanel.MY_BOOKINGS) || screen.equals(CustomerPanel.BILL)) {
            highlight(NAV_BOOKINGS);
        } else if (screen.equals(CustomerPanel.BOOKING)) {
            highlight(NAV_EXPLORE);
        }
    }

    /**
     * Step 1: Shreyali's page. A new one each time, so packages the admin
     * added show up. If a destination is given, its packages are shown first.
     */
    private void openExplore(Destination startWith) {
        DestinationPanel destinationPanel = new DestinationPanel(packageManager, this::onPackageChosen);
        destinationPanel.selectDestination(startWith);

        JPanel column = CustomerPanel.createColumn();
        CustomerPanel.addToColumn(column, CustomerPanel.createStepper(1), 18);
        CustomerPanel.addToColumn(column, CustomerPanel.createPageTitle("Explore destinations",
                "Click a destination to see its packages, then click Choose this package."), 20);
        CustomerPanel.addToColumn(column, destinationPanel, 0);

        openPage(EXPLORE, CustomerPanel.scrollable(column));
        highlight(NAV_EXPLORE);
    }

    /** Step 2: DestinationPanel calls this when the customer clicks "Choose this package". */
    private void onPackageChosen(TravelPackage travelPackage) {
        chosenPackage = travelPackage;
        customizationPanel = new CustomizationPanel();   // fresh choices for each package

        JPanel choicesCard = createWhiteCard();
        choicesCard.setLayout(new BorderLayout(0, 8));
        choicesCard.add(CustomerPanel.createHeading("Your choices"), BorderLayout.NORTH);
        choicesCard.add(customizationPanel, BorderLayout.CENTER);

        // Left: the choices (wider). Right: the package and the live total.
        JPanel cards = new JPanel(new GridBagLayout());
        cards.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 0.62;
        c.insets = new Insets(0, 0, 0, 20);
        cards.add(choicesCard, c);
        c.weightx = 0.38;
        c.insets = new Insets(0, 0, 0, 0);
        cards.add(createPackageCard(travelPackage), c);

        JButton backButton = CustomerPanel.createButton("Back to packages", false, CustomerPanel.ICON_BACK);
        backButton.addActionListener(e -> {
            pageLayout.show(pages, EXPLORE);
            highlight(NAV_EXPLORE);
        });
        JButton continueButton = CustomerPanel.createButton("Continue to booking", true, CustomerPanel.ICON_NEXT);
        continueButton.addActionListener(e -> continueToBooking());

        JPanel column = CustomerPanel.createColumn();
        CustomerPanel.addToColumn(column, CustomerPanel.createStepper(2), 18);
        CustomerPanel.addToColumn(column, CustomerPanel.createPageTitle("Customize your trip",
                "Pick your hotel, transport, travellers, days and activities. The total updates as you go."), 20);
        CustomerPanel.addToColumn(column, cards, 18);
        CustomerPanel.addToColumn(column, CustomerPanel.flow(FlowLayout.RIGHT, backButton, continueButton), 0);

        // The live total: updates every time a choice changes
        customizationPanel.setOnChange(this::updateEstimate);
        customizationPanel.setDays(travelPackage.getDays());

        openPage(CUSTOMIZE, CustomerPanel.scrollable(column));
        highlight(NAV_EXPLORE);
    }

    private void updateEstimate(TripCustomization choices) {
        if (chosenPackage == null) {
            return;
        }
        double total = bookingManager.calculateBill(chosenPackage, choices);
        estimateLabel.setText("<html><font color='#64748b'>Estimated total for " + choices.getTravellers()
                + (choices.getTravellers() == 1 ? " traveller" : " travellers") + " (with 5% GST)</font><br>"
                + "<span style='font-size:20px; color:#0f766e'><b>" + Booking.rupees(total) + "</b></span></html>");
    }

    /** Step 3: hands the chosen package and customization to Siddhi's booking page. */
    private void continueToBooking() {
        customerPanel.startBooking(chosenPackage, customizationPanel.getCustomization());
    }

    /** Shubhasmita's admin section. A new one each time, so it asks for the admin login again. */
    private void openAdmin() {
        AdminPanel adminPanel = new AdminPanel(packageManager, bookingManager);

        JLabel title = new JLabel("TripNest   |   Admin",
                CustomerPanel.icon(CustomerPanel.ICON_ADMIN, 22, Color.WHITE), SwingConstants.LEFT);
        title.setIconTextGap(12);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JButton exitButton = CustomerPanel.createButton("Exit admin", false, CustomerPanel.ICON_BACK);
        exitButton.addActionListener(e -> windowLayout.show(root, APP));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CustomerPanel.DARK);
        bar.setBorder(new EmptyBorder(10, 24, 10, 24));
        bar.add(title, BorderLayout.WEST);
        bar.add(exitButton, BorderLayout.EAST);

        JPanel card = createWhiteCard();
        card.setLayout(new BorderLayout());
        card.add(adminPanel, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(CustomerPanel.PAGE);
        body.setBorder(new EmptyBorder(16, 24, 16, 24));
        body.add(card, BorderLayout.CENTER);

        JPanel screen = new JPanel(new BorderLayout());
        screen.add(bar, BorderLayout.NORTH);
        screen.add(body, BorderLayout.CENTER);

        if (adminScreen != null) {
            root.remove(adminScreen);
        }
        adminScreen = screen;
        root.add(adminScreen, ADMIN);
        windowLayout.show(root, ADMIN);
    }

    /** Shows a page next to the sidebar, replacing any older copy with the same name. */
    private void openPage(String name, JComponent page) {
        JComponent old = openPages.put(name, page);
        if (old != null) {
            pages.remove(old);
        }
        pages.add(page, name);
        pages.revalidate();
        pageLayout.show(pages, name);
    }

    /** Colours the sidebar link of the current page. */
    private void highlight(String navKey) {
        activeNav = navKey;
        for (String key : navButtons.keySet()) {
            navButtons.get(key).setBackground(key.equals(navKey) ? CustomerPanel.PRIMARY : CustomerPanel.DARK);
        }
    }

    // ==================================================================
    // Building the sidebar and cards
    // ==================================================================

    private JPanel createSidebar() {
        JLabel logo = new JLabel("TripNest", CustomerPanel.icon(CustomerPanel.ICON_PLANE, 26, Color.WHITE),
                SwingConstants.LEFT);
        logo.setIconTextGap(10);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Plan. Customize. Go.");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(CustomerPanel.LIGHT_TEXT);
        tagline.setBorder(new EmptyBorder(0, 4, 0, 0));

        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuTitle.setForeground(CustomerPanel.LIGHT_TEXT);
        menuTitle.setBorder(new EmptyBorder(0, 14, 0, 0));

        JPanel top = CustomerPanel.createColumn();
        CustomerPanel.addToColumn(top, logo, 2);
        CustomerPanel.addToColumn(top, tagline, 30);
        CustomerPanel.addToColumn(top, menuTitle, 8);
        addNavButton(top, NAV_DASHBOARD, "Dashboard", CustomerPanel.ICON_HOME, () -> customerPanel.showDashboard());
        addNavButton(top, NAV_EXPLORE, "Explore destinations", CustomerPanel.ICON_PLANE, () -> openExplore(null));
        addNavButton(top, NAV_BOOKINGS, "My Bookings", CustomerPanel.ICON_LIST, () -> customerPanel.showMyBookings());

        // Who is logged in, and the Log out button
        avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userNameLabel.setForeground(Color.WHITE);
        userEmailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userEmailLabel.setForeground(CustomerPanel.LIGHT_TEXT);

        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        names.add(userNameLabel);
        names.add(userEmailLabel);

        JPanel user = new JPanel(new BorderLayout(10, 0));
        user.setOpaque(false);
        user.add(avatarLabel, BorderLayout.WEST);
        user.add(names, BorderLayout.CENTER);

        JButton logoutButton = CustomerPanel.createButton("Log out", false, CustomerPanel.ICON_LOGOUT);
        logoutButton.addActionListener(e -> customerPanel.logout());

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(user, BorderLayout.NORTH);
        bottom.add(logoutButton, BorderLayout.SOUTH);

        sidebar.setBackground(CustomerPanel.DARK);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(22, 14, 18, 14));
        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel column, String key, String text, char iconChar, Runnable action) {
        JButton button = new JButton(text, CustomerPanel.icon(iconChar, 18, Color.WHITE));
        button.setIconTextGap(12);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(CustomerPanel.DARK);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(11, 14, 11, 14));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));   // full width of the sidebar
        button.addActionListener(e -> action.run());

        // Hover effect: a lighter colour while the mouse is over a link that isn't selected
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!key.equals(activeNav)) {
                    button.setBackground(new Color(19, 78, 74));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(key.equals(activeNav) ? CustomerPanel.PRIMARY : CustomerPanel.DARK);
            }
        });
        navButtons.put(key, button);
        CustomerPanel.addToColumn(column, button, 6);
    }

    /** The chosen package: its picture, details from Shreyali's TravelPackage, and the live total. */
    private JPanel createPackageCard(TravelPackage travelPackage) {
        Destination destination = travelPackage.getDestination();
        String destinationName = destination == null ? "" : destination.getName();
        JLabel details = new JLabel("<html><table cellpadding='3'>"
                + row("Package", "<b>" + travelPackage.getName() + "</b>")
                + row("Destination", destinationName)
                + row("Type", travelPackage.getType())
                + row("Length", travelPackage.getDays() + " days")
                + row("Price", Booking.rupees(travelPackage.calculatePrice()) + " per person")
                + row("Includes", travelPackage.getInclusions())
                + "</table></html>");
        details.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        estimateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        estimateLabel.setOpaque(true);
        estimateLabel.setBackground(CustomerPanel.HOVER);
        estimateLabel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CustomerPanel.LIGHT_TEXT), new EmptyBorder(10, 14, 10, 14)));

        JPanel text = CustomerPanel.createColumn();
        CustomerPanel.addToColumn(text, CustomerPanel.createHeading("Your package"), 6);
        CustomerPanel.addToColumn(text, details, 12);
        CustomerPanel.addToColumn(text, estimateLabel, 0);
        text.setBorder(new EmptyBorder(14, 18, 18, 18));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(CustomerPanel.BORDER));
        if (destination != null) {
            card.add(DestinationPanel.createPicture(destination, 120), BorderLayout.NORTH);
        }
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private static JPanel createWhiteCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CustomerPanel.BORDER), new EmptyBorder(16, 20, 16, 20)));
        return card;
    }

    private static String row(String label, String value) {
        return "<tr><td style='color:#64748b'>" + label + "</td><td>" + value + "</td></tr>";
    }

    // ==================================================================
    // One look for the whole app
    // ==================================================================

    /**
     * Gives every Swing component, including the teammates' screens, the
     * same clear font, white backgrounds and flat buttons.
     * Must run before any window or panel is created.
     */
    private static void applyTheme() {
        FontUIResource font = new FontUIResource("Segoe UI", Font.PLAIN, 14);
        ArrayList<Object> keys = new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet());
        for (Object key : keys) {
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, font);
            }
        }

        ColorUIResource white = new ColorUIResource(Color.WHITE);
        UIManager.put("Panel.background", white);
        UIManager.put("CheckBox.background", white);
        UIManager.put("RadioButton.background", white);
        UIManager.put("SplitPane.background", white);
        UIManager.put("OptionPane.background", white);
        UIManager.put("List.selectionBackground", new ColorUIResource(CustomerPanel.LIGHT_TEXT));
        UIManager.put("List.selectionForeground", new ColorUIResource(CustomerPanel.TEXT));
        UIManager.put("TabbedPane.selected", new ColorUIResource(CustomerPanel.LIGHT_TEXT));

        // Flat, light buttons instead of the default shiny gradient
        ColorUIResource light = new ColorUIResource(248, 250, 252);
        List<Object> flat = Arrays.asList(0.3f, 0f, light, light, new ColorUIResource(241, 245, 249));
        UIManager.put("Button.gradient", flat);
        UIManager.put("ToggleButton.gradient", flat);
    }
}
