package ParkingLot.exception;

public class SpotOccupiedException extends RuntimeException {
    public SpotOccupiedException(String message) {
        super(message);
    }
}
