-- Relational data model (reference design). The Java code implements the same
-- model in memory; swap ParkingLot's maps for these tables to persist it.
CREATE TABLE spots (
    id        INT PRIMARY KEY,
    floor     INT NOT NULL,
    number    INT NOT NULL,
    size      VARCHAR(10) NOT NULL CHECK (size IN ('SMALL','MEDIUM','LARGE')),
    UNIQUE (floor, number)
);
CREATE TABLE vehicles (
    plate VARCHAR(20) PRIMARY KEY,
    type  VARCHAR(12) NOT NULL CHECK (type IN ('MOTORCYCLE','CAR','BUS'))
);
CREATE TABLE rates (
    vehicle_type VARCHAR(12) PRIMARY KEY,
    hourly       DECIMAL(10,2) NOT NULL,
    daily_cap    DECIMAL(10,2) NOT NULL
);
CREATE TABLE tickets (
    id         BIGINT PRIMARY KEY,
    plate      VARCHAR(20) NOT NULL REFERENCES vehicles(plate),
    spot_id    INT NOT NULL REFERENCES spots(id),
    entry_time TIMESTAMP NOT NULL,
    exit_time  TIMESTAMP,
    fee        DECIMAL(10,2)
);
-- At most one open ticket per spot and per vehicle (PostgreSQL partial indexes)
CREATE UNIQUE INDEX ux_open_spot  ON tickets(spot_id) WHERE exit_time IS NULL;
CREATE UNIQUE INDEX ux_open_plate ON tickets(plate)   WHERE exit_time IS NULL;
-- Allocation query (best fit) for a DB-backed version:
-- SELECT s.* FROM spots s WHERE s.size_rank >= :need
--   AND NOT EXISTS (SELECT 1 FROM tickets t WHERE t.spot_id=s.id AND t.exit_time IS NULL)
-- ORDER BY s.size_rank, s.floor, s.number LIMIT 1 FOR UPDATE SKIP LOCKED;
