package parking.vehicles;

/**
 * Any vehicle that can be parked and needs to be billed for it.
 * Kept separate from the Vehicle class hierarchy itself so billing
 * behavior is defined by a contract, not tied to inheriting from a
 * particular base class. A future type that needs custom billing logic
 * without fitting neatly into the Vehicle hierarchy could still
 * implement this on its own.
 */
public interface Payable {
    /**
     * @param minutesParked total time parked, in minutes
     * @return the fee owed, in cents
     */
    int calculateFeeCents(long minutesParked);
}
