package com.pragma.plazoleta.traceability.domain.model;

import com.pragma.plazoleta.traceability.domain.exception.InvalidOrderTraceException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTimelineTest {

    private static final Instant CREATED = Instant.parse("2026-12-19T17:00:00Z");

    @Test
    void from_sortsChronologicallyAndComputesTimeInEachStatus() {
        OrderTrace delivered = trace(OrderStatus.READY, OrderStatus.DELIVERED, CREATED.plus(Duration.ofMinutes(40)));
        OrderTrace pending = trace(null, OrderStatus.PENDING, CREATED);
        OrderTrace ready = trace(OrderStatus.IN_PREPARATION, OrderStatus.READY, CREATED.plus(Duration.ofMinutes(30)));
        OrderTrace inPreparation = trace(OrderStatus.PENDING, OrderStatus.IN_PREPARATION,
                CREATED.plus(Duration.ofMinutes(5)));

        List<TraceEntry> entries = OrderTimeline.from(List.of(delivered, pending, ready, inPreparation));

        assertEquals(List.of(pending, inPreparation, ready, delivered),
                entries.stream().map(TraceEntry::trace).toList());
        assertEquals(Duration.ofMinutes(5), entries.get(0).durationInStatus());
        assertEquals(Duration.ofMinutes(25), entries.get(1).durationInStatus());
        assertEquals(Duration.ofMinutes(10), entries.get(2).durationInStatus());
        assertNull(entries.get(3).durationInStatus());
    }

    @Test
    void from_withNoTraces_returnsEmptyTimeline() {
        assertTrue(OrderTimeline.from(List.of()).isEmpty());
    }

    @Test
    void orderTrace_withoutRequiredData_throwsInvalidOrderTrace() {
        assertThrows(InvalidOrderTraceException.class,
                () -> new OrderTrace(null, null, 7L, 10L, 2L, null, null, OrderStatus.PENDING, CREATED));
        assertThrows(InvalidOrderTraceException.class,
                () -> new OrderTrace(null, 1L, 7L, 10L, 2L, null, null, null, CREATED));
        assertThrows(InvalidOrderTraceException.class,
                () -> new OrderTrace(null, 1L, 7L, 10L, 2L, null, null, OrderStatus.PENDING, null));
    }

    @Test
    void belongsTo_comparesTheCustomer() {
        OrderTrace trace = trace(null, OrderStatus.PENDING, CREATED);

        assertTrue(trace.belongsTo(7L));
        assertFalse(trace.belongsTo(8L));
    }

    private OrderTrace trace(OrderStatus previous, OrderStatus next, Instant at) {
        return new OrderTrace(null, 1L, 7L, 10L, 2L, 15L, previous, next, at);
    }
}
