package com.skynet.infrastructure;

import com.skynet.application.port.FlightRepository;
import com.skynet.domain.Flight;
import com.skynet.infrastructure.adapter.FlightRepositoryAdapter;
import com.skynet.infrastructure.adapter.PriceIndexAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightRepositoryAdapterTest {

    private FlightRepository repository;
    private LocalDateTime baseTime;

    @BeforeEach
    void setUp() {
        var priceIndex = new PriceIndexAdapter();
        repository = new FlightRepositoryAdapter(priceIndex);
        baseTime = LocalDateTime.now();
    }

    @Test
    void testSaveAndFindInPriceRange() {
        Flight f1 = new Flight("BA001", "LHR", "SYD", baseTime, baseTime.plusHours(20), 1200.0, 17000);
        Flight f2 = new Flight("BA002", "LHR", "JFK", baseTime, baseTime.plusHours(8), 800.0, 5500);
        repository.save(f1);
        repository.save(f2);

        List<Flight> results = repository.findInPriceRange(700, 900);
        assertEquals(1, results.size());
        assertTrue(results.stream().anyMatch(f -> f.getCost() == 800.0));
    }

    @Test
    void testFindInPriceRangeValidation() {
        assertThrows(IllegalArgumentException.class, () -> repository.findInPriceRange(-100, 1000));
        assertThrows(IllegalArgumentException.class, () -> repository.findInPriceRange(1000, 500));
    }

    @Test
    void testDelete() {
        Flight f = new Flight("AF001", "CDG", "LAX", baseTime, baseTime.plusHours(11), 950.0, 9000);
        repository.save(f);
        assertEquals(1, repository.count());

        repository.delete(f);
        assertEquals(0, repository.count());
    }

    @Test
    void testCount() {
        assertEquals(0, repository.count());
        repository.save(new Flight("UA001", "ORD", "MIA", baseTime, baseTime.plusHours(3), 100.0, 1200));
        assertEquals(1, repository.count());
        repository.save(new Flight("UA002", "SFO", "NYC", baseTime, baseTime.plusHours(5), 200.0, 2600));
        assertEquals(2, repository.count());
    }

    @Test
    void testFindAll() {
        repository.save(new Flight("AA001", "ORD", "MIA", baseTime, baseTime.plusHours(3), 350.0, 1200));
        repository.save(new Flight("AA002", "SFO", "JFK", baseTime, baseTime.plusHours(5), 400.0, 2600));

        List<Flight> all = repository.findAll();
        assertEquals(2, all.size());
    }
}
