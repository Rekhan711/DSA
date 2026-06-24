package com.skynet.application.port;

import com.skynet.application.exception.EmptyStructureException;

public interface IStack<T> {

    void push(T item);

    T pop();

    T peek();

    boolean isEmpty();

    int size();
}