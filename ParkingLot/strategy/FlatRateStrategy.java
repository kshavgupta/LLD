package ParkingLot.strategy;

import java.time.Duration;

import ParkingLot.model.Ticket;

public class FlatRateStrategy implements FareStrategy{
    private int fixedRatePerHour;

    public FlatRateStrategy(int fixedRatePerHour) {
        this.fixedRatePerHour = fixedRatePerHour;
    }
    
    @Override
    public Integer calculateFees(Ticket ticket) {
        long totalHours = Duration.between(ticket.getEntryTime(), ticket.getExitTime()).toHours();
        if(totalHours == 0) totalHours = 1;
        return fixedRatePerHour * (int)totalHours;
    }
}
