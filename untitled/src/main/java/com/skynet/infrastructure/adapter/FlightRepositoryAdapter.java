package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IPriceIndex;
import com.skynet.application.port.FlightRepository;
import com.skynet.domain.Flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Adapter: IPriceIndex → FlightRepository.
 * Implements Repository pattern for flight storage and price-range queries.
 */
public class FlightRepositoryAdapter implements FlightRepository {

    private final IPriceIndex priceIndex;

    public FlightRepositoryAdapter(IPriceIndex priceIndex) {
        this.priceIndex = Objects.requireNonNull(priceIndex, "priceIndex must not be null");
    }

    @Override
    public void save(Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        priceIndex.add(flight.getCost(), flight);
    }

    @Override
    public void delete(Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        priceIndex.remove(flight.getCost(), flight);
    }

    @Override
    public List<Flight> findInPriceRange(double minPrice, double maxPrice) {
        if (minPrice < 0) {
            throw new IllegalArgumentException("minPrice must be >= 0");
        }
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("minPrice must be <= maxPrice");
        }
        return priceIndex.findInRange(minPrice, maxPrice);
    }

    @Override
    public List<Flight> findAll() {
        // IPriceIndex does not provide findAll() directly.
        // Workaround: assume Integer.MAX_VALUE as upper bound.
        return priceIndex.findInRange(0, Double.MAX_VALUE);
    }

    @Override
    public List<Flight> findByRoute(String origin, String destination) {
        // IPriceIndex does not support route filtering.
        // This would require additional storage or filtering in-memory.
        // For now, return empty list as a placeholder for full repository implementation.
        Objects.requireNonNull(origin, "origin must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        return new ArrayList<>();
    }

    @Override
    public int count() {
        return priceIndex.size();
    }
}
