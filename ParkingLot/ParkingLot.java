package ParkingLot;

import ParkingLot.exception.ParkingLotFullException;
import ParkingLot.exception.VehicleAlreadyParkedException;
import ParkingLot.exception.VehicleNotFoundException;
import ParkingLot.model.Spot;
import ParkingLot.model.SpotSize;
import ParkingLot.model.Vehicle;
import ParkingLot.strategy.FareStrategy;
import ParkingLot.model.Ticket;

import java.util.Map;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Set;

public class ParkingLot {
    private final int numOfFloors;
    private final FloorManager floorManager;
    private final FareStrategy fareStrategy;
    private final Map<String, Ticket> activeTickets;

    public ParkingLot(int numOfFloors, FareStrategy fareStrategy) {
        this.numOfFloors = numOfFloors;
        this.floorManager = new FloorManager(numOfFloors);
        this.fareStrategy = fareStrategy;
        this.activeTickets = new HashMap<>();
    }

    public void addSpot(int floorNumber, int spotId, SpotSize size) {
        floorManager.addSpot(floorNumber, spotId, size);
    }

    public void removeSpot(int floorNumber, int spotId) {
        floorManager.removeSpot(floorNumber, spotId);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        if(activeTickets.containsKey(vehicle.getLicensePlate())) {
            throw new VehicleAlreadyParkedException(
                "Vehicle " + vehicle.getLicensePlate() + " is already parked");
        }
        for(int i = 0; i < numOfFloors; i++) {
            for(Spot spot: floorManager.getSpots(i)) {
                if(spot.canFit(vehicle)) {
                    spot.setVehicle(vehicle);
                    Ticket ticket = new Ticket(LocalDateTime.now(), vehicle, spot);
                    activeTickets.put(vehicle.getLicensePlate(), ticket);
                    return ticket;
                }
            }
        }
        throw new ParkingLotFullException("Parking Lot is full");
    }

    public int unparkVehicle(String licensePlate) {
        Ticket ticket = activeTickets.get(licensePlate);
        if(ticket == null) {
            throw new VehicleNotFoundException(
                "No active ticket for vehicle: " + licensePlate);
        }
        ticket.setExitTime(LocalDateTime.now());
        ticket.getSpot().setVehicle(null);
        activeTickets.remove(licensePlate);
        return fareStrategy.calculateFees(ticket);
    }

    public Map<SpotSize, Integer> getAvailability(int floorNumber) {
        Set<Spot> spots = floorManager.getSpots(floorNumber);
        Map<SpotSize, Integer> freeSpotsBySize = new HashMap<>();
        for (SpotSize size : SpotSize.values()) {
            freeSpotsBySize.put(size, 0);
        }
        for(Spot spot: spots) {
            if (spot.isAvailable()) {
                freeSpotsBySize.merge(spot.getSpotSize(), 1, Integer::sum);
            }
        }
        return freeSpotsBySize;
    }

}
