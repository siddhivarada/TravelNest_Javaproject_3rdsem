package shubhasmita;

import java.io.Serializable;

public class TripCustomization implements Serializable {
    public enum HotelCategory {
        BUDGET,
        STANDARD,
        LUXURY
    }

    public enum TransportType {
        BUS,
        TRAIN,
        FLIGHT
    }

    private HotelCategory hotel;
    private TransportType transport;
    private int travellers;
    private int days;
    private boolean sightseeing;
    private boolean waterSports;
    private boolean cruise;

    public TripCustomization() {
        this(HotelCategory.BUDGET, TransportType.BUS, 1, 1);
    }

    public TripCustomization(HotelCategory hotel, TransportType transport, int travellers, int days) {
        this.hotel = hotel;
        this.transport = transport;
        this.travellers = travellers;
        this.days = days;
    }

    public HotelCategory getHotel() { return hotel; }
    public void setHotel(HotelCategory hotel) { this.hotel = hotel; }
    public TransportType getTransport() { return transport; }
    public void setTransport(TransportType transport) { this.transport = transport; }
    public int getTravellers() { return travellers; }
    public void setTravellers(int travellers) { this.travellers = Math.max(1, travellers); }
    public int getDays() { return days; }
    public void setDays(int days) { this.days = Math.max(1, days); }
    public boolean isSightseeing() { return sightseeing; }
    public void setSightseeing(boolean sightseeing) { this.sightseeing = sightseeing; }
    public boolean isWaterSports() { return waterSports; }
    public void setWaterSports(boolean waterSports) { this.waterSports = waterSports; }
    public boolean isCruise() { return cruise; }
    public void setCruise(boolean cruise) { this.cruise = cruise; }

    public double calculateExtraCost() {
        double hotelCost = 0;
        if (hotel == HotelCategory.STANDARD) hotelCost = 1000;
        if (hotel == HotelCategory.LUXURY) hotelCost = 2500;

        double transportCost = 0;
        if (transport == TransportType.TRAIN) transportCost = 800;
        if (transport == TransportType.FLIGHT) transportCost = 3000;

        double activityCost = 0;
        if (sightseeing) activityCost += 500;
        if (waterSports) activityCost += 1500;
        if (cruise) activityCost += 2000;

        return travellers * days * hotelCost
                + travellers * transportCost
                + activityCost;
    }

    public double calculateExtraCost(int days) {
        int oldDays = this.days;
        this.days = Math.max(1, days);
        double cost = calculateExtraCost();
        this.days = oldDays;
        return cost;
    }
}
