package parking.vehicles;

import java.time.LocalDateTime;

/**
 * Abstract base for anything that can park in the garage. Shared state
 * (plate, entry time) and validation live here; how much space a
 * vehicle needs and how it's billed are left abstract, decisions that
 * belong to the specific vehicle type, not to a shared if/else chain
 * checking "what kind of vehicle is this" scattered across the codebase.
 *
 * Implements both Comparable (ordering by entry time, useful for a
 * "who's been here longest" report) and Payable (billing), showing two
 * different ways a class can pick up behavior: one through the abstract
 * class it extends, one through an interface it implements independently
 * of that hierarchy.
 */
public abstract class Vehicle implements Comparable<Vehicle>, Payable {

    private static int totalVehiclesParked = 0;

    private final String licensePlate;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;

    protected Vehicle(String licensePlate, LocalDateTime entryTime) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("License plate cannot be null or blank.");
        }
        if (entryTime == null) {
            throw new IllegalArgumentException("Entry time cannot be null.");
        }
        this.licensePlate = licensePlate.trim().toUpperCase();
        this.entryTime = entryTime;
        totalVehiclesParked++;
    }

    /**
     * Which spot size this vehicle needs. Left abstract so each
     * subclass answers for itself, adding a new vehicle type later
     * means adding a new subclass, not editing a shared switch statement.
     */
    public abstract SpotType getRequiredSpotType();

    public String getLicensePlate() {
        return licensePlate;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public boolean hasExited() {
        return exitTime != null;
    }

    public void recordExit(LocalDateTime exitTime) {
        if (this.exitTime != null) {
            throw new IllegalStateException("Exit was already recorded for " + licensePlate);
        }
        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Exit time cannot be before entry time.");
        }
        this.exitTime = exitTime;
    }

    public long getMinutesParked(LocalDateTime asOf) {
        LocalDateTime end = hasExited() ? exitTime : asOf;
        return java.time.Duration.between(entryTime, end).toMinutes();
    }

    public static int getTotalVehiclesParked() {
        return totalVehiclesParked;
    }

    @Override
    public int compareTo(Vehicle other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare to null.");
        }
        return this.entryTime.compareTo(other.entryTime);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vehicle other = (Vehicle) obj;
        // Same plate, same entry time, treated as the same parking event,
        // this allows the same physical vehicle to park again later
        // (a new entryTime) without colliding with its earlier visit.
        return this.licensePlate.equals(other.licensePlate) && this.entryTime.equals(other.entryTime);
    }

    @Override
    public int hashCode() {
        return licensePlate.hashCode() * 31 + entryTime.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s [%s] entered %s", licensePlate, getClass().getSimpleName(), entryTime);
    }
}
