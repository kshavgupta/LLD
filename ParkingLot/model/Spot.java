package ParkingLot.model;

public class Spot {
    private final int id;
    private final SpotSize spotSize;
    private Vehicle vehicle;

    public Spot(int id, SpotSize spotSize) {
        this.id = id;
        this.spotSize = spotSize;
    }

    public int getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public SpotSize getSpotSize() {
        return spotSize;
    }

    public boolean isAvailable() {
        return vehicle == null;
    }

    public boolean canFit(Vehicle vehicle) {
        return isAvailable()
            && vehicle.getType().getCompatibleSpots().contains(spotSize);
    }
}
