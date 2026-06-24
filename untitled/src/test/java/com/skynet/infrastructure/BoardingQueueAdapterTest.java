package com.skynet.infrastructure;

import com.skynet.application.exception.QueueUnderflowException;
import com.skynet.domain.Passenger;
import com.skynet.domain.TicketClass;
import com.skynet.infrastructure.adapter.BoardingQueueAdapter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BoardingQueueAdapterTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 8, 0);

    private Passenger passenger(String pnr) {
        return new Passenger(pnr, "Name " + pnr, TicketClass.ECONOMY, NOW);
    }

    @Test
    void enqueueDequeue_fifoOrder() {
        BoardingQueueAdapter queue = new BoardingQueueAdapter();

        queue.enqueue(passenger("P1"));
        queue.enqueue(passenger("P2"));

        assertEquals("P1", queue.front().getPnr());
        assertEquals("P1", queue.dequeue().getPnr());
        assertEquals("P2", queue.dequeue().getPnr());
        assertTrue(queue.isEmpty());
    }

    @Test
    void emptyQueue_dequeueFrontPeek_throwUnderflow() {
        BoardingQueueAdapter queue = new BoardingQueueAdapter();

        assertThrows(QueueUnderflowException.class, queue::dequeue);
        assertThrows(QueueUnderflowException.class, queue::front);
        assertThrows(QueueUnderflowException.class, queue::peek);
    }

    @Test
    void singleElement_boundaryCase() {
        BoardingQueueAdapter queue = new BoardingQueueAdapter();

        queue.enqueue(passenger("ONLY"));

        assertEquals(1, queue.size());
        assertEquals("ONLY", queue.dequeue().getPnr());
        assertEquals(0, queue.size());
    }
}
