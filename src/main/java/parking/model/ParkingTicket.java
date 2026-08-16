package parking.model;

import parking.vehicles.Vehicle;
import java.time.LocalDateTime;

/**
 * An immutable record of one parking transaction, issued on entry,
 * finalized on exit. Used a record here since this is purely a data
 * holder with validated construction and no independent behavior,
 * where a class genuinely needs to protect mutable internal state
 * (like ParkingSpot or Vehicle), it's a full class instead.
 */
public record ParkingTicket(String ticketId, Vehicle vehicle, String spotId, LocalDateTime issuedAt) {

    private static int totalTicketsIssued = 0;

    public ParkingTicket {
        if (vehicle == null) {
            throw new IllegalArgumentException("Ticket must reference a vehicle.");
        }
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Ticket must reference a spot.");
        }
        if (issuedAt == null) {
            throw new IllegalArgumentException("Issue time cannot be null.");
        }
    }

    public static ParkingTicket issue(Vehicle vehicle, String spotId, LocalDateTime issuedAt) {
        totalTicketsIssued++;
        return new ParkingTicket("T-" + totalTicketsIssued, vehicle, spotId, issuedAt);
    }

    public static int getTotalTicketsIssued() {
        return totalTicketsIssued;
    }
}
