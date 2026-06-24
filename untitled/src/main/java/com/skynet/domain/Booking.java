package com.skynet.domain;

import java.util.Objects;

public class Booking {

    private final String    bookingId;
    private final Passenger passenger;
    private final Flight    flight;

    public Booking(String bookingId, Passenger passenger, Flight flight) {
        Objects.requireNonNull(bookingId,  "bookingId must not be null");
        Objects.requireNonNull(passenger,  "passenger must not be null");
        Objects.requireNonNull(flight,     "flight must not be null");

        this.bookingId = bookingId;
        this.passenger = passenger;
        this.flight    = flight;
    }

    // ------------------------------------------------------------------ //
    //  Accessors
    // ------------------------------------------------------------------ //

    public String    getBookingId() { return bookingId; }
    public Passenger getPassenger() { return passenger; }
    public Flight    getFlight()    { return flight; }

    @Override
    public String toString() {
        return String.format("Booking{id='%s', pnr='%s', flight='%s'}",
                bookingId, passenger.getPnr(), flight.getFlightId());
    }
}