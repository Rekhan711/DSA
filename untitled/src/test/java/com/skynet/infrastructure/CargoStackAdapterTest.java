package com.skynet.infrastructure;

import com.skynet.application.exception.StackOverflowException;
import com.skynet.application.exception.StackUnderflowException;
import com.skynet.infrastructure.adapter.CargoStackAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CargoStackAdapterTest {

    @Test
    void pushPopPeek_lifoOrder() {
        CargoStackAdapter<String> stack = new CargoStackAdapter<>();

        stack.push("BAG-1");
        stack.push("BAG-2");

        assertEquals("BAG-2", stack.peek());
        assertEquals("BAG-2", stack.pop());
        assertEquals("BAG-1", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void emptyStack_popAndPeek_throwUnderflow() {
        CargoStackAdapter<String> stack = new CargoStackAdapter<>();

        assertThrows(StackUnderflowException.class, stack::pop);
        assertThrows(StackUnderflowException.class, stack::peek);
    }

    @Test
    void singleElement_boundaryCase() {
        CargoStackAdapter<String> stack = new CargoStackAdapter<>();

        stack.push("ONLY");

        assertEquals(1, stack.size());
        assertEquals("ONLY", stack.pop());
        assertEquals(0, stack.size());
    }

    @Test
    void fullCapacity_pushThrowsOverflow() {
        CargoStackAdapter<String> stack = new CargoStackAdapter<>(1);

        stack.push("BAG-1");

        assertThrows(StackOverflowException.class, () -> stack.push("BAG-2"));
    }
}
