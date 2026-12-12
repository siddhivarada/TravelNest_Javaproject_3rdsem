
package shreyali;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.io.File;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;

public class DestinationPanel extends JPanel {

    private final PackageManager packageManager;

    private final DefaultListModel<Destination> destinationModel =
            new DefaultListModel<>();

    private final DefaultListModel<TravelPackage> packageModel =
            new DefaultListModel<>();

    private final JList<Destination> destinationList =
            new JList<>(destinationModel);

    private final JList<TravelPackage> packageList =
            new JList<>(packageModel);

    private final JLabel imageLabel = new JLabel();

    private final JLabel descriptionLabel =
            new JLabel("Select a destination to see its details.");

    private final JLabel selectionLabel =
            new JLabel("No package selected.");

    private Consumer<TravelPackage> packageSelectionListener;

    private TravelPackage selectedPackage;

    public DestinationPanel(PackageManager packageManager) {
        this(packageManager, null);
    }

    public DestinationPanel(PackageManager packageManager,
            Consumer<TravelPackage> packageSelectionListener) {

        if (packageManager == null) {
            throw new IllegalArgumentException(
                    "PackageManager cannot be null.");
        }

        this.packageManager = packageManager;
        this.packageSelectionListener = packageSelectionListener;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Explore destinations"), BorderLayout.NORTH);

        destinationList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        packageList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        imageLabel.setPreferredSize(new Dimension(240, 150));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);

        JPanel detailsPanel = new JPanel(new BorderLayout(8, 8));
        detailsPanel.add(imageLabel, BorderLayout.NORTH);

        JPanel packagePanel = new JPanel(new BorderLayout(5, 5));

        packagePanel.add(
                new JLabel("Available packages"), BorderLayout.NORTH);

        packagePanel.add(
                new JScrollPane(packageList), BorderLayout.CENTER);

        JButton chooseButton = new JButton("Choose package");

        chooseButton.addActionListener(event -> choosePackage());

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        bottomPanel.add(selectionLabel, BorderLayout.CENTER);
        bottomPanel.add(chooseButton, BorderLayout.EAST);

        packagePanel.add(bottomPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.add(descriptionLabel, BorderLayout.NORTH);
        rightPanel.add(packagePanel, BorderLayout.CENTER);

        detailsPanel.add(rightPanel, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(destinationList),
                detailsPanel);

        splitPane.setResizeWeight(0.25);

        add(splitPane, BorderLayout.CENTER);

        destinationList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showDestination(destinationList.getSelectedValue());
            }
        });

        packageList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {

                selectedPackage = packageList.getSelectedValue();

                if (selectedPackage == null) {
                    selectionLabel.setText("No package selected.");
                } else {
                    selectionLabel.setText(
                            "Selected: " + selectedPackage.getName());
                }
            }
        });

        refreshDestinations();
    }

    public TravelPackage getSelectedPackage() {
        return selectedPackage;
    }

    public void setPackageSelectionListener(
            Consumer<TravelPackage> listener) {
        packageSelectionListener = listener;
    }

    private void refreshDestinations() {

        destinationModel.clear();

        for (Destination destination : packageManager.getDestinations()) {
            destinationModel.addElement(destination);
        }

        if (!destinationModel.isEmpty()) {
            destinationList.setSelectedIndex(0);
        }
    }

    private void showDestination(Destination destination) {

        packageModel.clear();
        selectedPackage = null;

        selectionLabel.setText("No package selected.");

        if (destination == null) {
            descriptionLabel.setText(
                    "Select a destination to see its details.");

            imageLabel.setIcon(null);
            imageLabel.setText("");

            return;
        }

        descriptionLabel.setText(
                "<html><b>" + destination.getName() + "</b> - "
                + destination.getDescription()
                + "<br>" + destination.getCategory()
                + " | " + destination.getLocation()
                + "</html>");

        showImage(destination.getImagePath());

        for (TravelPackage travelPackage :
                packageManager.getPackagesForDestination(destination)) {

            packageModel.addElement(travelPackage);
        }
    }

    private void showImage(String imagePath) {

        imageLabel.setIcon(null);
        imageLabel.setText("");

        if (imagePath == null || imagePath.trim().isEmpty()) {
            return;
        }

        File imageFile = new File(imagePath);

        if (!imageFile.isFile()) {
            return;
        }

        ImageIcon original = new ImageIcon(imageFile.getPath());

        Image scaledImage = original.getImage().getScaledInstance(
                240, 150, Image.SCALE_SMOOTH);

        imageLabel.setIcon(new ImageIcon(scaledImage));
    }

    private void choosePackage() {

        if (selectedPackage == null) {
            JOptionPane.showMessageDialog(
                    this, "Select a travel package first.");
            return;
        }

        selectionLabel.setText(
                "Chosen: " + selectedPackage.getName());

        if (packageSelectionListener != null) {
            packageSelectionListener.accept(selectedPackage);
        }
    }
}
