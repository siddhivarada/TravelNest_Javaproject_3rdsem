package shreyali;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import siddhi.CustomerPanel;

/**
 * Shreyali's Explore page.
 *
 * Step 1: every destination is shown as a picture card. Clicking a card selects it.
 * Step 2: the packages of the selected destination are shown as cards, each
 *         with its price and a "Choose this package" button.
 *
 * Concepts: Swing panels and layouts, inheritance (extends JPanel, overriding
 * paintComponent to draw a picture), event handling (mouse and button clicks),
 * ArrayList, and objects working together (PackageManager, Destination,
 * TravelPackage).
 */
public class DestinationPanel extends JPanel {

    private final PackageManager packageManager;
    private Consumer<TravelPackage> packageSelectionListener;
    private Destination selectedDestination;
    private TravelPackage selectedPackage;

    private final JPanel destinationGrid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JLabel packagesTitle = new JLabel();
    private final JLabel packagesSubtitle = new JLabel();
    private final JPanel packageList = new JPanel(new GridLayout(0, 1, 0, 12));

    public DestinationPanel(PackageManager packageManager) {
        this(packageManager, null);
    }

    public DestinationPanel(PackageManager packageManager,
            Consumer<TravelPackage> packageSelectionListener) {

        if (packageManager == null) {
            throw new IllegalArgumentException("PackageManager cannot be null.");
        }

        this.packageManager = packageManager;
        this.packageSelectionListener = packageSelectionListener;

        setLayout(new BorderLayout(0, 24));
        setOpaque(false);

        // Step 1: destinations
        destinationGrid.setOpaque(false);
        JPanel destinationSection = new JPanel(new BorderLayout(0, 10));
        destinationSection.setOpaque(false);
        destinationSection.add(CustomerPanel.createHeading("1.  Pick a destination"), BorderLayout.NORTH);
        destinationSection.add(destinationGrid, BorderLayout.CENTER);

        // Step 2: packages of the selected destination
        packagesTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        packagesTitle.setForeground(CustomerPanel.TEXT);
        packagesSubtitle.setForeground(CustomerPanel.MUTED);
        packageList.setOpaque(false);

        JPanel packageTitles = new JPanel(new GridLayout(2, 1, 0, 2));
        packageTitles.setOpaque(false);
        packageTitles.add(packagesTitle);
        packageTitles.add(packagesSubtitle);

        JPanel packageSection = new JPanel(new BorderLayout(0, 10));
        packageSection.setOpaque(false);
        packageSection.add(packageTitles, BorderLayout.NORTH);
        packageSection.add(packageList, BorderLayout.CENTER);

        add(destinationSection, BorderLayout.NORTH);
        add(packageSection, BorderLayout.CENTER);

        ArrayList<Destination> destinations = packageManager.getDestinations();
        if (destinations.isEmpty()) {
            showDestinations();
            packagesTitle.setText("No destinations yet. The admin can add some.");
        } else {
            selectDestination(destinations.get(0));
        }
    }

    public TravelPackage getSelectedPackage() {
        return selectedPackage;
    }

    public void setPackageSelectionListener(Consumer<TravelPackage> listener) {
        packageSelectionListener = listener;
    }

    /** Shows the packages of a destination, for example when the dashboard asked for Goa. */
    public void selectDestination(Destination destination) {
        if (destination == null) {
            return;
        }
        selectedDestination = destination;
        selectedPackage = null;
        showDestinations();   // redraw the cards so the chosen one is highlighted

        packagesTitle.setText("2.  Choose a package in " + destination.getName());
        packagesSubtitle.setText(destination.getDescription() + "   |   "
                + destination.getCategory() + "   |   " + destination.getLocation());

        packageList.removeAll();
        ArrayList<TravelPackage> packages = packageManager.getPackagesForDestination(destination);
        if (packages.isEmpty()) {
            packageList.add(new JLabel("No packages here yet. Please pick another destination."));
        }
        for (TravelPackage travelPackage : packages) {
            packageList.add(createPackageCard(travelPackage));
        }
        revalidate();
        repaint();
    }

    private void showDestinations() {
        destinationGrid.removeAll();
        for (Destination destination : packageManager.getDestinations()) {
            destinationGrid.add(createDestinationCard(destination));
        }
        destinationGrid.revalidate();
    }

