package com.skynet.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Flight {

    private final String        flightId;
    private final String        origin;          // IATA code
    private final String        destination;     // IATA code
    private final LocalDateTime departureTime;
    private final LocalDateTime arrivalTime;
    private final double        cost;            // ticket price in USD
    private final double        distanceKm;

    public Flight(String flightId,
                  String origin,
                  String destination,
                  LocalDateTime departureTime,
                  LocalDateTime arrivalTime,
                  double cost,
                  double distanceKm) {
        Objects.requireNonNull(flightId,      "flightId must not be null");
        Objects.requireNonNull(origin,        "origin must not be null");
        Objects.requireNonNull(destination,   "destination must not be null");
        Objects.requireNonNull(departureTime, "departureTime must not be null");
        Objects.requireNonNull(arrivalTime,   "arrivalTime must not be null");
        if (cost < 0)       throw new IllegalArgumentException("cost must be >= 0");
        if (distanceKm < 0) throw new IllegalArgumentException("distanceKm must be >= 0");

        this.flightId      = flightId;
        this.origin        = origin.toUpperCase();
        this.destination   = destination.toUpperCase();
        this.departureTime = departureTime;
        this.arrivalTime   = arrivalTime;
        this.cost          = cost;
        this.distanceKm    = distanceKm;
    }

    // ------------------------------------------------------------------ //
    //  Accessors
    // ------------------------------------------------------------------ //

    public String        getFlightId()      { return flightId; }
    public String        getOrigin()        { return origin; }
    public String        getDestination()   { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime()   { return arrivalTime; }
    public double        getCost()          { return cost; }
    public double        getDistanceKm()    { return distanceKm; }

    public long durationMinutes() {
        return java.time.Duration.between(departureTime, arrivalTime).toMinutes();
    }

    // ------------------------------------------------------------------ //
    //  Object overrides
    // ------------------------------------------------------------------ //

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flight f)) return false;
        return flightId.equals(f.flightId);
    }

    @Override
    public int hashCode() { return flightId.hashCode(); }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s dep=%s cost=%.2f",
                flightId, origin, destination, departureTime, cost);
    }
}