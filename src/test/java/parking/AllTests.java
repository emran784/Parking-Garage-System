package parking;

public class AllTests {
    public static void main(String[] args) {
        TestRunner.runSuite(VehicleTest.class);
        TestRunner.runSuite(ParkingSpotTest.class);
        TestRunner.runSuite(ParkingGarageTest.class);
        TestRunner.printSummary();
    }
}
