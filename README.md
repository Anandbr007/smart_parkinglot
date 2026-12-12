# Smart Parking Lot (Java)


| File | Role |
|---|---|
| `ParkingLot` | Core service: `addSpots`, `checkIn`, `checkOut`, `availability` |
| `ParkingSpot`, `SpotSize` | Spot model (floor, number, SMALL/MEDIUM/LARGE) |
| `VehicleType` | MOTORCYCLE/CAR/BUS with min spot size, hourly rate, daily cap |
| `Ticket` | Entry/exit time and fee for one stay |
| `FeeCalculator` | Hourly, rounded up, 1h minimum, capped per 24h |
| `schema.sql` | Relational data model for a persistent version |

**Allocation:** best fit - smallest adequate size, then lowest floor/number (TreeSet per size, O(log n)).
**Concurrency:** one fair lock guards all state changes, so no double-booking; availability is read under the same lock.
**Rates (placeholders):** 10 / 20 / 50 per hour; caps 80 / 150 / 400 per 24h - edit `VehicleType`.
