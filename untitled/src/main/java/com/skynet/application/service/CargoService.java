package com.skynet.application.service;

import com.skynet.application.port.IStack;

import java.util.Objects;

public class CargoService {

    private final IStack<String> cargoHold;

    public CargoService(IStack<String> cargoHold) {
        this.cargoHold = Objects.requireNonNull(cargoHold, "cargoHold must not be null");
    }

    public void loadLuggage(String luggageTag) {
        Objects.requireNonNull(luggageTag, "luggageTag must not be null");
        if (luggageTag.isBlank()) throw new IllegalArgumentException("luggageTag must not be blank");
        cargoHold.push(luggageTag);
    }

    public String unloadLuggage() {
        return cargoHold.pop();
    }

    public String peekTop() {
        return cargoHold.peek();
    }

    public int cargoCount() { return cargoHold.size(); }

    public boolean isEmpty() { return cargoHold.isEmpty(); }
}