package parking.vehicles;

import java.time.LocalDateTime;

public class Truck extends Vehicle {

    private final double weightTons;

    public Truck(String licensePlate, LocalDateTime entryTime, double weightTons) {
        super(licensePlate, entryTime);
        if (weightTons <= 0) {
            throw new IllegalArgumentException("Weight must be positive.");
        }
        this.weightTons = weightTons;
    }

    @Override
    public SpotType getRequiredSpotType() {
        return SpotType.OVERSIZED;
    }

    @Override
    public int calculateFeeCents(long minutesParked) {
        long hours = (long) Math.ceil(minutesParked / 60.0);
        // Heavier trucks pay a bit more per hour on top of the base
        // rate, reflecting the larger footprint and wear on the space.
        int baseRateCents = 500;
        int weightSurchargeCents = weightTons > 10 ? 100 : 0;
        return (int) Math.max(1, hours) * (baseRateCents + weightSurchargeCents);
    }

    public double getWeightTons() {
        return weightTons;
    }
}
