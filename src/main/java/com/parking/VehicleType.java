package com.parking;

import java.math.BigDecimal;

/** Vehicle type with its minimum spot size, hourly rate and per-24h cap. */
public enum VehicleType {
    MOTORCYCLE(SpotSize.SMALL, "10", "80"),
    CAR(SpotSize.MEDIUM, "20", "150"),
    BUS(SpotSize.LARGE, "50", "400");

    public final SpotSize minSize;
    public final BigDecimal hourlyRate;
    public final BigDecimal dailyCap;

    VehicleType(SpotSize minSize, String hourlyRate, String dailyCap) {
        this.minSize = minSize;
        this.hourlyRate = new BigDecimal(hourlyRate);
        this.dailyCap = new BigDecimal(dailyCap);
    }
}
