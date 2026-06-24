package com.skynet.infrastructure;

import com.skynet.application.exception.EmptyStructureException;
import com.skynet.domain.Passenger;
import com.skynet.domain.TicketClass;
import com.skynet.infrastructure.adapter.CheckInQueueAdapter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CheckInQueueAdapterTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 8, 0);

    private Passenger passenger(String pnr, TicketClass tc, int minuteOffset) {
        return new Passenger(pnr, "Name " + pnr, tc, NOW.plusMinutes(minuteOffset));
    }

    @Test
    void emptyQueue_dequeue_throwsEmptyStructureException() {
        CheckInQueueAdapter q = new CheckInQueueAdapter();
        assertThrows(EmptyStructureException.class, q::dequeue);
    }

    @Test
    void emptyQueue_peek_throwsEmptyStructureException() {
        CheckInQueueAdapter q = new CheckInQueueAdapter();
        assertThrows(EmptyStructureException.class, q::peek);
    }

    @Test
    void platinumBeforeGoldBeforeEconomy() {
        CheckInQueueAdapter q = new CheckInQueueAdapter();
        q.enqueue(passenger("E1", TicketClass.ECONOMY,  1));
        q.enqueue(passenger("G1", TicketClass.GOLD,     2));
        q.enqueue(passenger("P1", TicketClass.PLATINUM, 3));

        assertEquals("P1", q.dequeue().getPnr()); // PLATINUM first
        assertEquals("G1", q.dequeue().getPnr()); // then GOLD
        assertEquals("E1", q.dequeue().getPnr()); // then ECONOMY
    }

    @Test
    void tieBreak_sameClass_earlierCheckInFirst() {
        CheckInQueueAdapter q = new CheckInQueueAdapter();
        // Both GOLD, P2 checked in later → P1 should come first
        q.enqueue(passenger("P2", TicketClass.GOLD, 10));
        q.enqueue(passenger("P1", TicketClass.GOLD, 5));

        assertEquals("P1", q.dequeue().getPnr());
        assertEquals("P2", q.dequeue().getPnr());
    }

    @Test
    void priorityCollision_sameClassAndTime_eitherOrder() {
        // Two PLATINUM passengers at the exact same time — both must still be dequeued
        LocalDateTime same = NOW;
        Passenger a = new Passenger("AA", "Alice", TicketClass.PLATINUM, same);
        Passenger b = new Passenger("BB", "Bob",   TicketClass.PLATINUM, same);

        CheckInQueueAdapter q = new CheckInQueueAdapter();
        q.enqueue(a);
        q.enqueue(b);

        Passenger first  = q.dequeue();
        Passenger second = q.dequeue();
        assertNotEquals(first.getPnr(), second.getPnr()); // both dequeued, different passengers
        assertTrue(q.isEmpty());
    }

    @Test
    void sizeAndIsEmpty_correct() {
        CheckInQueueAdapter q = new CheckInQueueAdapter();
        assertTrue(q.isEmpty());
        assertEquals(0, q.size());

        q.enqueue(passenger("X", TicketClass.ECONOMY, 1));
        assertFalse(q.isEmpty());
        assertEquals(1, q.size());

        q.dequeue();
        assertTrue(q.isEmpty());
    }
}