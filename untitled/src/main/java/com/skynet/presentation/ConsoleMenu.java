package com.skynet.presentation;

import com.skynet.algorithms.ShortestPathResult;
import com.skynet.algorithms.SortStats;
import com.skynet.domain.Edge;
import com.skynet.domain.Flight;
import com.skynet.domain.Passenger;
import com.skynet.presentation.DemoData.Services;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private final Services svc;
    private final Scanner  scanner = new Scanner(System.in);

    public ConsoleMenu(Services svc) {
        this.svc = svc;
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> phase1Menu();
                case "2" -> phase2Menu();
                case "3" -> phase3Menu();
                case "4" -> phase4Menu();
                case "5" -> phase5Menu();
                case "0" -> { System.out.println("Goodbye!"); running = false; }
                default  -> System.out.println("  [!] Unknown option — try again.");
            }
        }
    }

    // ================================================================== //
    //  Phase 1 — Flight Network
    // ================================================================== //

    private void phase1Menu() {
        System.out.println("\n=== Phase 1: Flight Network (Graph + Dijkstra / Bellman-Ford / Kruskal) ===");
        System.out.println("  a) Find cheapest route (Dijkstra)");
        System.out.println("  b) Find cheapest route (Bellman-Ford — comparison)");
        System.out.println("  c) Compute backup MST network (Kruskal)");
        System.out.println("  d) Show all airports");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim().toLowerCase();
        switch (c) {
            case "a" -> dijkstraRoute();
            case "b" -> bellmanFordRoute();
            case "c" -> showMST();
            case "d" -> showAirports();
            default  -> System.out.println("  [!] Unknown option.");
        }
    }

    private void dijkstraRoute() {
        System.out.print("  Source airport code (e.g. LHR): ");
        String from = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Destination airport code (e.g. SYD): ");
        String to   = scanner.nextLine().trim().toUpperCase();
        try {
            ShortestPathResult result = svc.network.findCheapestRoute(from, to);
            System.out.println("  [Dijkstra] " + result);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void bellmanFordRoute() {
        System.out.print("  Source airport code: ");
        String from = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Destination airport code: ");
        String to   = scanner.nextLine().trim().toUpperCase();
        try {
            ShortestPathResult r1 = svc.network.findCheapestRoute(from, to);
            ShortestPathResult r2 = svc.network.findCheapestRouteBellmanFord(from, to);
            System.out.println("  [Dijkstra    ] " + r1);
            System.out.println("  [Bellman-Ford] " + r2);
            System.out.printf("  Both algorithms agree: %b%n",
                    Math.abs(r1.getTotalWeight() - r2.getTotalWeight()) < 0.001);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void showMST() {
        try {
            List<Edge> mst = svc.network.computeBackupNetwork();
            System.out.println("  Minimum Spanning Tree (" + mst.size() + " edges):");
            double totalCost = 0;
            for (Edge e : mst) {
                System.out.printf("    %s -> %s  cost=%.2f%n", e.from(), e.to(), e.weight());
                totalCost += e.weight();
            }
            System.out.printf("  Total MST cost: %.2f%n", totalCost);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void showAirports() {
        System.out.println("  Registered airports:");
        svc.network.getGraph().getAllAirportCodes().stream().sorted().forEach(code -> {
            var a = svc.network.getGraph().getAirport(code);
            System.out.printf("    %s  %-30s  %s, %s  [%s]%n",
                    a.getCode(), a.getName(), a.getCity(), a.getCountry(),
                    a.isClosed() ? "CLOSED" : "OPEN");
        });
    }

    // ================================================================== //
    //  Phase 2 — Check-in, Boarding, Cargo
    // ================================================================== //

    private void phase2Menu() {
        System.out.println("\n=== Phase 2: Check-in & Boarding ===");
        System.out.println("  a) Process next check-in (PriorityQueue)");
        System.out.println("  b) Move to boarding gate & board next (FIFO Queue)");
        System.out.println("  c) Show cargo hold contents (Stack)");
        System.out.println("  d) Load luggage onto cargo");
        System.out.println("  e) Unload top luggage from cargo");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim().toLowerCase();
        switch (c) {
            case "a" -> processCheckIn();
            case "b" -> boardPassenger();
            case "c" -> showCargo();
            case "d" -> loadCargo();
            case "e" -> unloadCargo();
            default  -> System.out.println("  [!] Unknown option.");
        }
    }

    private void processCheckIn() {
        if (svc.checkIn.isEmpty()) {
            System.out.println("  [!] Check-in queue is empty.");
            return;
        }
        Passenger p = svc.checkIn.processNext();
        System.out.println("  Processed: " + p + "  → moved to boarding gate");
        svc.boarding.addToGate(p);
        System.out.printf("  Remaining in check-in queue: %d%n", svc.checkIn.queueSize());
    }

    private void boardPassenger() {
        if (svc.boarding.gateEmpty()) {
            System.out.println("  [!] Boarding gate is empty.");
            return;
        }
        Passenger p = svc.boarding.boardNext();
        System.out.println("  Boarded: " + p);
        System.out.printf("  Remaining at gate: %d%n", svc.boarding.gateSize());
    }

    private void showCargo() {
        System.out.println("  Cargo hold (" + svc.cargo.cargoCount() + " items):");
        if (svc.cargo.isEmpty()) {
            System.out.println("    (empty)");
        } else {
            System.out.println("    Top item: " + svc.cargo.peekTop());
            System.out.println("    [stack — unload reverses load order]");
        }
    }

    private void loadCargo() {
        System.out.print("  Luggage tag to load: ");
        String tag = scanner.nextLine().trim();
        if (tag.isBlank()) { System.out.println("  [!] Tag must not be blank."); return; }
        svc.cargo.loadLuggage(tag);
        System.out.println("  Loaded. Cargo count: " + svc.cargo.cargoCount());
    }

    private void unloadCargo() {
        try {
            String tag = svc.cargo.unloadLuggage();
            System.out.println("  Unloaded: " + tag);
            System.out.println("  Remaining: " + svc.cargo.cargoCount());
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    // ================================================================== //
    //  Phase 3 — Search & Retrieval
    // ================================================================== //

    private void phase3Menu() {
        System.out.println("\n=== Phase 3: Search & Retrieval ===");
        System.out.println("  a) Find flights in price range (TreeMap range query)");
        System.out.println("  b) Look up passenger by PNR (HashMap O(1))");
        System.out.println("  c) Search passengers by name (KMP algorithm)");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim().toLowerCase();
        switch (c) {
            case "a" -> priceRangeSearch();
            case "b" -> pnrLookup();
            case "c" -> kmpNameSearch();
            default  -> System.out.println("  [!] Unknown option.");
        }
    }

    private void priceRangeSearch() {
        try {
            System.out.print("  Min price (USD): ");
            double min = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("  Max price (USD): ");
            double max = Double.parseDouble(scanner.nextLine().trim());
            List<Flight> results = svc.prices.findInPriceRange(min, max);
            System.out.printf("  Found %d flight(s) in range [$%.2f, $%.2f]:%n", results.size(), min, max);
            results.forEach(f -> System.out.printf("    %s  $%.2f%n", f, f.getCost()));
            if (results.isEmpty()) System.out.println("    (none)");
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid number.");
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void pnrLookup() {
        System.out.print("  PNR: ");
        String pnr = scanner.nextLine().trim().toUpperCase();
        Passenger p = svc.registry.findByPnr(pnr);
        if (p == null) {
            System.out.println("  [!] No passenger found with PNR: " + pnr);
        } else {
            System.out.println("  Found: " + p);
        }
    }

    private void kmpNameSearch() {
        System.out.print("  Name fragment to search (KMP): ");
        String fragment = scanner.nextLine().trim();
        List<Passenger> results = svc.registry.searchByName(fragment);
        System.out.printf("  KMP found %d passenger(s) matching '%s':%n", results.size(), fragment);
        results.forEach(p -> System.out.println("    " + p));
        if (results.isEmpty()) System.out.println("    (none)");
    }

    // ================================================================== //
    //  Phase 4 — Analytics & Sorting
    // ================================================================== //

    private void phase4Menu() {
        System.out.println("\n=== Phase 4: Analytics & Sorting ===");
        System.out.println("  a) Sort schedule — QuickSort");
        System.out.println("  b) Sort schedule — MergeSort");
        System.out.println("  c) Compare QuickSort vs MergeSort on same dataset");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim().toLowerCase();
        switch (c) {
            case "a" -> { SortStats s = svc.analytics.sortByDepartureQuickSort(svc.allFlights);
                          System.out.println("  " + s); showSortedSchedule(); }
            case "b" -> { SortStats s = svc.analytics.sortByDepartureMergeSort(svc.allFlights);
                          System.out.println("  " + s); showSortedSchedule(); }
            case "c" -> svc.analytics.compareAlgorithms(svc.allFlights);
            default  -> System.out.println("  [!] Unknown option.");
        }
    }

    private void showSortedSchedule() {
        System.out.println("  Sorted flight schedule (by departure):");
        svc.allFlights.forEach(f ->
                System.out.printf("    %s  %s -> %s  dep=%s  $%.2f%n",
                        f.getFlightId(), f.getOrigin(), f.getDestination(),
                        f.getDepartureTime().toLocalTime(), f.getCost()));
    }

    // ================================================================== //
    //  Phase 5 — Contingency Routing
    // ================================================================== //

    private void phase5Menu() {
        System.out.println("\n=== Phase 5: Contingency Routing (Backtracking) ===");
        System.out.println("  Closed airports: " + svc.contingency.getClosedAirports());
        System.out.println("  a) Close an airport");
        System.out.println("  b) Reopen an airport");
        System.out.println("  c) Find all alternative paths (backtracking)");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim().toLowerCase();
        switch (c) {
            case "a" -> {
                System.out.print("  Airport code to close: ");
                String code = scanner.nextLine().trim().toUpperCase();
                try { svc.contingency.closeAirport(code); }
                catch (Exception e) { System.out.println("  [!] " + e.getMessage()); }
            }
            case "b" -> {
                System.out.print("  Airport code to reopen: ");
                String code = scanner.nextLine().trim().toUpperCase();
                svc.contingency.openAirport(code);
            }
            case "c" -> findAlternativeRoutes();
            default  -> System.out.println("  [!] Unknown option.");
        }
    }

    private void findAlternativeRoutes() {
        System.out.print("  Source airport code: ");
        String from = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Destination airport code: ");
        String to   = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Max hops (e.g. 5): ");
        int hops = 5;
        try { hops = Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException ignored) {}

        try {
            List<List<String>> paths = svc.contingency.findAlternativePaths(from, to, hops);
            System.out.printf("  Found %d alternative path(s) (avoiding: %s):%n",
                    paths.size(), svc.contingency.getClosedAirports());
            if (paths.isEmpty()) {
                System.out.println("    No alternative paths found.");
            }
            int i = 1;
            for (List<String> path : paths) {
                System.out.printf("    Path %d: %s%n", i++, String.join(" -> ", path));
            }
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   SkyNet — Global Aviation Logistics System          ║");
        System.out.println("║   BTEC Unit 26 — Data Structures & Algorithms        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("  Demo data loaded: 10 airports, 22 routes, 15 passengers");
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("┌─ Main Menu ────────────────────────────────────────┐");
        System.out.println("│  1. Flight Network     (Graph, Dijkstra, BF, MST)  │");
        System.out.println("│  2. Check-in & Boarding (PriorityQueue, Queue, Stack)│");
        System.out.println("│  3. Search & Retrieval  (TreeMap, HashMap, KMP)    │");
        System.out.println("│  4. Schedule Analytics  (QuickSort vs MergeSort)   │");
        System.out.println("│  5. Contingency Routing (Backtracking DFS)         │");
        System.out.println("│  0. Exit                                            │");
        System.out.println("└────────────────────────────────────────────────────┘");
        System.out.print("Select: ");
    }
}