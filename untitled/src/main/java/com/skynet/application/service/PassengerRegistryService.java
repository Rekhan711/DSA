package com.skynet.application.service;

import com.skynet.algorithms.KMP;
import com.skynet.application.exception.DuplicatePnrException;
import com.skynet.application.port.IMap;
import com.skynet.domain.Passenger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class PassengerRegistryService {

    private final IMap<String, Passenger> registry;

    public PassengerRegistryService(IMap<String, Passenger> registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    public void register(Passenger passenger) {
        Objects.requireNonNull(passenger, "passenger must not be null");
        if (registry.containsKey(passenger.getPnr())) {
            throw new DuplicatePnrException(passenger.getPnr());
        }
        registry.put(passenger.getPnr(), passenger);
    }

    public Passenger findByPnr(String pnr) {
        Objects.requireNonNull(pnr, "pnr must not be null");
        return registry.get(pnr.toUpperCase());
    }

    public List<Passenger> searchByName(String nameFragment) {
        Objects.requireNonNull(nameFragment, "nameFragment must not be null");
        if (nameFragment.isBlank()) return new ArrayList<>(registry.values());

        Collection<Passenger> all = registry.values();
        List<Passenger> results = new ArrayList<>();

        for (Passenger p : all) {
            // KMP.contains runs in O(|name| + |fragment|) per passenger.
            // For a manifest of N passengers each with average name length L:
            // total = O(N * (L + m)) which equals O(N*L + N*m) — linear in manifest size.
            if (KMP.contains(p.getName(), nameFragment)) {
                results.add(p);
            }
        }
        return results;
    }

    public void deregister(String pnr) {
        Objects.requireNonNull(pnr, "pnr must not be null");
        registry.remove(pnr.toUpperCase());
    }

    public int size() { return registry.size(); }
}