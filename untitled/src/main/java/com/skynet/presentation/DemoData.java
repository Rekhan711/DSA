package com.skynet.presentation;

import com.skynet.application.service.*;
import com.skynet.domain.*;
import com.skynet.infrastructure.adapter.*;

import java.time.LocalDateTime;

public class DemoData {

    public static Services seed() {

        // ---------------------------------------------------------------- //
        //  Infrastructure — instantiate adapters
        // ---------------------------------------------------------------- //
        FlightGraphAdapter  graphAdapter    = new FlightGraphAdapter();
        CheckInQueueAdapter checkInAdapter  = new CheckInQueueAdapter();
        BoardingQueueAdapter boardingAdapter = new BoardingQueueAdapter();
        CargoStackAdapter<String> cargoAdapter  = new CargoStackAdapter<>();
        PassengerMapAdapter<String, Passenger> passengerMap = new PassengerMapAdapter<>();
        PriceIndexAdapter   priceIndex      = new PriceIndexAdapter();

        // ---------------------------------------------------------------- //
        //  Application services — inject adapters (DIP)
        // ---------------------------------------------------------------- //
        FlightNetworkService    network    = new FlightNetworkService(graphAdapter);
        CheckInService          checkIn    = new CheckInService(checkInAdapter);
        BoardingService         boarding   = new BoardingService(boardingAdapter);
        CargoService            cargo      = new CargoService(cargoAdapter);
        PriceSearchService      prices     = new PriceSearchService(priceIndex);
        PassengerRegistryService registry  = new PassengerRegistryService(passengerMap);
        ScheduleAnalyticsService analytics = new ScheduleAnalyticsService();
        ContingencyService      contingency = new ContingencyService(graphAdapter);

        // ---------------------------------------------------------------- //
        //  Phase 1 — Airports (10 nodes)
        // ---------------------------------------------------------------- //
        Airport lhr = new Airport("LHR", "London Heathrow",         "London",        "UK");
        Airport jfk = new Airport("JFK", "John F. Kennedy Intl",    "New York",      "USA");
        Airport dxb = new Airport("DXB", "Dubai Intl",              "Dubai",         "UAE");
        Airport sin = new Airport("SIN", "Singapore Changi",        "Singapore",     "Singapore");
        Airport fra = new Airport("FRA", "Frankfurt Airport",       "Frankfurt",     "Germany");
        Airport cdt = new Airport("CDG", "Charles de Gaulle",       "Paris",         "France");
        Airport nrt = new Airport("NRT", "Narita International",    "Tokyo",         "Japan");
        Airport syd = new Airport("SYD", "Sydney Kingsford Smith",  "Sydney",        "Australia");
        Airport gru = new Airport("GRU", "Sao Paulo Guarulhos",     "Sao Paulo",     "Brazil");
        Airport ist = new Airport("IST", "Istanbul Airport",        "Istanbul",      "Turkey");

        for (Airport a : new Airport[]{lhr, jfk, dxb, sin, fra, cdt, nrt, syd, gru, ist}) {
            network.addAirport(a);
        }

        // ---------------------------------------------------------------- //
        //  Phase 1 — Flight routes (22 directed edges, weight = cost USD)
        // ---------------------------------------------------------------- //
        LocalDateTime base = LocalDateTime.of(2026, 6, 10, 8, 0);

        Flight[] flights = {
            new Flight("SK-101", "LHR", "JFK", base,            base.plusHours(8),  420.0,  5539),
            new Flight("SK-102", "JFK", "LHR", base.plusHours(2),base.plusHours(9), 450.0,  5539),
            new Flight("SK-103", "LHR", "DXB", base,            base.plusHours(7),  380.0,  5479),
            new Flight("SK-104", "DXB", "SIN", base,            base.plusHours(7),  310.0,  5841),
            new Flight("SK-105", "SIN", "NRT", base,            base.plusHours(7),  290.0,  5313),
            new Flight("SK-106", "NRT", "SYD", base,            base.plusHours(9),  560.0,  7824),
            new Flight("SK-107", "LHR", "FRA", base,            base.plusHours(2),   90.0,   633),
            new Flight("SK-108", "FRA", "DXB", base,            base.plusHours(6),  280.0,  4822),
            new Flight("SK-109", "LHR", "CDG", base,            base.plusHours(1),   80.0,   341),
            new Flight("SK-110", "CDG", "FRA", base,            base.plusHours(1),   70.0,   477),
            new Flight("SK-111", "FRA", "IST", base,            base.plusHours(3),  160.0,  1853),
            new Flight("SK-112", "IST", "DXB", base,            base.plusHours(4),  200.0,  2647),
            new Flight("SK-113", "DXB", "GRU", base,            base.plusHours(16), 780.0, 10002),
            new Flight("SK-114", "GRU", "JFK", base,            base.plusHours(10), 520.0,  7706),
            new Flight("SK-115", "JFK", "GRU", base,            base.plusHours(10), 500.0,  7706),
            new Flight("SK-116", "SIN", "SYD", base,            base.plusHours(8),  340.0,  6296),
            new Flight("SK-117", "CDG", "IST", base,            base.plusHours(3),  130.0,  2238),
            new Flight("SK-118", "IST", "SIN", base,            base.plusHours(8),  350.0,  5770),
            new Flight("SK-119", "FRA", "JFK", base,            base.plusHours(9),  460.0,  6193),
            new Flight("SK-120", "JFK", "NRT", base,            base.plusHours(14), 680.0, 10838),
            new Flight("SK-121", "SYD", "SIN", base,            base.plusHours(8),  330.0,  6296),
            new Flight("SK-122", "NRT", "SIN", base,            base.plusHours(7),  280.0,  5313),
        };

        for (Flight f : flights) {
            network.addFlight(f);
            prices.indexFlight(f);
        }

        // ---------------------------------------------------------------- //
        //  Phase 2 — Cargo: pre-load some luggage
        // ---------------------------------------------------------------- //
        cargo.loadLuggage("BAG-001 [Passenger: Alice]");
        cargo.loadLuggage("BAG-002 [Passenger: Bob]");
        cargo.loadLuggage("BAG-003 [Passenger: Carol]");
        cargo.loadLuggage("BAG-004 [Passenger: David]");
        cargo.loadLuggage("BAG-005 [Passenger: Eve]");

        // ---------------------------------------------------------------- //
        //  Phase 3 — Passengers (15)
        // ---------------------------------------------------------------- //
        LocalDateTime now = LocalDateTime.of(2026, 6, 10, 5, 0);
        Passenger[] passengers = {
            new Passenger("ABC001", "Alice Johnson",    TicketClass.PLATINUM, now.plusMinutes(1)),
            new Passenger("ABC002", "Bob Williams",     TicketClass.GOLD,     now.plusMinutes(2)),
            new Passenger("ABC003", "Carol Davis",      TicketClass.ECONOMY,  now.plusMinutes(3)),
            new Passenger("ABC004", "David Martinez",   TicketClass.PLATINUM, now.plusMinutes(4)),
            new Passenger("ABC005", "Eve Thompson",     TicketClass.GOLD,     now.plusMinutes(5)),
            new Passenger("ABC006", "Frank Garcia",     TicketClass.ECONOMY,  now.plusMinutes(6)),
            new Passenger("ABC007", "Grace Lee",        TicketClass.PLATINUM, now.plusMinutes(7)),
            new Passenger("ABC008", "Henry Wilson",     TicketClass.GOLD,     now.plusMinutes(8)),
            new Passenger("ABC009", "Iris Brown",       TicketClass.ECONOMY,  now.plusMinutes(9)),
            new Passenger("ABC010", "Jack Miller",      TicketClass.PLATINUM, now.plusMinutes(10)),
            new Passenger("ABC011", "Karen Taylor",     TicketClass.GOLD,     now.plusMinutes(11)),
            new Passenger("ABC012", "Leo Anderson",     TicketClass.ECONOMY,  now.plusMinutes(12)),
            new Passenger("ABC013", "Mia Thomas",       TicketClass.PLATINUM, now.plusMinutes(13)),
            new Passenger("ABC014", "Noah Jackson",     TicketClass.GOLD,     now.plusMinutes(14)),
            new Passenger("ABC015", "Olivia White",     TicketClass.ECONOMY,  now.plusMinutes(15)),
        };

        for (Passenger p : passengers) {
            registry.register(p);
            checkIn.checkIn(p);    // enqueue in priority order
        }

        return new Services(network, checkIn, boarding, cargo, prices, registry,
                analytics, contingency, java.util.Arrays.asList(flights));
    }

    public static class Services {
        public final FlightNetworkService    network;
        public final CheckInService          checkIn;
        public final BoardingService         boarding;
        public final CargoService            cargo;
        public final PriceSearchService      prices;
        public final PassengerRegistryService registry;
        public final ScheduleAnalyticsService analytics;
        public final ContingencyService      contingency;
        public final java.util.List<com.skynet.domain.Flight> allFlights;

        public Services(FlightNetworkService network,
                        CheckInService checkIn,
                        BoardingService boarding,
                        CargoService cargo,
                        PriceSearchService prices,
                        PassengerRegistryService registry,
                        ScheduleAnalyticsService analytics,
                        ContingencyService contingency,
                        java.util.List<com.skynet.domain.Flight> allFlights) {
            this.network    = network;
            this.checkIn    = checkIn;
            this.boarding   = boarding;
            this.cargo      = cargo;
            this.prices     = prices;
            this.registry   = registry;
            this.analytics  = analytics;
            this.contingency = contingency;
            this.allFlights = allFlights;
        }
    }
}