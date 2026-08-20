package ParkingLot.strategy;

import java.time.Duration;
import java.util.Map;

import ParkingLot.model.Ticket;
import ParkingLot.model.VehicleType;

public class VehicleBasedFareStrategy implements FareStrategy{
    private Map<VehicleType,Integer> rateMap;

    public VehicleBasedFareStrategy (Map<VehicleType,Integer> rateMap) {
        this.rateMap = rateMap;
    }

    @Override
    public Integer calculateFees(Ticket ticket) {
        long totalHours = Duration.between(ticket.getEntryTime(), ticket.getExitTime()).toHours();
        if(totalHours == 0) totalHours = 1;
        int rate = rateMap.get(ticket.getVehicle().getType());
        return rate * (int)totalHours;
    }
}
