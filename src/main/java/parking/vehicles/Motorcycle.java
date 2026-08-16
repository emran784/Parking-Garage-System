package parking.vehicles;

import java.time.LocalDateTime;

public class Motorcycle extends Vehicle {

    public Motorcycle(String licensePlate, LocalDateTime entryTime) {
        super(licensePlate, entryTime);
    }

    @Override
    public SpotType getRequiredSpotType() {
        return SpotType.COMPACT;
    }

    @Override
    public int calculateFeeCents(long minutesParked) {
        // Flat, low hourly rate, motorcycles take up the least space
        // and the garage prices accordingly.
        long hours = (long) Math.ceil(minutesParked / 60.0);
        return (int) Math.max(1, hours) * 150;
    }
}
