package com.parking;

import java.math.BigDecimal;
import java.time.Instant;

/** One parking transaction: entry, then (once closed) exit time and fee. */
public final class Ticket {
    public final long id;
    public final String plate;
    public final VehicleType type;
    public final ParkingSpot spot;
    public final Instant entryTime;
    private Instant exitTime;
    private BigDecimal fee;

    Ticket(long id, String plate, VehicleType type, ParkingSpot spot, Instant entryTime) {
        this.id = id; this.plate = plate; this.type = type;
        this.spot = spot; this.entryTime = entryTime;
    }

    void close(Instant exit, BigDecimal fee) { this.exitTime = exit; this.fee = fee; }

    public Instant getExitTime() { return exitTime; }
    public BigDecimal getFee() { return fee; }

    @Override public String toString() {
        return "Ticket#" + id + "[" + plate + " " + type + " @" + spot
                + (fee != null ? " fee=" + fee : " open") + "]";
    }
}
