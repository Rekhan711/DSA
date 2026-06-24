package com.skynet.algorithms;

import java.util.List;

public final class ShortestPathResult {

    private final List<String> path;         // ordered airport codes
    private final double       totalWeight;  // total cost / distance / duration

    public ShortestPathResult(List<String> path, double totalWeight) {
        this.path        = List.copyOf(path);   // defensive copy + immutability
        this.totalWeight = totalWeight;
    }

    public List<String> getPath()        { return path; }

    public double       getTotalWeight() { return totalWeight; }

    @Override
    public String toString() {
        return String.join(" -> ", path) + String.format(" (total: %.2f)", totalWeight);
    }
}