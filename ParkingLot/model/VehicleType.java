package ParkingLot.model;

import java.util.List;

public enum VehicleType {
    BIKE(List.of(SpotSize.SMALL)),
    CAR(List.of(SpotSize.MEDIUM, SpotSize.LARGE)),
    TRUCK(List.of(SpotSize.LARGE));

    private final List<SpotSize> compatibleSpots;

    VehicleType(List<SpotSize> compatibleSpots) {
        this.compatibleSpots = compatibleSpots;
    }

    public List<SpotSize> getCompatibleSpots() {
        return compatibleSpots;
    }
}
