package com.skynet.domain;

import java.util.Objects;

public class Airport {

    private final String code;    // IATA 3-letter code — used as graph key
    private final String name;
    private final String city;
    private final String country;

    private boolean closed;

    public Airport(String code, String name, String city, String country) {
        Objects.requireNonNull(code, "Airport code must not be null");
        Objects.requireNonNull(name, "Airport name must not be null");
        this.code    = code.toUpperCase();
        this.name    = name;
        this.city    = city;
        this.country = country;
        this.closed  = false;
    }

    // ------------------------------------------------------------------ //
    //  Accessors
    // ------------------------------------------------------------------ //

    public String getCode()    { return code; }

    public String getName()    { return name; }

    public String getCity()    { return city; }

    public String getCountry() { return country; }

    public boolean isClosed()  { return closed; }

    public void close()        { this.closed = true; }

    public void open()         { this.closed = false; }

    // ------------------------------------------------------------------ //
    //  Object overrides
    // ------------------------------------------------------------------ //

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Airport a)) return false;
        return code.equals(a.code);
    }

    @Override
    public int hashCode() { return code.hashCode(); }

    @Override
    public String toString() {
        return String.format("%s (%s, %s)", code, city, country);
    }
}