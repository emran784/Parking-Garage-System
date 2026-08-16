package parking.model;

import parking.vehicles.Vehicle;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Ties spots, vehicles, and tickets together into an actual workflow:
 * find a spot a vehicle fits in, assign it, issue a ticket, and later
 * process the exit and calculate what's owed. This is where the real
 * business rules live, individual model classes stay focused on
 * representing themselves correctly, not on coordinating with each other.
 */
public class ParkingGarage {

    private final List<ParkingSpot> spots = new ArrayList<>();
    private final Map<String, ParkingTicket> activeTickets = new HashMap<>(); // licensePlate -> ticket

    public void addSpot(ParkingSpot spot) {
        if (spot == null) {
            throw new IllegalArgumentException("Cannot add a null spot.");
        }
        spots.add(spot);
    }

    /**
     * Finds the smallest available spot a vehicle actually fits in,
     * rather than just grabbing the first vacant spot regardless of
     * size. Sorting by spot type first means a motorcycle won't
     * needlessly take up an oversized spot that a truck might need
     * later.
     */
    public Optional<ParkingSpot> findAvailableSpot(Vehicle vehicle) {
        return spots.stream()
            .filter(s -> !s.isOccupied() && s.canFit(vehicle))
            .min(Comparator.comparing(s -> s.getType().ordinal()));
    }

    public ParkingTicket admitVehicle(Vehicle vehicle) {
        if (activeTickets.containsKey(vehicle.getLicensePlate())) {
            throw new IllegalStateException(vehicle.getLicensePlate() + " is already parked in the garage.");
        }

        ParkingSpot spot = findAvailableSpot(vehicle)
            .orElseThrow(() -> new NoSuchElementException(
                "No available spot for a vehicle requiring " + vehicle.getRequiredSpotType()));

        spot.assign(vehicle);
        ParkingTicket ticket = ParkingTicket.issue(vehicle, spot.getSpotId(), vehicle.getEntryTime());
        activeTickets.put(vehicle.getLicensePlate(), ticket);
        return ticket;
    }

    public int processExit(String licensePlate, LocalDateTime exitTime) {
        ParkingTicket ticket = activeTickets.remove(licensePlate);
        if (ticket == null) {
            throw new NoSuchElementException("No active ticket found for plate: " + licensePlate);
        }

        ParkingSpot spot = findSpotById(ticket.spotId())
            .orElseThrow(() -> new IllegalStateException("Ticket references a spot that no longer exists: " + ticket.spotId()));

        Vehicle vehicle = spot.vacate();
        vehicle.recordExit(exitTime);

        long minutesParked = vehicle.getMinutesParked(exitTime);
        return vehicle.calculateFeeCents(minutesParked);
    }

    public List<Vehicle> getVehiclesParkedLongest(LocalDateTime asOf) {
        List<Vehicle> parked = new ArrayList<>();
        for (ParkingTicket ticket : activeTickets.values()) {
            parked.add(ticket.vehicle());
        }
        Collections.sort(parked); // relies on Vehicle's Comparable, orders by entry time
        return parked;
    }

    public long countAvailableSpots() {
        return spots.stream().filter(s -> !s.isOccupied()).count();
    }

    public int getTotalSpotCount() {
        return spots.size();
    }

    private Optional<ParkingSpot> findSpotById(String spotId) {
        return spots.stream().filter(s -> s.getSpotId().equals(spotId)).findFirst();
    }
}
