package parking.model;

import parking.vehicles.SpotType;
import parking.vehicles.Vehicle;

/**
 * A physical spot in the garage. Encapsulates its own occupied/vacant
 * state and enforces the transition rules itself (can't assign a
 * vehicle to an already-occupied spot, can't vacate an already-empty
 * one), rather than trusting calling code to check first.
 */
public class ParkingSpot {

    private final String spotId;
    private final SpotType type;
    private Vehicle occupant;

    public ParkingSpot(String spotId, SpotType type) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Spot ID cannot be null or blank.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Spot type cannot be null.");
        }
        this.spotId = spotId;
        this.type = type;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    /**
     * A spot can hold a vehicle needing its own type or anything
     * smaller, an OVERSIZED spot can hold a Car, but a COMPACT spot
     * can't hold a Truck. Relies on SpotType's declared enum order
     * (COMPACT < STANDARD < OVERSIZED) rather than a separate
     * compatibility table that could drift out of sync.
     */
    public boolean canFit(Vehicle vehicle) {
        return type.ordinal() >= vehicle.getRequiredSpotType().ordinal();
    }

    public void assign(Vehicle vehicle) {
        if (isOccupied()) {
            throw new IllegalStateException("Spot " + spotId + " is already occupied.");
        }
        if (!canFit(vehicle)) {
            throw new IllegalArgumentException(
                String.format("Spot %s (%s) cannot fit a vehicle requiring %s.", spotId, type, vehicle.getRequiredSpotType())
            );
        }
        this.occupant = vehicle;
    }

    public Vehicle vacate() {
        if (!isOccupied()) {
            throw new IllegalStateException("Spot " + spotId + " is already vacant.");
        }
        Vehicle leaving = occupant;
        occupant = null;
        return leaving;
    }

    public String getSpotId() {
        return spotId;
    }

    public SpotType getType() {
        return type;
    }

    public Vehicle getOccupant() {
        return occupant;
    }

    @Override
    public String toString() {
        return String.format("Spot %s (%s): %s", spotId, type, isOccupied() ? occupant.getLicensePlate() : "vacant");
    }
}
