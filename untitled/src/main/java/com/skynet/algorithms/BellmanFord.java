package com.skynet.algorithms;

import com.skynet.application.exception.RouteNotFoundException;
import com.skynet.domain.Edge;

import java.util.*;

public final class BellmanFord {

    public static final double INF = Double.MAX_VALUE / 2; // /2 to avoid overflow on add

    private BellmanFord() { /* utility class */ }

    public static ShortestPathResult compute(
            Map<String, List<Edge>> graph,
            String source,
            String target) {

        Objects.requireNonNull(graph,  "graph must not be null");
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");

        List<String> nodes    = new ArrayList<>(graph.keySet());
        int          V        = nodes.size();

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();

        // Step 1: initialise distances
        for (String n : nodes) dist.put(n, INF);
        dist.put(source, 0.0);

        // Flatten all edges for the relaxation loop — Bellman-Ford iterates
        // over all edges, not just neighbours of a settled node.
        List<Edge> allEdges = new ArrayList<>();
        for (List<Edge> edgeList : graph.values()) allEdges.addAll(edgeList);

        // Step 2: relax all edges V-1 times
        for (int i = 0; i < V - 1; i++) {
            boolean relaxed = false; // optimisation: stop early if stable
            for (Edge e : allEdges) {
                double du = dist.get(e.from());
                if (du == INF) continue; // source not yet reached
                double newDist = du + e.weight();
                if (newDist < dist.get(e.to())) {
                    dist.put(e.to(), newDist);
                    prev.put(e.to(), e.from());
                    relaxed = true;
                }
            }
            if (!relaxed) break; // converged early
        }

        // Step 3: detect negative-weight cycles (V-th relaxation pass)
        for (Edge e : allEdges) {
            double du = dist.get(e.from());
            if (du != INF && du + e.weight() < dist.get(e.to())) {
                throw new IllegalStateException(
                        "Negative-weight cycle detected in flight network");
            }
        }

        // Step 4: reconstruct path
        double totalDist = dist.getOrDefault(target, INF);
        if (totalDist >= INF) {
            throw new RouteNotFoundException(source, target);
        }

        return new ShortestPathResult(reconstructPath(prev, source, target), totalDist);
    }

    private static List<String> reconstructPath(
            Map<String, String> prev,
            String source,
            String target) {

        Deque<String> stack = new ArrayDeque<>();
        String current = target;
        while (current != null) {
            stack.push(current);
            current = prev.get(current);
        }

        List<String> path = new ArrayList<>(stack.size());
        while (!stack.isEmpty()) path.add(stack.pop());

        if (path.isEmpty() || !path.get(0).equals(source)) {
            throw new RouteNotFoundException(source, target);
        }
        return path;
    }
}