package com.parking;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot();
        for (int floor = 1; floor <= 2; floor++) {
            lot.addSpots(floor, SpotSize.SMALL, 2);
            lot.addSpots(floor, SpotSize.MEDIUM, 3);
            lot.addSpots(floor, SpotSize.LARGE, 1);
        }
        Instant t0 = Instant.parse("2026-12-11T09:00:00Z");

        park(lot, "KA01-CAR", VehicleType.CAR, t0);
        park(lot, "KA01-BIKE", VehicleType.MOTORCYCLE, t0);
        park(lot, "KA01-BUS", VehicleType.BUS, t0);
        printAvailability(lot);

        Instant exit = t0.plus(Duration.ofMinutes(125));
        Ticket t = lot.checkOut("KA01-CAR", exit);
        System.out.println("Vehicle KA01-CAR left. Time parked: "
                + Duration.between(t.entryTime, exit).toMinutes() + " minutes. Fee: " + t.getFee());
        printAvailability(lot);
    }

    static void park(ParkingLot lot, String plate, VehicleType type, Instant now) {
        Ticket t = lot.checkIn(plate, type, now);
        System.out.println(type + " " + plate + " parked at Floor " + t.spot.floor
                + ", Spot " + t.spot.number + " (" + t.spot.size + ")");
    }

    static void printAvailability(ParkingLot lot) {
        System.out.println("Available spots:");
        for (Map.Entry<SpotSize, int[]> e : lot.availability().entrySet())
            System.out.println("  " + e.getKey() + ": " + e.getValue()[0] + " of " + e.getValue()[1]);
        System.out.println();
    }
}
