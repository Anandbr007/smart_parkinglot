package com.parking;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

/** Hourly billing, rounded up (minimum 1 hour), capped per full or partial 24h block. */
public final class FeeCalculator {
    private FeeCalculator() {}

    public static BigDecimal calculate(VehicleType type, Instant entry, Instant exit) {
        long minutes = Math.max(Duration.between(entry, exit).toMinutes()
                + (Duration.between(entry, exit).toSecondsPart() > 0 ? 1 : 0), 0);
        long hours = Math.max((minutes + 59) / 60, 1);
        long days = hours / 24;
        long rest = hours % 24;
        BigDecimal restFee = type.hourlyRate.multiply(BigDecimal.valueOf(rest)).min(type.dailyCap);
        return type.dailyCap.multiply(BigDecimal.valueOf(days)).add(restFee);
    }
}
