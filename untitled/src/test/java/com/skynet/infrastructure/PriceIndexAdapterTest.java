package com.skynet.infrastructure;

import com.skynet.domain.Flight;
import com.skynet.infrastructure.adapter.PriceIndexAdapter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PriceIndexAdapterTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 1, 1, 8, 0);

    private Flight flight(String id, double cost) {
        return new Flight(id, "LHR", "JFK", BASE, BASE.plusHours(8), cost, 5000.0);
    }

    @Test
    void emptyRange_returnsEmptyList() {
        PriceIndexAdapter idx = new PriceIndexAdapter();
        idx.add(200.0, flight("F1", 200.0));
        List<Flight> result = idx.findInRange(500.0, 1000.0);
        assertTrue(result.isEmpty());
    }

    @Test
    void exactBoundaryPrices_included() {
        PriceIndexAdapter idx = new PriceIndexAdapter();
        idx.add(100.0, flight("F1", 100.0));
        idx.add(200.0, flight("F2", 200.0));
        idx.add(300.0, flight("F3", 300.0));

        List<Flight> result = idx.findInRange(100.0, 200.0);
        assertEquals(2, result.size());
    }

    @Test
    void multipleFlightsSamePrice_allReturned() {
        PriceIndexAdapter idx = new PriceIndexAdapter();
        idx.add(150.0, flight("F1", 150.0));
        idx.add(150.0, flight("F2", 150.0));
        idx.add(150.0, flight("F3", 150.0));

        List<Flight> result = idx.findInRange(100.0, 200.0);
        assertEquals(3, result.size());
    }

    @Test
    void minPriceGreaterThanMax_returnsEmpty() {
        PriceIndexAdapter idx = new PriceIndexAdapter();
        idx.add(200.0, flight("F1", 200.0));
        // Service validates before calling, but adapter itself should handle gracefully
        List<Flight> result = idx.findInRange(500.0, 100.0);
        assertTrue(result.isEmpty());
    }

    @Test
    void removeFlightFromIndex_notReturnedInRange() {
        PriceIndexAdapter idx = new PriceIndexAdapter();
        Flight f = flight("F1", 150.0);
        idx.add(150.0, f);
        assertEquals(1, idx.size());

        idx.remove(150.0, f);
        assertEquals(0, idx.size());
        assertTrue(idx.findInRange(100.0, 200.0).isEmpty());
    }

    @Test
    void size_tracksAllFlightsAcrossAllPrices() {
        PriceIndexAdapter idx = new PriceIndexAdapter();
        idx.add(100.0, flight("F1", 100.0));
        idx.add(200.0, flight("F2", 200.0));
        idx.add(100.0, flight("F3", 100.0));
        assertEquals(3, idx.size());
    }
}