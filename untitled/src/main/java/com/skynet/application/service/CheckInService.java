package com.skynet.application.service;

import com.skynet.application.port.IPriorityQueue;
import com.skynet.domain.Passenger;

import java.util.Objects;

public class CheckInService {

    private final IPriorityQueue<Passenger> queue;

    public CheckInService(IPriorityQueue<Passenger> queue) {
        this.queue = Objects.requireNonNull(queue, "queue must not be null");
    }

    public void checkIn(Passenger passenger) {
        Objects.requireNonNull(passenger, "passenger must not be null");
        queue.enqueue(passenger);
    }

    public Passenger processNext() {
        return queue.dequeue();
    }

    public Passenger peekNext() {
        return queue.peek();
    }

    public int queueSize() { return queue.size(); }

    public boolean isEmpty() { return queue.isEmpty(); }
}