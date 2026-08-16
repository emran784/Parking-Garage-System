package parking;

import parking.model.*;
import parking.vehicles.*;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        ParkingGarage garage = new ParkingGarage();
        garage.addSpot(new ParkingSpot("C1", SpotType.COMPACT));
        garage.addSpot(new ParkingSpot("S1", SpotType.STANDARD));
        garage.addSpot(new ParkingSpot("S2", SpotType.STANDARD));
        garage.addSpot(new ParkingSpot("O1", SpotType.OVERSIZED));

        LocalDateTime entryTime = LocalDateTime.of(2026, 8, 16, 9, 0);

        Car car = new Car("XYZ789", entryTime);
        Motorcycle bike = new Motorcycle("BIKE01", entryTime.plusMinutes(15));
        Truck truck = new Truck("BIGRIG1", entryTime.plusMinutes(30), 12.5);

        ParkingTicket carTicket = garage.admitVehicle(car);
        ParkingTicket bikeTicket = garage.admitVehicle(bike);
        ParkingTicket truckTicket = garage.admitVehicle(truck);

        System.out.println("Issued tickets:");
        System.out.println("  " + carTicket);
        System.out.println("  " + bikeTicket);
        System.out.println("  " + truckTicket);

        System.out.println("\nAvailable spots: " + garage.countAvailableSpots() + " / " + garage.getTotalSpotCount());

        System.out.println("\nVehicles ordered by how long they've been parked:");
        for (Vehicle v : garage.getVehiclesParkedLongest(entryTime.plusHours(3))) {
            System.out.println("  " + v);
        }

        LocalDateTime exitTime = entryTime.plusHours(2).plusMinutes(45);
        int carFee = garage.processExit("XYZ789", exitTime);
        System.out.printf("%nCar exited after ~2h45m, fee: $%.2f%n", carFee / 100.0);

        int truckFee = garage.processExit("BIGRIG1", exitTime);
        System.out.printf("Heavy truck exited, fee: $%.2f (includes weight surcharge)%n", truckFee / 100.0);

        System.out.println("\nTotal vehicles ever parked: " + Vehicle.getTotalVehiclesParked());
        System.out.println("Total tickets ever issued: " + ParkingTicket.getTotalTicketsIssued());
    }
}
