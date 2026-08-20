package ParkingLot.model;

import java.time.LocalDateTime;

public class Ticket {
    private static int counter = 0;
    private int id;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Vehicle vehicle;
    private Spot spot;

    public Ticket(LocalDateTime entryTime, Vehicle vehicle, Spot spot) {
        this.id = counter++;
        this.entryTime = entryTime;
        this.vehicle = vehicle;
        this.spot = spot;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Spot getSpot() {
        return spot;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }
}
