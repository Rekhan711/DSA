package com.skynet.application.port;

import com.skynet.domain.Flight;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for Flight persistence and price indexing.
 * Supports range queries on flight cost for efficient booking searches.
 */
public interface FlightRepository {

    /**
     * Add or update a flight in the repository.
     */
    void save(Flight flight);

    /**
     * Remove a flight from the repository.
     */
    void delete(Flight flight);

    /**
     * Find flights with cost in the given [minPrice, maxPrice] range.
     */
    List<Flight> findInPriceRange(double minPrice, double maxPrice);

    /**
     * Get all flights.
     */
    List<Flight> findAll();

    /**
     * Get flights by route (origin-destination pair).
     */
    List<Flight> findByRoute(String origin, String destination);

    /**
     * Get total count of flights.
     */
    int count();
}
