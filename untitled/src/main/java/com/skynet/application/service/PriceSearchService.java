package com.skynet.application.service;

import com.skynet.application.port.IPriceIndex;
import com.skynet.domain.Flight;

import java.util.List;
import java.util.Objects;

public class PriceSearchService {

    private final IPriceIndex priceIndex;

    public PriceSearchService(IPriceIndex priceIndex) {
        this.priceIndex = Objects.requireNonNull(priceIndex, "priceIndex must not be null");
    }

    public void indexFlight(Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        priceIndex.add(flight.getCost(), flight);
    }

    public List<Flight> findInPriceRange(double minPrice, double maxPrice) {
        if (minPrice < 0) throw new IllegalArgumentException("minPrice must be >= 0");
        if (minPrice > maxPrice) throw new IllegalArgumentException("minPrice must be <= maxPrice");
        return priceIndex.findInRange(minPrice, maxPrice);
    }

    public void removeFlight(Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        priceIndex.remove(flight.getCost(), flight);
    }

    public int indexSize() { return priceIndex.size(); }
}