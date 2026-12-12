package shubhasmita;

import javax.swing.*;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class CustomizationPanel extends JPanel {
    private final TripCustomization customization = new TripCustomization();
    private final JComboBox<TripCustomization.HotelCategory> hotelBox =
            new JComboBox<>(TripCustomization.HotelCategory.values());
    private final JComboBox<TripCustomization.TransportType> transportBox =
            new JComboBox<>(TripCustomization.TransportType.values());
    private final JSpinner travellersSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JCheckBox sightseeingBox = new JCheckBox("Sightseeing");
    private final JCheckBox waterSportsBox = new JCheckBox("Water sports");
    private final JCheckBox cruiseBox = new JCheckBox("Cruise");
    private final JLabel costLabel = new JLabel("Extra cost: Rs 0");

    public CustomizationPanel() {
        setLayout(new GridLayout(7, 2, 8, 8));
        add(new JLabel("Hotel"));
        add(hotelBox);
        add(new JLabel("Transport"));
        add(transportBox);
        add(new JLabel("Travellers"));
        add(travellersSpinner);
        add(new JLabel("Days"));
        add(daysSpinner);
        add(sightseeingBox);
        add(waterSportsBox);
        add(cruiseBox);
        add(costLabel);

        hotelBox.addActionListener(e -> updateCustomization());
        transportBox.addActionListener(e -> updateCustomization());
        ChangeListener changeListener = e -> updateCustomization();
        travellersSpinner.addChangeListener(changeListener);
        daysSpinner.addChangeListener(changeListener);
        sightseeingBox.addActionListener(e -> updateCustomization());
        waterSportsBox.addActionListener(e -> updateCustomization());
        cruiseBox.addActionListener(e -> updateCustomization());
    }

    private void updateCustomization() {
        customization.setHotel((TripCustomization.HotelCategory) hotelBox.getSelectedItem());
        customization.setTransport((TripCustomization.TransportType) transportBox.getSelectedItem());
        customization.setTravellers((Integer) travellersSpinner.getValue());
        customization.setDays((Integer) daysSpinner.getValue());
        customization.setSightseeing(sightseeingBox.isSelected());
        customization.setWaterSports(waterSportsBox.isSelected());
        customization.setCruise(cruiseBox.isSelected());
        costLabel.setText("Extra cost: Rs " + (long) customization.calculateExtraCost());
    }

    public TripCustomization getCustomization() {
        updateCustomization();
        return customization;
    }
}
