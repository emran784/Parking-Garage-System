package parking.vehicles;

import java.time.LocalDateTime;

public class Car extends Vehicle {

    public Car(String licensePlate, LocalDateTime entryTime) {
        super(licensePlate, entryTime);
    }

    @Override
    public SpotType getRequiredSpotType() {
        return SpotType.STANDARD;
    }

    @Override
    public int calculateFeeCents(long minutesParked) {
        long hours = (long) Math.ceil(minutesParked / 60.0);
        return (int) Math.max(1, hours) * 300;
    }
}
