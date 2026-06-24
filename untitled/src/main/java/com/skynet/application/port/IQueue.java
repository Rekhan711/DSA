package com.skynet.application.port;

import com.skynet.application.exception.EmptyStructureException;

public interface IQueue<T> {

    void enqueue(T item);

    T dequeue();

    T peek();

    default T front() {
        return peek();
    }

    boolean isEmpty();

    int size();
}
