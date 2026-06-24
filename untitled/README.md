# SkyNet — Global Aviation Logistics & Management System

BTEC Unit 26 — Data Structures & Algorithms academic project.

## Build & Run

### Prerequisites
- Java 17+
- Apache Maven 3.8+

### Build
```bash
mvn clean package -q
```

### Run (interactive console menu)
```bash
java -jar target/skynet-1.0.0.jar
```
Or:
```bash
mvn exec:java -Dexec.mainClass=com.skynet.Main -q
```

### Run tests
```bash
mvn test
```

---

## Project Structure

```
src/main/java/com/skynet/
├── Main.java                          Entry point
├── domain/                            Pure business entities (no framework deps)
│   ├── Airport.java                   Graph vertex; holds IATA code + open/closed flag
│   ├── Edge.java                      Directed weighted graph edge (record)
│   ├── Flight.java                    Scheduled flight (cost, distance, departure)
│   ├── Passenger.java                 Passenger with PNR + ticket class
│   ├── Booking.java                   Link between Passenger and Flight
│   └── TicketClass.java               Enum: PLATINUM(3) > GOLD(2) > ECONOMY(1)
├── application/
│   ├── port/                          Dependency-inversion interfaces
│   │   ├── IGraph.java
│   │   ├── IPriorityQueue.java
│   │   ├── IQueue.java
│   │   ├── IStack.java
│   │   ├── IMap.java
│   │   └── IPriceIndex.java
│   ├── exception/
│   │   ├── RouteNotFoundException.java
│   │   ├── DuplicatePnrException.java
│   │   └── EmptyStructureException.java
│   └── service/                       Use-case classes (depend on ports, not concrete)
│       ├── FlightNetworkService.java  Phase 1: graph + Dijkstra/BF/Kruskal
│       ├── CheckInService.java        Phase 2: priority check-in
│       ├── BoardingService.java       Phase 2: boarding gate FIFO
│       ├── CargoService.java          Phase 2: cargo hold LIFO
│       ├── PriceSearchService.java    Phase 3: TreeMap range queries
│       ├── PassengerRegistryService.java Phase 3: HashMap + KMP search
│       ├── ScheduleAnalyticsService.java Phase 4: QuickSort / MergeSort comparison
│       └── ContingencyService.java   Phase 5: backtracking router
├── infrastructure/adapter/            Concrete adapters (depend on ports)
│   ├── FlightGraphAdapter.java        HashMap<String, List<Edge>> adjacency list
│   ├── CheckInQueueAdapter.java       PriorityQueue<Passenger> with comparator
│   ├── BoardingQueueAdapter.java      ArrayDeque (FIFO)
│   ├── CargoStackAdapter.java         ArrayDeque (LIFO stack)
│   ├── PassengerMapAdapter.java       HashMap<String, Passenger>
│   └── PriceIndexAdapter.java         TreeMap<Double, List<Flight>>
├── algorithms/                        Stateless hand-written algorithms
│   ├── Dijkstra.java                  O((V+E)logV) shortest path
│   ├── BellmanFord.java               O(V·E) shortest path; negative-cycle detection
│   ├── Kruskal.java                   O(E log E) MST + inner UnionFind (DSU)
│   ├── QuickSort.java                 O(n log n) avg, in-place, with stats counter
│   ├── MergeSort.java                 O(n log n) guaranteed, stable, with stats counter
│   ├── SortHarness.java               Side-by-side comparison harness
│   ├── SortStats.java                 Comparisons / moves / time record
│   ├── KMP.java                       O(n+m) string search with failure function
│   ├── BacktrackingRouter.java        DFS backtracking for all simple paths
│   └── ShortestPathResult.java        Immutable result DTO
└── presentation/
    ├── ConsoleMenu.java               Interactive CLI (no concrete structure imports)
    └── DemoData.java                  Seeds 10 airports, 22 routes, 15 passengers
```

---

## Architecture — Clean Architecture

Dependencies point **inward only**:

```
presentation → application services → port interfaces ← infrastructure adapters
                                   ↓
                               algorithms ← domain
```

Key rules enforced:
- **DIP**: Services depend on `IGraph`, `IPriorityQueue`, etc. — never on HashMap/PriorityQueue.
- **SRP**: Each class has one reason to change (algorithms separate from data access).
- **OCP**: Sorting strategies behind `Comparator<Flight>`; graph implementations swappable.
- **LSP**: Any `IQueue` / `IGraph` adapter is drop-in replaceable.
- **ISP**: Six small focused port interfaces instead of one fat DataStructure interface.

---

## Five Phases at a Glance

| Phase | Feature | Structure | Algorithm |
|-------|---------|-----------|-----------|
| 1 | Flight network | HashMap adjacency list | Dijkstra, Bellman-Ford, Kruskal+DSU |
| 2 | Check-in / boarding / cargo | PriorityQueue, ArrayDeque (queue & stack) | — |
| 3 | Ticket search / passenger lookup | TreeMap (range), HashMap (O(1)) | KMP |
| 4 | Schedule analytics | — | QuickSort, MergeSort (comparison harness) |
| 5 | Contingency routing | — | Recursive backtracking DFS |

See `DSA_USAGE.md` for the full data-structure and algorithm justification table.cls
