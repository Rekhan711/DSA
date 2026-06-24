package com.skynet.infrastructure;

import com.skynet.domain.Passenger;
import com.skynet.domain.TicketClass;
import com.skynet.infrastructure.adapter.PassengerMapAdapter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PassengerMapAdapterTest {

    private static Passenger p(String pnr) {
        return new Passenger(pnr, "Name " + pnr, TicketClass.ECONOMY,
                LocalDateTime.of(2026, 1, 1, 8, 0));
    }

    @Test
    void putAndGet_returnsCorrectValue() {
        PassengerMapAdapter<String, Passenger> map = new PassengerMapAdapter<>();
        Passenger pass = p("ABC123");
        map.put("ABC123", pass);
        assertSame(pass, map.get("ABC123"));
    }

    @Test
    void get_unknownKey_returnsNull() {
        PassengerMapAdapter<String, Passenger> map = new PassengerMapAdapter<>();
        assertNull(map.get("NOTEXIST"));
    }

    @Test
    void containsKey_trueForExisting_falseForMissing() {
        PassengerMapAdapter<String, Passenger> map = new PassengerMapAdapter<>();
        map.put("K1", p("K1"));
        assertTrue(map.containsKey("K1"));
        assertFalse(map.containsKey("K2"));
    }

    @Test
    void remove_reducesSize() {
        PassengerMapAdapter<String, Passenger> map = new PassengerMapAdapter<>();
        map.put("K1", p("K1"));
        assertEquals(1, map.size());
        map.remove("K1");
        assertEquals(0, map.size());
        assertFalse(map.containsKey("K1"));
    }

    @Test
    void overwrite_replacesValue() {
        PassengerMapAdapter<String, Passenger> map = new PassengerMapAdapter<>();
        map.put("K1", p("OLD"));
        Passenger newPass = p("NEW");
        map.put("K1", newPass);
        assertSame(newPass, map.get("K1"));
        assertEquals(1, map.size());
    }
}