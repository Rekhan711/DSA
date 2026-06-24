package com.skynet.domain;

public record Edge(String from, String to, double weight) {

    public Edge {
        if (weight < 0) {
            throw new IllegalArgumentException(
                    "Edge weight must be non-negative; got " + weight);
        }
    }
}