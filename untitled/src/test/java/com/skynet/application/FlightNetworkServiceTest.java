package com.skynet.application;

import com.skynet.application.exception.DuplicatePnrException;
import com.skynet.application.exception.RouteNotFoundException;
import com.skynet.application.service.FlightNetworkService;
import com.skynet.application.service.PassengerRegistryService;
import com.skynet.domain.Airport;
import com.skynet.domain.Flight;
import com.skynet.domain.Passenger;
import com.skynet.domain.TicketClass;
import com.skynet.infrastructure.adapter.FlightGraphAdapter;
import com.skynet.infrastructure.adapter.PassengerMapAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FlightNetworkServiceTest {

    private FlightNetworkService networkService;
    private PassengerRegistryService registryService;
    private static final LocalDateTime BASE = LocalDateTime.of(2026, 1, 1, 8, 0);

    @BeforeEach
    void setUp() {
        networkService  = new FlightNetworkService(new FlightGraphAdapter());
        registryService = new PassengerRegistryService(new PassengerMapAdapter<>());
    }

    // ------------------------------------------------------------------ //
    //  FlightNetworkService tests
    // ------------------------------------------------------------------ //

    @Test
    void addAirportAndFlight_routeFound() {
        networkService.addAirport(new Airport("A", "Alpha", "CityA", "CountryA"));
        networkService.addAirport(new Airport("B", "Beta",  "CityB", "CountryB"));
        networkService.addFlight(new Flight("F1", "A", "B", BASE, BASE.plusHours(2), 100.0, 1000.0));

        var result = networkService.findCheapestRoute("A", "B");
        assertEquals(100.0, result.getTotalWeight(), 1e-9);
    }

    @Test
    void emptyGraph_noRoute_throwsRouteNotFoundException() {
        networkService.addAirport(new Airport("A", "Alpha", "CityA", "CountryA"));
        networkService.addAirport(new Airport("B", "Beta",  "CityB", "CountryB"));
        // No flights added
        assertThrows(RouteNotFoundException.class,
                () -> networkService.findCheapestRoute("A", "B"));
    }

    @Test
    void dijkstraAndBellmanFord_agreeOnSamePath() {
        networkService.addAirport(new Airport("X", "X", "cx", "cx"));
        networkService.addAirport(new Airport("Y", "Y", "cy", "cy"));
        networkService.addAirport(new Airport("Z", "Z", "cz", "cz"));
        networkService.addFlight(new Flight("F1", "X", "Y", BASE, BASE.plusHours(1), 50.0, 500));
        networkService.addFlight(new Flight("F2", "Y", "Z", BASE, BASE.plusHours(1), 70.0, 700));
        networkService.addFlight(new Flight("F3", "X", "Z", BASE, BASE.plusHours(2), 200.0, 2000));

        double dj = networkService.findCheapestRoute("X", "Z").getTotalWeight();
        double bf = networkService.findCheapestRouteBellmanFord("X", "Z").getTotalWeight();
        assertEquals(dj, bf, 1e-9);
        assertEquals(120.0, dj, 1e-9); // X->Y->Z = 50+70
    }

    @Test
    void duplicateAirport_throwsIllegalArgument() {
        Airport a = new Airport("A", "Alpha", "CityA", "CountryA");
        networkService.addAirport(a);
        assertThrows(IllegalArgumentException.class, () -> networkService.addAirport(a));
    }

    @Test
    void computeMST_hasCorrectEdgeCount() {
        Airport[] airports = {
            new Airport("A", "A", "ca", "c"),
            new Airport("B", "B", "cb", "c"),
            new Airport("C", "C", "cc", "c"),
            new Airport("D", "D", "cd", "c"),
        };
        for (Airport a : airports) networkService.addAirport(a);

        networkService.addFlight(new Flight("F1", "A", "B", BASE, BASE.plusHours(1), 10, 100));
        networkService.addFlight(new Flight("F2", "B", "C", BASE, BASE.plusHours(1), 20, 200));
        networkService.addFlight(new Flight("F3", "C", "D", BASE, BASE.plusHours(1), 30, 300));
        networkService.addFlight(new Flight("F4", "A", "D", BASE, BASE.plusHours(3), 100, 1000));

        var mst = networkService.computeBackupNetwork();
        assertEquals(3, mst.size()); // V-1 = 3 edges for 4 nodes
    }

    // ------------------------------------------------------------------ //
    //  PassengerRegistryService tests
    // ------------------------------------------------------------------ //

    @Test
    void duplicatePnr_throwsDuplicatePnrException() {
        Passenger p = new Passenger("PNR001", "Alice", TicketClass.GOLD,
                LocalDateTime.of(2026, 1, 1, 8, 0));
        registryService.register(p);
        assertThrows(DuplicatePnrException.class, () -> registryService.register(p));
    }

    @Test
    void findByPnr_unknownPnr_returnsNull() {
        assertNull(registryService.findByPnr("NOTEXIST"));
    }

    @Test
    void searchByName_kmp_findsMatches() {
        LocalDateTime t = LocalDateTime.of(2026, 1, 1, 8, 0);
        registryService.register(new Passenger("P1", "Alice Johnson", TicketClass.GOLD, t));
        registryService.register(new Passenger("P2", "Bob Williams",  TicketClass.ECONOMY, t));
        registryService.register(new Passenger("P3", "Carol Johnson", TicketClass.PLATINUM, t));

        var results = registryService.searchByName("Johnson");
        assertEquals(2, results.size());
    }

    @Test
    void searchByName_noMatch_kmpReturnsEmpty() {
        LocalDateTime t = LocalDateTime.of(2026, 1, 1, 8, 0);
        registryService.register(new Passenger("P1", "Alice Johnson", TicketClass.GOLD, t));
        var results = registryService.searchByName("Zzzzz");
        assertTrue(results.isEmpty());
    }
}