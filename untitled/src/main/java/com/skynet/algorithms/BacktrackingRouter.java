package com.skynet.algorithms;

import com.skynet.domain.Edge;

import java.util.*;

public final class BacktrackingRouter {

    private BacktrackingRouter() { /* utility class */ }

    public static List<List<String>> findAllPaths(
            Map<String, List<Edge>> graph,
            Set<String> closedAirports,
            String source,
            String target,
            int maxHops) {

        Objects.requireNonNull(graph,          "graph must not be null");
        Objects.requireNonNull(closedAirports, "closedAirports must not be null");
        Objects.requireNonNull(source,         "source must not be null");
        Objects.requireNonNull(target,         "target must not be null");

        if (!graph.containsKey(source)) {
            throw new IllegalArgumentException("Source airport not in graph: " + source);
        }
        if (!graph.containsKey(target)) {
            throw new IllegalArgumentException("Target airport not in graph: " + target);
        }
        if (closedAirports.contains(source)) {
            throw new com.skynet.application.exception.RouteNotFoundException(
                    "Source airport is closed: " + source);
        }
        if (closedAirports.contains(target)) {
            throw new com.skynet.application.exception.RouteNotFoundException(
                    "Target airport is closed: " + target);
        }

        List<List<String>> results = new ArrayList<>();
        Deque<String>      current = new ArrayDeque<>();
        Set<String>        visited = new HashSet<>();

        // Start DFS from source
        current.addLast(source);
        visited.add(source);
        dfs(graph, closedAirports, source, target, current, visited, results, maxHops);

        return Collections.unmodifiableList(results);
    }

    private static void dfs(
            Map<String, List<Edge>> graph,
            Set<String> closed,
            String current,
            String target,
            Deque<String> path,
            Set<String> visited,
            List<List<String>> results,
            int hopsRemaining) {

        // Base case: reached destination — record a copy of the current path
        if (current.equals(target)) {
            results.add(new ArrayList<>(path));
            return;
        }

        if (hopsRemaining == 0) return; // hop limit reached

        // Explore each outgoing edge
        List<Edge> neighbours = graph.getOrDefault(current, Collections.emptyList());
        for (Edge edge : neighbours) {
            String next = edge.to();
            // Skip: already on path (cycle) or closed (contingency)
            if (visited.contains(next) || closed.contains(next)) continue;

            // Choose
            path.addLast(next);
            visited.add(next);

            // Explore
            dfs(graph, closed, next, target, path, visited, results, hopsRemaining - 1);

            // Unchoose (backtrack)
            path.removeLast();
            visited.remove(next);
        }
    }
}