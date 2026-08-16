package parking;

import parking.model.ParkingSpot;
import parking.vehicles.*;
import java.time.LocalDateTime;

public class ParkingSpotTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 8, 16, 10, 0);

    @TestRunner.Test
    public void largerSpotCanFitASmallerVehicle() {
        ParkingSpot oversized = new ParkingSpot("A1", SpotType.OVERSIZED);
        Motorcycle m = new Motorcycle("M1", NOW);

        TestRunner.assertTrue(oversized.canFit(m), "An oversized spot should be able to fit a motorcycle");
    }

    @TestRunner.Test
    public void smallerSpotCannotFitALargerVehicle() {
        ParkingSpot compact = new ParkingSpot("B1", SpotType.COMPACT);
        Truck t = new Truck("T1", NOW, 5.0);

        TestRunner.assertFalse(compact.canFit(t), "A compact spot should not be able to fit a truck");
    }

    @TestRunner.Test
    public void assigningToAnOccupiedSpotThrows() {
        ParkingSpot spot = new ParkingSpot("C1", SpotType.STANDARD);
        spot.assign(new Car("CAR1", NOW));

        TestRunner.assertThrows(IllegalStateException.class,
            () -> spot.assign(new Car("CAR2", NOW)),
            "Assigning a vehicle to an already-occupied spot should throw");
    }

    @TestRunner.Test
    public void assigningAnIncompatibleVehicleThrows() {
        ParkingSpot compact = new ParkingSpot("D1", SpotType.COMPACT);

        TestRunner.assertThrows(IllegalArgumentException.class,
            () -> compact.assign(new Truck("T1", NOW, 5.0)),
            "Assigning a truck to a compact spot should throw");
    }

    @TestRunner.Test
    public void vacatingAnEmptySpotThrows() {
        ParkingSpot spot = new ParkingSpot("E1", SpotType.STANDARD);

        TestRunner.assertThrows(IllegalStateException.class,
            spot::vacate,
            "Vacating an already-vacant spot should throw");
    }

    @TestRunner.Test
    public void vacateReturnsTheCorrectVehicleAndClearsTheSpot() {
        ParkingSpot spot = new ParkingSpot("F1", SpotType.STANDARD);
        Car car = new Car("CAR1", NOW);
        spot.assign(car);

        var vacated = spot.vacate();

        TestRunner.assertEquals(car, vacated, "Vacate should return the vehicle that was parked there");
        TestRunner.assertFalse(spot.isOccupied(), "Spot should be unoccupied after vacating");
    }

    public static void main(String[] args) {
        TestRunner.runSuite(ParkingSpotTest.class);
    }
}
