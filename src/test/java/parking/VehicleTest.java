package parking;

import parking.vehicles.*;
import java.time.LocalDateTime;

public class VehicleTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 8, 16, 10, 0);

    @TestRunner.Test
    public void eachVehicleTypeRequiresTheCorrectSpotType() {
        Motorcycle m = new Motorcycle("ABC123", NOW);
        Car c = new Car("DEF456", NOW);
        Truck t = new Truck("GHI789", NOW, 8.0);

        TestRunner.assertEquals(SpotType.COMPACT, m.getRequiredSpotType(), "Motorcycle should require a compact spot");
        TestRunner.assertEquals(SpotType.STANDARD, c.getRequiredSpotType(), "Car should require a standard spot");
        TestRunner.assertEquals(SpotType.OVERSIZED, t.getRequiredSpotType(), "Truck should require an oversized spot");
    }

    @TestRunner.Test
    public void feeCalculationRoundsUpToTheNextHour() {
        Car c = new Car("DEF456", NOW);
        // 61 minutes should round up to 2 billable hours, not 1
        int fee = c.calculateFeeCents(61);
        TestRunner.assertEquals(600, fee, "61 minutes should round up to 2 hours at 300 cents/hour");
    }

    @TestRunner.Test
    public void heavyTruckPaysASurcharge() {
        Truck light = new Truck("LIGHT1", NOW, 5.0);
        Truck heavy = new Truck("HEAVY1", NOW, 15.0);

        int lightFee = light.calculateFeeCents(60);
        int heavyFee = heavy.calculateFeeCents(60);

        TestRunner.assertTrue(heavyFee > lightFee, "A truck over 10 tons should pay more than a lighter truck for the same duration");
    }

    @TestRunner.Test
    public void blankLicensePlateIsRejected() {
        TestRunner.assertThrows(IllegalArgumentException.class,
            () -> new Car("   ", NOW),
            "Blank license plate should be rejected");
    }

    @TestRunner.Test
    public void negativeTruckWeightIsRejected() {
        TestRunner.assertThrows(IllegalArgumentException.class,
            () -> new Truck("PLATE1", NOW, -5.0),
            "Negative truck weight should be rejected");
    }

    @TestRunner.Test
    public void recordingExitTwiceThrows() {
        Car c = new Car("DEF456", NOW);
        c.recordExit(NOW.plusHours(1));

        TestRunner.assertThrows(IllegalStateException.class,
            () -> c.recordExit(NOW.plusHours(2)),
            "Recording exit a second time should throw");
    }

    @TestRunner.Test
    public void exitBeforeEntryIsRejected() {
        Car c = new Car("DEF456", NOW);
        TestRunner.assertThrows(IllegalArgumentException.class,
            () -> c.recordExit(NOW.minusMinutes(5)),
            "Exit time before entry time should be rejected");
    }

    @TestRunner.Test
    public void compareToOrdersByEntryTime() {
        Car early = new Car("EARLY1", NOW);
        Car late = new Car("LATE1", NOW.plusHours(2));

        TestRunner.assertTrue(early.compareTo(late) < 0, "Vehicle that entered earlier should sort first");
        TestRunner.assertTrue(late.compareTo(early) > 0, "Vehicle that entered later should sort after");
    }

    @TestRunner.Test
    public void polymorphicFeeCalculationDiffersByType() {
        // The actual point of the abstract method + interface combo:
        // iterate a mixed list and get correct type-specific billing
        // through the same Payable interface, no instanceof required.
        Vehicle[] vehicles = { new Motorcycle("M1", NOW), new Car("C1", NOW), new Truck("T1", NOW, 5.0) };
        int[] expectedFees = { 150, 300, 500 }; // for exactly 1 hour each

        for (int i = 0; i < vehicles.length; i++) {
            TestRunner.assertEquals(expectedFees[i], vehicles[i].calculateFeeCents(60),
                "Fee mismatch for " + vehicles[i].getClass().getSimpleName());
        }
    }

    public static void main(String[] args) {
        TestRunner.runSuite(VehicleTest.class);
    }
}
