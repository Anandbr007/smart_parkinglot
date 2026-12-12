package com.parking;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe parking lot.
 *
 * Allocation: best fit. Free spots are kept per size in a TreeSet ordered by
 * (floor, number), so the smallest adequate size and then the lowest floor is
 * found in O(log n).
 *
 * Concurrency: every state change (check-in / check-out) takes one lock, so two
 * vehicles can never get the same spot and availability is always consistent.
 */
public class ParkingLot {
    private static final Comparator<ParkingSpot> ORDER =
            Comparator.<ParkingSpot>comparingInt(s -> s.floor).thenComparingInt(s -> s.number);

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Map<SpotSize, TreeSet<ParkingSpot>> free = new EnumMap<>(SpotSize.class);
    private final Map<SpotSize, Integer> totals = new EnumMap<>(SpotSize.class);
    private final Map<String, Ticket> openByPlate = new HashMap<>();
    private final List<Ticket> history = new ArrayList<>();
    private final Map<Integer, Integer> nextNumber = new HashMap<>();
    private long nextTicketId = 1;

    public ParkingLot() {
        for (SpotSize s : SpotSize.values()) {
            free.put(s, new TreeSet<>(ORDER));
            totals.put(s, 0);
        }
    }

    public void addSpots(int floor, SpotSize size, int count) {
        lock.lock();
        try {
            for (int i = 0; i < count; i++) {
                int n = nextNumber.merge(floor, 1, Integer::sum);
                free.get(size).add(new ParkingSpot(floor, n, size));
                totals.merge(size, 1, Integer::sum);
            }
        } finally { lock.unlock(); }
    }

    public Ticket checkIn(String plate, VehicleType type) {
        return checkIn(plate, type, Instant.now());
    }

    public Ticket checkIn(String plate, VehicleType type, Instant now) {
        Objects.requireNonNull(plate); Objects.requireNonNull(type);
        lock.lock();
        try {
            if (openByPlate.containsKey(plate))
                throw new ParkingException(plate + " is already parked");
            for (SpotSize size : SpotSize.values()) {
                if (size.compareTo(type.minSize) < 0) continue;
                ParkingSpot spot = free.get(size).pollFirst();
                if (spot != null) {
                    Ticket t = new Ticket(nextTicketId++, plate, type, spot, now);
                    openByPlate.put(plate, t);
                    history.add(t);
                    return t;
                }
            }
            throw new ParkingException("No free spot for " + type);
        } finally { lock.unlock(); }
    }

    public Ticket checkOut(String plate) { return checkOut(plate, Instant.now()); }

    public Ticket checkOut(String plate, Instant now) {
        lock.lock();
        try {
            Ticket t = openByPlate.remove(plate);
            if (t == null) throw new ParkingException(plate + " is not parked");
            t.close(now, FeeCalculator.calculate(t.type, t.entryTime, now));
            free.get(t.spot.size).add(t.spot);
            return t;
        } finally { lock.unlock(); }
    }

    /** Real-time snapshot: size -> {free, total}. */
    public Map<SpotSize, int[]> availability() {
        lock.lock();
        try {
            Map<SpotSize, int[]> m = new EnumMap<>(SpotSize.class);
            for (SpotSize s : SpotSize.values())
                m.put(s, new int[]{free.get(s).size(), totals.get(s)});
            return m;
        } finally { lock.unlock(); }
    }

    public List<Ticket> history() {
        lock.lock();
        try { return List.copyOf(history); } finally { lock.unlock(); }
    }
}
