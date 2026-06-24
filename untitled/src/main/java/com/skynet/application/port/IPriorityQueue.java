package com.skynet.application.port;

import com.skynet.application.exception.EmptyStructureException;

public interface IPriorityQueue<T> {

    void enqueue(T item);

    T dequeue();

    T peek();

    boolean isEmpty();

    int size();
}