package com.skynet.infrastructure;

import com.skynet.application.exception.DuplicatePnrException;
import com.skynet.application.port.PassengerRepository;
import com.skynet.domain.Passenger;
import com.skynet.domain.TicketClass;
import com.skynet.infrastructure.adapter.PassengerMapAdapter;
import com.skynet.infrastructure.adapter.PassengerRepositoryAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PassengerRepositoryAdapterTest {

    private PassengerRepository repository;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        var mapAdapter = new PassengerMapAdapter();
        repository = new PassengerRepositoryAdapter(mapAdapter);
        now = LocalDateTime.now();
    }

    @Test
    void testSaveAndFindByPnr() {
        Passenger p = new Passenger("PNR123", "John Doe", TicketClass.ECONOMY, now);
        repository.save(p);

        Optional<Passenger> found = repository.findByPnr("PNR123");
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    void testSaveWithCaseInsensitivity() {
        Passenger p = new Passenger("pnr456", "Jane Smith", TicketClass.PLATINUM, now);
        repository.save(p);

        Optional<Passenger> found = repository.findByPnr("PNR456");
        assertTrue(found.isPresent());
        assertEquals("Jane Smith", found.get().getName());
    }

    @Test
    void testFindAll() {
        repository.save(new Passenger("P1", "Alice", TicketClass.GOLD, now));
        repository.save(new Passenger("P2", "Bob", TicketClass.ECONOMY, now));

        List<Passenger> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void testSearchByName() {
        repository.save(new Passenger("P1", "John Doe", TicketClass.ECONOMY, now));
        repository.save(new Passenger("P2", "Jane Doe", TicketClass.PLATINUM, now));
        repository.save(new Passenger("P3", "Alice Wonder", TicketClass.GOLD, now));

        List<Passenger> results = repository.searchByName("Doe");
        assertEquals(2, results.size());
    }

    @Test
    void testDeleteByPnr() {
        repository.save(new Passenger("PNR789", "Charlie", TicketClass.ECONOMY, now));
        assertTrue(repository.existsByPnr("PNR789"));

        repository.deleteByPnr("PNR789");
        assertFalse(repository.existsByPnr("PNR789"));
    }

    @Test
    void testCount() {
        assertEquals(0, repository.count());
        repository.save(new Passenger("P1", "Alice", TicketClass.ECONOMY, now));
        assertEquals(1, repository.count());
        repository.save(new Passenger("P2", "Bob", TicketClass.PLATINUM, now));
        assertEquals(2, repository.count());
    }

    @Test
    void testDuplicatePnrThrows() {
        Passenger p1 = new Passenger("SAME", "First", TicketClass.ECONOMY, now);
        repository.save(p1);

        Passenger p2 = new Passenger("SAME", "Different", TicketClass.PLATINUM, now);
        // Attempting to save with different content should fail
        assertThrows(DuplicatePnrException.class, () -> repository.save(p2));
    }
}
