package ParkingLot.strategy;

import ParkingLot.model.Ticket;

public interface FareStrategy {
    Integer calculateFees(Ticket ticket);
}
