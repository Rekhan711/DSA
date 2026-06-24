package com.skynet.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Passenger {

    private final String        pnr;          // unique Passenger Name Record
    private final String        name;
    private final TicketClass   ticketClass;
    private final LocalDateTime checkInTime;  // used for tie-breaking in PriorityQueue

    public Passenger(String pnr,
                     String name,
                     TicketClass ticketClass,
                     LocalDateTime checkInTime) {
        Objects.requireNonNull(pnr,         "pnr must not be null");
        Objects.requireNonNull(name,        "name must not be null");
        Objects.requireNonNull(ticketClass, "ticketClass must not be null");
        Objects.requireNonNull(checkInTime, "checkInTime must not be null");

        this.pnr         = pnr.toUpperCase();
        this.name        = name;
        this.ticketClass = ticketClass;
        this.checkInTime = checkInTime;
    }

    // ------------------------------------------------------------------ //
    //  Accessors
    // ------------------------------------------------------------------ //

    public String        getPnr()         { return pnr; }
    public String        getName()        { return name; }
    public TicketClass   getTicketClass() { return ticketClass; }
    public LocalDateTime getCheckInTime() { return checkInTime; }

    // ------------------------------------------------------------------ //
    //  Object overrides
    // ------------------------------------------------------------------ //

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Passenger p)) return false;
        return pnr.equals(p.pnr);
    }

    @Override
    public int hashCode() { return pnr.hashCode(); }

    @Override
    public String toString() {
        return String.format("Passenger{pnr='%s', name='%s', class=%s}", pnr, name, ticketClass);
    }
}