    /** A picture card for one destination. The selected one gets a thick coloured border. */
    private JPanel createDestinationCard(Destination destination) {
        boolean selected = selectedDestination != null
                && selectedDestination.getName().equalsIgnoreCase(destination.getName());

        JLabel name = new JLabel("<html><b style='font-size:13px'>" + destination.getName()
                + "</b><br><font color='#64748b'>" + destination.getLocation() + "</font></html>");
        name.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(selected ? CustomerPanel.HOVER : Color.WHITE);
        card.add(createPicture(destination, 110), BorderLayout.NORTH);
        card.add(name, BorderLayout.CENTER);
        if (selected) {
            card.setBorder(BorderFactory.createLineBorder(CustomerPanel.PRIMARY, 2));
        } else {
            CustomerPanel.makeClickableCard(card, () -> selectDestination(destination));
        }
        return card;
    }

    /** One package: type badge, name, what's included, price and a Choose button. */
    private JPanel createPackageCard(TravelPackage travelPackage) {
        JLabel badge = new JLabel(travelPackage.getType().toUpperCase());
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(typeColour(travelPackage.getType()));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JLabel name = new JLabel(travelPackage.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 16));
        name.setForeground(CustomerPanel.TEXT);

        JLabel info = new JLabel(travelPackage.getDays() + " days   |   Includes: "
                + travelPackage.getInclusions());
        info.setForeground(CustomerPanel.MUTED);

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 4));
        left.setOpaque(false);
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(badge);
        left.add(badgeRow);
        left.add(name);
        left.add(info);

        JLabel price = new JLabel("<html><div style='text-align:right'><b style='font-size:16px'>"
                + String.format("₹%,.0f", travelPackage.calculatePrice())
                + "</b><br><font color='#64748b'>per person</font></div></html>");

        JButton chooseButton = CustomerPanel.createButton("Choose this package", true, CustomerPanel.ICON_NEXT);
        chooseButton.addActionListener(event -> choosePackage(travelPackage));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);
        right.add(price);
        right.add(chooseButton);
        JPanel rightHolder = new JPanel(new GridBagLayout());   // centres the price and button vertically
        rightHolder.setOpaque(false);
        rightHolder.add(right);

        JPanel card = new JPanel(new BorderLayout(16, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CustomerPanel.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.add(left, BorderLayout.CENTER);
        card.add(rightHolder, BorderLayout.EAST);
        return card;
    }

    private void choosePackage(TravelPackage travelPackage) {
        selectedPackage = travelPackage;
        if (packageSelectionListener != null) {
            packageSelectionListener.accept(travelPackage);
        }
    }

    private static Color typeColour(String type) {
        if (type.equalsIgnoreCase("Budget")) {
            return new Color(22, 163, 74);     // green
        } else if (type.equalsIgnoreCase("Luxury")) {
            return new Color(147, 51, 234);    // purple
        }
        return new Color(2, 132, 199);         // blue for Standard
    }

    // ------------------------------------------------------------------
    // Pictures (also used by Siddhi's dashboard)
    // ------------------------------------------------------------------

    /**
     * A panel showing the destination's picture from the resources folder.
     * If there is no picture yet, it shows the destination's name instead.
     */
    public static JComponent createPicture(Destination destination, int height) {
        Image image = loadImage(destination.getImagePath());

        // An anonymous class that overrides paintComponent to draw the picture
        JPanel picture = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (image == null) {
                    return;
                }
                // Scale the picture so it covers the whole panel, trimming the edges if needed
                double scale = Math.max((double) getWidth() / image.getWidth(null),
                        (double) getHeight() / image.getHeight(null));
                int width = (int) (image.getWidth(null) * scale);
                int pictureHeight = (int) (image.getHeight(null) * scale);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(image, (getWidth() - width) / 2, (getHeight() - pictureHeight) / 2,
                        width, pictureHeight, null);
            }
        };
        picture.setPreferredSize(new Dimension(200, height));
        picture.setBackground(CustomerPanel.LIGHT_TEXT);

        if (image == null) {
            JLabel name = new JLabel(destination.getName() + "  (photo coming soon)");
            name.setFont(new Font("Segoe UI", Font.BOLD, 18));
            name.setForeground(CustomerPanel.DARK);
            picture.setLayout(new GridBagLayout());
            picture.add(name);
        }
        return picture;
    }

    private static Image loadImage(String imagePath) {
        if (imagePath == null || !new File(imagePath).isFile()) {
            return null;
        }
        return new ImageIcon(imagePath).getImage();
    }
}
