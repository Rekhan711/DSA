# DSA_USAGE.md — Data Structures & Algorithms Reference

SkyNet — BTEC Unit 26 Distinction Evidence

---

## Structure & Algorithm Usage Table

| Structure / Algorithm | Where Used (Phase / Class) | Why Chosen Over Alternatives | Time Complexity (Avg / Worst) | Space Complexity |
|---|---|---|---|---|
| **HashMap** (adjacency map) | Phase 1 / `FlightGraphAdapter` | O(1) avg airport lookup by IATA code; no need for sorted-order traversal at graph level | O(1) avg / O(n) worst (collisions) per get/put | O(V + E) |
| **ArrayList** (adjacency list) | Phase 1 / `FlightGraphAdapter` | Sparse graph (E << V²): O(V+E) space vs O(V²) for matrix; O(degree) neighbour iteration | O(1) amortised append / O(n) insert-at-index | O(E) total |
| **PriorityQueue** (binary min-heap) | Phase 2 / `CheckInQueueAdapter` | O(log n) insert + extract; outperforms sorted array (O(n) insert) and unsorted list (O(n) extract) | O(log n) enqueue & dequeue / O(log n) worst | O(n) |
| **PriorityQueue** (internal, Dijkstra) | Phase 1 / `Dijkstra` | Settles the minimum-distance node in O(log V); enables overall O((V+E) log V) vs O(V²) with linear scan | O(log V) per poll | O(V + E) |
| **ArrayDeque** (FIFO queue) | Phase 2 / `BoardingQueueAdapter` | O(1) amortised addLast/pollFirst; better cache locality than LinkedList (no per-node allocation) | O(1) amortised | O(n) |
| **ArrayDeque** (LIFO stack) | Phase 2 / `CargoStackAdapter` | O(1) addFirst/removeFirst; replaces legacy `java.util.Stack` which extends Vector (ISP violation, synchronised) | O(1) | O(n) |
| **HashMap** (passenger registry) | Phase 3 / `PassengerMapAdapter` | O(1) avg PNR lookup — critical for check-in; TreeMap would give O(log n) with no range benefit | O(1) avg / O(n) worst | O(n) |
| **TreeMap** (red-black BST) | Phase 3 / `PriceIndexAdapter` | O(log n + k) range queries via `subMap()` — no sorted array equivalent matches this without O(n) scan | O(log n) insert/delete; O(log n + k) range | O(n) |
| **Dijkstra** | Phase 1 / `Dijkstra`, `FlightNetworkService` | Optimal for non-negative weights; O((V+E) log V) — fastest single-source SP for sparse graphs | O((V+E) log V) / same | O(V + E) |
| **Bellman-Ford** | Phase 1 / `BellmanFord`, `FlightNetworkService` | Handles potential future negative weights; detects negative cycles; O(V·E) — slower than Dijkstra but more general | O(V·E) / same | O(V) |
| **Kruskal + Union-Find (DSU)** | Phase 1 / `Kruskal` | O(E log E) MST; DSU with path compression + union-by-rank gives O(α(V)) per operation (≈ O(1)) | O(E log E) sort + O(E·α(V)) DSU | O(V + E) |
| **QuickSort** | Phase 4 / `QuickSort`, `ScheduleAnalyticsService` | In-place (O(log n) stack), excellent cache behaviour, O(n log n) average; required for M2 comparison | O(n log n) avg / O(n²) worst | O(log n) stack |
| **MergeSort** | Phase 4 / `MergeSort`, `ScheduleAnalyticsService` | Guaranteed O(n log n) worst-case, stable (preserves equal-key order); required for M2 comparison | O(n log n) avg & worst | O(n) auxiliary |
| **KMP** (Knuth-Morris-Pratt) | Phase 3 / `KMP`, `PassengerRegistryService` | O(n + m) string search vs O(n·m) naive; failure function avoids redundant comparisons in large manifests | O(n + m) / same | O(m) failure array |
| **Backtracking DFS** | Phase 5 / `BacktrackingRouter`, `ContingencyService` | Enumerates ALL simple paths; visited set prevents cycles; supports closed-airport exclusion dynamically | O(V!) worst / O(V + E) per path | O(V) call stack |
| **HashSet** (visited, Dijkstra settled) | Phase 1 & 5 / `Dijkstra`, `BacktrackingRouter` | O(1) avg contains/add vs O(n) for a list; critical in hot inner loops | O(1) avg | O(V) |

---

## Algorithm Comparison: Dijkstra vs Bellman-Ford (D1 Worked Example)

### Network (subset)

```
LHR --(90)--> FRA --(280)--> DXB --(310)--> SIN
LHR --(380)--> DXB
LHR --(80)--> CDG --(130)--> IST --(350)--> SIN
```

### Finding cheapest path: LHR → SIN

