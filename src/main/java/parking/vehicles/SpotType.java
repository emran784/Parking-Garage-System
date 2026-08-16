package parking.vehicles;

/**
 * Ordered smallest to largest on purpose, a larger spot type can
 * always accommodate a vehicle that needs a smaller one, letting
 * ParkingGarage's spot-assignment logic use this ordering directly
 * instead of a separate compatibility table.
 */
public enum SpotType {
    COMPACT,
    STANDARD,
    OVERSIZED
}
