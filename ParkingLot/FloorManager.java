package ParkingLot;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import ParkingLot.exception.FloorNotFoundException;
import ParkingLot.exception.SpotNotFoundException;
import ParkingLot.exception.SpotOccupiedException;
import ParkingLot.model.Floor;
import ParkingLot.model.Spot;
import ParkingLot.model.SpotSize;

public class FloorManager {
    private final int numOfFloors;
    private final Map<Integer, Spot> spotMapping;
    private final Map<Integer, Floor> floorMapping;

    public FloorManager(int numOfFloors) {
        this.numOfFloors = numOfFloors;
        this.spotMapping = new HashMap<>();
        this.floorMapping = new HashMap<>();
        createFloors(numOfFloors);
    }

    public void addSpot(int floorNumber, int spotId, SpotSize spotSize) {
        if(!floorMapping.containsKey(floorNumber)) {
            throw new FloorNotFoundException("Floor: " + floorNumber + " doesn't exist");
        }
        if(spotMapping.containsKey(spotId)) {
            throw new IllegalArgumentException("Spot: " + spotId + " already exists");
        }
        Spot spot = new Spot(spotId, spotSize);
        floorMapping.get(floorNumber).getSpots().add(spot);
        spotMapping.put(spotId, spot);
    }

    public void removeSpot(int floorNumber, int spotId) {
        if(!spotMapping.containsKey(spotId)) {
            throw new SpotNotFoundException("Spot doesn't exist with spotId: " + spotId);
        }
        if(!spotMapping.get(spotId).isAvailable()) {
            throw new SpotOccupiedException("Occupied spot: " + spotId + " can't be removed");
        }
        floorMapping.get(floorNumber).getSpots().remove(spotMapping.get(spotId));
        spotMapping.remove(spotId);
    }

    public Set<Spot> getSpots(int floorNumber) {
        if(!floorMapping.containsKey(floorNumber)) {
            throw new FloorNotFoundException("Floor: " + floorNumber + " doesn't exist");
        }
        return floorMapping.get(floorNumber).getSpots();
    }

    private void createFloors(int numOfFloors) {
        for(int id = 0; id < numOfFloors; id++) {
            floorMapping.put(id, new Floor(id));
        }
    }
}
