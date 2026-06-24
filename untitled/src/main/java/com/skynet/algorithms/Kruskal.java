package com.skynet.algorithms;

import com.skynet.domain.Edge;

import java.util.*;

public final class Kruskal {

    private Kruskal() { /* utility class */ }

    public static List<Edge> computeMST(List<Edge> edges, Set<String> allCodes) {
        Objects.requireNonNull(edges,    "edges must not be null");
        Objects.requireNonNull(allCodes, "allCodes must not be null");

        if (allCodes.isEmpty()) return Collections.emptyList();

        // Step 1: de-duplicate directed edges into undirected form.
        // For each pair (u,v), keep the minimum-weight occurrence.
        Map<String, Double> undirectedWeights = new LinkedHashMap<>();
        for (Edge e : edges) {
            String key = e.from().compareTo(e.to()) <= 0
                    ? e.from() + "#" + e.to()
                    : e.to()   + "#" + e.from();
            undirectedWeights.merge(key, e.weight(), Math::min);
        }

        // Reconstruct undirected edge list
        List<Edge> undirected = new ArrayList<>();
        for (Map.Entry<String, Double> entry : undirectedWeights.entrySet()) {
            String[] parts = entry.getKey().split("#");
            undirected.add(new Edge(parts[0], parts[1], entry.getValue()));
        }

        // Step 2: sort edges by weight (hand-sort using Arrays.sort on an array
        // to demonstrate sort usage; the sort itself is JDK Timsort —
        // the algorithm focus here is on Kruskal's logic and the DSU).
        undirected.sort(Comparator.comparingDouble(Edge::weight));

        // Step 3: Union-Find over all airport codes
        UnionFind uf = new UnionFind(allCodes);

        // Step 4: Kruskal's greedy selection
        List<Edge> mst        = new ArrayList<>();
        int        targetSize = allCodes.size() - 1; // MST has V-1 edges

        for (Edge e : undirected) {
            if (mst.size() == targetSize) break;
            if (!uf.connected(e.from(), e.to())) {
                uf.union(e.from(), e.to());
                mst.add(e);
            }
        }

        if (mst.size() < targetSize) {
            throw new IllegalArgumentException(
                    "Flight network is disconnected — no spanning tree exists");
        }

        return Collections.unmodifiableList(mst);
    }

    // ================================================================== //
    //  Inner class: Union-Find (Disjoint Set Union)
    // ================================================================== //

    public static class UnionFind {

        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> rank  = new HashMap<>();

        public UnionFind(Set<String> codes) {
            for (String code : codes) {
                parent.put(code, code); // each node is its own root
                rank.put(code, 0);
            }
        }

        public String find(String x) {
            if (!parent.get(x).equals(x)) {
                // Path compression: make x point directly to the root
                parent.put(x, find(parent.get(x)));
            }
            return parent.get(x);
        }

        public void union(String a, String b) {
            String ra = find(a), rb = find(b);
            if (ra.equals(rb)) return; // already in same component

            int rankA = rank.get(ra), rankB = rank.get(rb);
            if (rankA < rankB) {
                parent.put(ra, rb);              // attach lower-rank under higher
            } else if (rankA > rankB) {
                parent.put(rb, ra);
            } else {
                parent.put(rb, ra);
                rank.put(ra, rankA + 1);         // equal rank: bump winner's rank
            }
        }

        public boolean connected(String a, String b) {
            return find(a).equals(find(b));
        }
    }
}