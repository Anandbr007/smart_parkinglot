package com.parking;

/** A physical parking spot. Occupancy is managed only by ParkingLot (under its lock). */
public final class ParkingSpot {
    public final int floor;
    public final int number;
    public final SpotSize size;

    ParkingSpot(int floor, int number, SpotSize size) {
        this.floor = floor;
        this.number = number;
        this.size = size;
    }

    @Override public String toString() { return "F" + floor + "-" + size + "-" + number; }
}
