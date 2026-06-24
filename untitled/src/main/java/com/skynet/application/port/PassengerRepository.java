package com.skynet.application.port;

import com.skynet.domain.Passenger;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for Passenger persistence.
 * Hides storage mechanism (in-memory, database, cache) from domain logic.
 */
public interface PassengerRepository {

    /**
     * Save or update a passenger.
     */
    void save(Passenger passenger);

    /**
     * Find a passenger by PNR (booking reference).
     */
    Optional<Passenger> findByPnr(String pnr);

    /**
     * Find all passengers.
     */
    List<Passenger> findAll();

    /**
     * Search passengers by name fragment (uses KMP for O(N*(L+m)) complexity).
     */
    List<Passenger> searchByName(String nameFragment);

    /**
     * Delete a passenger by PNR.
     */
    void deleteByPnr(String pnr);

    /**
     * Check if a passenger with given PNR exists.
     */
    boolean existsByPnr(String pnr);

    /**
     * Get total count of passengers.
     */
    int count();
}
