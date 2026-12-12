package shubhasmita;

import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Lets the customer customize their trip: hotel, transport, number of
 * travellers, number of days and extra activities. Each option shows its
 * price, and the extra cost updates as soon as something changes.
 *
 * Concepts: Swing (radio buttons in a ButtonGroup, check boxes, spinners),
 * event handling, enums (HotelCategory, TransportType) and objects
 * (one TripCustomization object holds the choices).
 */
public class CustomizationPanel extends JPanel {
    private final TripCustomization customization = new TripCustomization();

    // Hotel and transport: radio buttons, so only one of each can be chosen
    private final JRadioButton budgetHotel = new JRadioButton(option("Budget", "included"), true);
    private final JRadioButton standardHotel = new JRadioButton(
            option("Standard", price(TripCustomization.STANDARD_HOTEL_PER_NIGHT) + " / night"));
    private final JRadioButton luxuryHotel = new JRadioButton(
            option("Luxury", price(TripCustomization.LUXURY_HOTEL_PER_NIGHT) + " / night"));
    private final JRadioButton bus = new JRadioButton(option("Bus", "included"), true);
    private final JRadioButton train = new JRadioButton(option("Train", price(TripCustomization.TRAIN_FARE)));
    private final JRadioButton flight = new JRadioButton(option("Flight", price(TripCustomization.FLIGHT_FARE)));

    private final JSpinner travellersSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));

    // Activities: check boxes, so the customer can pick any number of them
    private final JCheckBox sightseeingBox = new JCheckBox(
            option("Sightseeing", price(TripCustomization.SIGHTSEEING_PRICE)));
    private final JCheckBox waterSportsBox = new JCheckBox(
            option("Water sports", price(TripCustomization.WATER_SPORTS_PRICE)));
    private final JCheckBox cruiseBox = new JCheckBox(
            option("Cruise", price(TripCustomization.CRUISE_PRICE)));

    private final JLabel costLabel = new JLabel();
    private Consumer<TripCustomization> changeListener = choices -> { };

    public CustomizationPanel() {
        setLayout(new GridBagLayout());
        setOpaque(false);

        ButtonGroup hotels = new ButtonGroup();
        hotels.add(budgetHotel);
        hotels.add(standardHotel);
        hotels.add(luxuryHotel);
        ButtonGroup transports = new ButtonGroup();
        transports.add(bus);
        transports.add(train);
        transports.add(flight);

        ((JSpinner.DefaultEditor) travellersSpinner.getEditor()).getTextField().setColumns(4);
        ((JSpinner.DefaultEditor) daysSpinner.getEditor()).getTextField().setColumns(4);
        costLabel.setFont(costLabel.getFont().deriveFont(Font.BOLD, 16f));
        costLabel.setForeground(new Color(17, 94, 89));

        addRow(0, "Hotel", true, budgetHotel, standardHotel, luxuryHotel);
        addRow(1, "Transport", true, bus, train, flight);
        addRow(2, "Travellers", false, travellersSpinner);
        addRow(3, "Days", false, daysSpinner);
        addRow(4, "Activities", true, sightseeingBox, waterSportsBox, cruiseBox);
        addRow(5, "", false, costLabel);

        JLabel note = new JLabel("Hotel and transport prices are per person. Activities are per group.");
        note.setForeground(new Color(100, 116, 139));
        addRow(6, "", false, note);

        // Any change updates the customization and the extra cost straight away
        JToggleButton[] options = {budgetHotel, standardHotel, luxuryHotel, bus, train, flight,
                sightseeingBox, waterSportsBox, cruiseBox};
        for (JToggleButton option : options) {
            option.setOpaque(false);
            option.setFocusPainted(false);
            option.addActionListener(e -> updateCustomization());
        }
        travellersSpinner.addChangeListener(e -> updateCustomization());
        daysSpinner.addChangeListener(e -> updateCustomization());

        updateCustomization();   // show the starting cost straight away
    }

    /** Starts the Days box at the package's length (Main.java calls this). */
    public void setDays(int days) {
        daysSpinner.setValue(Math.max(1, Math.min(30, days)));
    }

    /** Main.java uses this to show a live total next to this panel. */
    public void setOnChange(Consumer<TripCustomization> listener) {
        changeListener = listener;
        listener.accept(customization);
    }

    public TripCustomization getCustomization() {
        updateCustomization();
        return customization;
    }

    private void updateCustomization() {
        if (luxuryHotel.isSelected()) {
            customization.setHotel(TripCustomization.HotelCategory.LUXURY);
        } else if (standardHotel.isSelected()) {
            customization.setHotel(TripCustomization.HotelCategory.STANDARD);
        } else {
            customization.setHotel(TripCustomization.HotelCategory.BUDGET);
        }

        if (flight.isSelected()) {
            customization.setTransport(TripCustomization.TransportType.FLIGHT);
        } else if (train.isSelected()) {
            customization.setTransport(TripCustomization.TransportType.TRAIN);
        } else {
            customization.setTransport(TripCustomization.TransportType.BUS);
        }

        customization.setTravellers((Integer) travellersSpinner.getValue());
        customization.setDays((Integer) daysSpinner.getValue());
        customization.setSightseeing(sightseeingBox.isSelected());
        customization.setWaterSports(waterSportsBox.isSelected());
        customization.setCruise(cruiseBox.isSelected());

        costLabel.setText(String.format("Extra cost for your group: ₹%,.0f", customization.calculateExtraCost()));
        changeListener.accept(customization);
    }

    /** One row: a bold title on the left and the options on the right. */
    private void addRow(int row, String title, boolean equalWidths, JComponent... parts) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(10, 0, 10, 18);
        add(label, c);

        JPanel options = equalWidths
                ? new JPanel(new GridLayout(1, parts.length, 12, 0))
                : new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        options.setOpaque(false);
        for (JComponent part : parts) {
            options.add(part);
        }
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        options.setBorder(new EmptyBorder(0, 0, 0, 0));
        add(options, c);
    }

    /** The text of one option: the name in bold and its price underneath. */
    private static String option(String name, String priceText) {
        return "<html><b>" + name + "</b><br><font color='#64748b'>" + priceText + "</font></html>";
    }

    private static String price(double amount) {
        return String.format("+₹%,.0f", amount);
    }
}
