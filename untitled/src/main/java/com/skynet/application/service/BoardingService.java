package com.skynet.application.service;

import com.skynet.application.port.IQueue;
import com.skynet.domain.Passenger;

import java.util.Objects;

public class BoardingService {

    private final IQueue<Passenger> gate;

    public BoardingService(IQueue<Passenger> gate) {
        this.gate = Objects.requireNonNull(gate, "gate must not be null");
    }

    public void addToGate(Passenger passenger) {
        Objects.requireNonNull(passenger, "passenger must not be null");
        gate.enqueue(passenger);
    }

    public Passenger boardNext() {
        return gate.dequeue();
    }

    public Passenger peekGate() {
        return gate.peek();
    }

    public int gateSize() { return gate.size(); }

    public boolean gateEmpty() { return gate.isEmpty(); }
}