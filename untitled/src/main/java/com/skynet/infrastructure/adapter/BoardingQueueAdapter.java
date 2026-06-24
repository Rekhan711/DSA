package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IQueue;
import com.skynet.domain.Passenger;
import com.skynet.infrastructure.datastructure.CircularArrayQueue;

public class BoardingQueueAdapter implements IQueue<Passenger> {

    private final CircularArrayQueue<Passenger> queue =
            new CircularArrayQueue<>("boarding gate queue");

    @Override
    public void enqueue(Passenger item) {
        if (item == null) throw new IllegalArgumentException("Passenger must not be null");
        queue.enqueue(item);
    }

    @Override
    public Passenger dequeue() {
        return queue.dequeue();
    }

    @Override
    public Passenger peek() {
        return queue.front();
    }

    @Override
    public Passenger front() {
        return queue.front();
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    @Override
    public int size() {
        return queue.size();
    }
}
