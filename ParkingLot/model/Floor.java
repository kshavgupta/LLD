package ParkingLot.model;

import java.util.HashSet;
import java.util.Set;

public class Floor {
    private final int id;
    private final Set<Spot> spots;

    public Floor(int id) {
        this.id = id;
        this.spots = new HashSet<>();
    }

    public Set<Spot> getSpots() {
        return spots;
    }
}
