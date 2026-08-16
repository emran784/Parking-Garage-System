package parking;

import parking.model.*;
import parking.vehicles.*;
import java.time.LocalDateTime;
import java.util.List;

public class ParkingGarageTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 8, 16, 10, 0);

    private ParkingGarage buildGarage() {
        ParkingGarage garage = new ParkingGarage();
        garage.addSpot(new ParkingSpot("C1", SpotType.COMPACT));
        garage.addSpot(new ParkingSpot("S1", SpotType.STANDARD));
        garage.addSpot(new ParkingSpot("O1", SpotType.OVERSIZED));
        return garage;
    }

    @TestRunner.Test
    public void admittingAVehicleAssignsItToACompatibleSpot() {
        ParkingGarage garage = buildGarage();
        Car car = new Car("CAR1", NOW);

        ParkingTicket ticket = garage.admitVehicle(car);

        TestRunner.assertEquals("S1", ticket.spotId(), "Car should be assigned to the standard spot");
    }

    @TestRunner.Test
    public void admittingTheSameVehicleTwiceThrows() {
        ParkingGarage garage = buildGarage();
        Car car = new Car("CAR1", NOW);
        garage.admitVehicle(car);

        TestRunner.assertThrows(IllegalStateException.class,
            () -> garage.admitVehicle(car),
            "Admitting the same vehicle twice without an exit in between should throw");
    }

    @TestRunner.Test
    public void admittingWithNoAvailableSpotThrows() {
        ParkingGarage garage = new ParkingGarage();
        garage.addSpot(new ParkingSpot("C1", SpotType.COMPACT));
        garage.admitVehicle(new Motorcycle("M1", NOW)); // fills the only spot

        TestRunner.assertThrows(java.util.NoSuchElementException.class,
            () -> garage.admitVehicle(new Motorcycle("M2", NOW)),
            "Admitting a vehicle with no available compatible spot should throw");
    }

    @TestRunner.Test
    public void exitingProcessesFeeAndFreesTheSpot() {
        ParkingGarage garage = buildGarage();
        Car car = new Car("CAR1", NOW);
        garage.admitVehicle(car);

        int fee = garage.processExit("CAR1", NOW.plusHours(2));

        TestRunner.assertEquals(600, fee, "2 hours at 300 cents/hour should be a 600 cent fee");
        TestRunner.assertEquals(3L, garage.countAvailableSpots(), "All 3 spots should be available again after the only vehicle exits");
    }

    @TestRunner.Test
    public void exitingAVehicleNotInTheGarageThrows() {
        ParkingGarage garage = buildGarage();

        TestRunner.assertThrows(java.util.NoSuchElementException.class,
            () -> garage.processExit("NEVERHERE", NOW),
            "Processing exit for a plate that was never admitted should throw");
    }

    @TestRunner.Test
    public void smallVehicleDoesNotConsumeALargerSpotUnnecessarily() {
        // A motorcycle should get the compact spot, not the oversized
        // one, even though it could technically fit there too, this
        // preserves the oversized spot for something that actually
        // needs it.
        ParkingGarage garage = buildGarage();
        ParkingTicket ticket = garage.admitVehicle(new Motorcycle("M1", NOW));

        TestRunner.assertEquals("C1", ticket.spotId(), "Motorcycle should be assigned the compact spot, not a larger one");
    }

    @TestRunner.Test
    public void vehiclesParkedLongestAreOrderedByEntryTime() {
        ParkingGarage garage = new ParkingGarage();
        garage.addSpot(new ParkingSpot("C1", SpotType.COMPACT));
        garage.addSpot(new ParkingSpot("C2", SpotType.COMPACT));
        garage.addSpot(new ParkingSpot("C3", SpotType.COMPACT));

        garage.admitVehicle(new Motorcycle("LATE1", NOW.plusHours(2)));
        garage.admitVehicle(new Motorcycle("EARLY1", NOW));
        garage.admitVehicle(new Motorcycle("MID1", NOW.plusHours(1)));

        List<Vehicle> ordered = garage.getVehiclesParkedLongest(NOW.plusHours(3));

        TestRunner.assertEquals("EARLY1", ordered.get(0).getLicensePlate(), "Earliest-entered vehicle should be first");
        TestRunner.assertEquals("LATE1", ordered.get(2).getLicensePlate(), "Latest-entered vehicle should be last");
    }

    public static void main(String[] args) {
        TestRunner.runSuite(ParkingGarageTest.class);
    }
}