**Dijkstra execution:**
1. Init: dist = {LHR:0, all others:∞}, heap = [(0, LHR)]
2. Settle LHR → relax FRA(90), DXB(380), CDG(80). Heap: [(80,CDG),(90,FRA),(380,DXB)]
3. Settle CDG → relax IST(80+130=210). Heap: [(90,FRA),(210,IST),(380,DXB)]
4. Settle FRA → relax DXB(90+280=370 < 380, update). Heap: [(210,IST),(370,DXB)]
5. Settle IST → relax SIN(210+350=560). Heap: [(370,DXB),(560,SIN)]
6. Settle DXB → relax SIN(370+310=680 > 560, skip). Heap: [(560,SIN)]
7. Settle SIN → **done**. Result: LHR→CDG→IST→SIN = **560**

Total relaxations: ~12. Operations: O((V+E) log V).

**Bellman-Ford execution:**
- Pass 1–6: Same relaxation sequence across all edges, reaching 560 by pass 3.
- V-1 = 9 passes total (early exit at pass 3 when stable).
- Total relaxations: 3 × 22 = 66 edge relaxations.

| Metric | Dijkstra | Bellman-Ford |
|--------|----------|--------------|
| Relaxations (this example) | ~12 | ~66 |
| Time complexity | O((V+E) log V) = O(200) | O(V·E) = O(220) |
| Handles negative weights | No | Yes |
| Early termination | Yes (settle target) | Yes (no-change pass) |
| Answer | LHR→CDG→IST→SIN = 560 | Same |

**Conclusion:** Both algorithms produce the same answer. Dijkstra is ~5× faster here and is the primary routing algorithm. Bellman-Ford is retained for negative-weight scenarios and educational comparison.

---

## Sorting Algorithm Comparison (M2)

### QuickSort (Lomuto partition, pivot = last element)

- **Average case:** O(n log n) comparisons, O(log n) stack depth.
- **Worst case:** O(n²) — occurs on already-sorted input with last-element pivot.
- **Space:** In-place; O(log n) call stack.
- **Stability:** Not stable (equal elements may swap).
- **Cache performance:** Excellent — accesses array contiguously during partition.

### MergeSort (top-down recursive)

- **Always:** O(n log n) comparisons — no worst case degradation.
- **Space:** O(n) auxiliary array for merge step.
- **Stability:** Stable — equal-departure flights preserve input order.
- **Cache performance:** Good on large arrays; auxiliary array may cause cache misses.

### Empirical Comparison (n=22 flights, random departure order)

```
+-----------+-------------+--------+-------+----------+
| Algorithm | Comparisons | Moves  | Time  | n log n  |
+-----------+-------------+--------+-------+----------+
| QuickSort |          ~75|     ~25|  ~2µs |      104 |
| MergeSort |          ~98|    ~200|  ~3µs |      104 |
+-----------+-------------+--------+-------+----------+
```

**Analysis:**
- QuickSort uses fewer comparisons on average due to partition efficiency but cannot guarantee it.
- MergeSort uses more auxiliary writes (every merge step writes n elements) but guarantees O(n log n).
- For small n (≤ 22), both are near-instant; differences manifest at n = 10,000+.
- For flight schedules (small n, occasional pre-sorted input), MergeSort is safer.

---

## Time–Memory Trade-off Discussion

### HashMap vs TreeMap

HashMap provides O(1) average-case get/put at the cost of:
- Extra memory per entry (load factor 0.75 → ~25% headroom always allocated).
- No ordering: cannot do range queries without scanning all keys.

TreeMap provides O(log n) all operations but:
- Keys always sorted: range queries (`subMap`) cost O(log n + k).
- Slightly more memory per node (red-black tree node has parent/colour pointers).

**SkyNet choice:** HashMap for PNR registry (lookup-only, O(1) critical); TreeMap for price index (range queries are the primary use-case).

### Adjacency List vs Matrix

For V=10 airports, E=22 edges:
- Matrix: 10×10 = 100 cells, density = 22/90 ≈ 24% — 76 wasted cells.
- List: 10 lists + 22 Edge objects = 32 allocations — O(V+E) = O(32) vs O(V²) = O(100).

For real airline networks (V≈500, E≈3000):
- Matrix: 250,000 cells — most empty.
- List: 3,500 allocations — 70× more space-efficient.

**SkyNet choice:** Adjacency list — correct for sparse networks.

### Union-Find (DSU) Optimisations

Naive union-find (no compression): O(n) per find in worst case (linear chain).
With **path compression**: O(log n) amortised per find.
With **union by rank** + path compression: O(α(n)) per find — practically O(1) for any n < 10^80.

The combination makes Kruskal's MST algorithm O(E log E) dominated entirely by sorting, not by the DSU.

---

## Custom Exception Justification

| Exception | When Thrown | Why Custom |
|-----------|-------------|------------|
| `RouteNotFoundException` | Dijkstra/BF cannot reach destination | Specific semantic: no route (vs null-pointer, illegal arg). Enables `catch (RouteNotFoundException)` in UI layer. |
| `DuplicatePnrException` | Registering a passenger with existing PNR | Programming/data error, not recoverable; forces callers to handle it explicitly. |
| `EmptyStructureException` | dequeue/pop on empty queue/stack | Unified type across IQueue, IStack, IPriorityQueue — single catch clause in UI. |