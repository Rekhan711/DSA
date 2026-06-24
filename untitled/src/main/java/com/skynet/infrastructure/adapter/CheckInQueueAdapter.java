package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IPriorityQueue;
import com.skynet.domain.Passenger;
import com.skynet.infrastructure.datastructure.BinaryMaxHeap;

public class CheckInQueueAdapter implements IPriorityQueue<Passenger> {

    private final BinaryMaxHeap<Passenger> heap = new BinaryMaxHeap<>(
            "check-in queue",
            (a, b) -> {
                int priority = Integer.compare(
                        a.getTicketClass().getPriority(),
                        b.getTicketClass().getPriority());
                if (priority != 0) return priority;
                return b.getCheckInTime().compareTo(a.getCheckInTime());
            }
    );

    @Override
    public void enqueue(Passenger item) {
        if (item == null) throw new IllegalArgumentException("Passenger must not be null");
        heap.insert(item);
    }

    @Override
    public Passenger dequeue() {
        return heap.extractMax();
    }

    @Override
    public Passenger peek() {
        return heap.peekMax();
    }

    @Override
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    @Override
    public int size() {
        return heap.size();
    }
}
