package com.pragma.plazoleta.traceability.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestaurantEfficiencyTest {

    private static final Instant START = Instant.parse("2026-12-19T17:00:00Z");
    private static final Long FAST_EMPLOYEE = 15L;
    private static final Long SLOW_EMPLOYEE = 16L;

    @Test
    void from_computesTheTimeOfEachDeliveredOrderFromCreationToDelivery() {
        List<OrderTrace> traces = deliveredOrder(1L, FAST_EMPLOYEE, 0, 20);

        RestaurantEfficiency efficiency = RestaurantEfficiency.from(traces);

        OrderEfficiency order = efficiency.orders().getFirst();
        assertEquals(1L, order.orderId());
        assertEquals(FAST_EMPLOYEE, order.employeeId());
        assertEquals(START, order.createdAt());
        assertEquals(START.plus(Duration.ofMinutes(20)), order.deliveredAt());
        assertEquals(Duration.ofMinutes(20), order.duration());
    }

    @Test
    void from_ignoresCancelledAndInProgressOrders() {
        List<OrderTrace> traces = new ArrayList<>(deliveredOrder(1L, FAST_EMPLOYEE, 0, 20));
        traces.add(trace(2L, null, OrderStatus.PENDING, 0));
        traces.add(trace(3L, null, OrderStatus.PENDING, 0));
        traces.add(trace(3L, FAST_EMPLOYEE, OrderStatus.IN_PREPARATION, 5));

        RestaurantEfficiency efficiency = RestaurantEfficiency.from(traces);

        assertEquals(List.of(1L), efficiency.orders().stream().map(OrderEfficiency::orderId).toList());
    }

    @Test
    void from_listsOrdersFromTheMostRecentDelivery() {
        List<OrderTrace> traces = new ArrayList<>(deliveredOrder(1L, FAST_EMPLOYEE, 0, 20));
        traces.addAll(deliveredOrder(2L, FAST_EMPLOYEE, 30, 45));
        traces.addAll(deliveredOrder(3L, SLOW_EMPLOYEE, 10, 40));

        RestaurantEfficiency efficiency = RestaurantEfficiency.from(traces);

        assertEquals(List.of(2L, 3L, 1L), efficiency.orders().stream().map(OrderEfficiency::orderId).toList());
    }

    @Test
    void from_ranksEmployeesByAverageTimeFromLowestToHighest() {
        List<OrderTrace> traces = new ArrayList<>(deliveredOrder(1L, SLOW_EMPLOYEE, 0, 40));
        traces.addAll(deliveredOrder(2L, SLOW_EMPLOYEE, 0, 20));
        traces.addAll(deliveredOrder(3L, FAST_EMPLOYEE, 0, 10));
        traces.addAll(deliveredOrder(4L, FAST_EMPLOYEE, 0, 20));

        List<EmployeeEfficiency> ranking = RestaurantEfficiency.from(traces).employeeRanking();

        assertEquals(List.of(
                new EmployeeEfficiency(FAST_EMPLOYEE, Duration.ofMinutes(15), 2),
                new EmployeeEfficiency(SLOW_EMPLOYEE, Duration.ofMinutes(30), 2)), ranking);
    }

    @Test
    void from_creditsTheOrderToTheEmployeeWhoAssignedIt() {
        List<OrderTrace> traces = List.of(
                trace(1L, null, OrderStatus.PENDING, 0),
                trace(1L, FAST_EMPLOYEE, OrderStatus.IN_PREPARATION, 5),
                trace(1L, FAST_EMPLOYEE, OrderStatus.READY, 15),
                trace(1L, SLOW_EMPLOYEE, OrderStatus.DELIVERED, 20));

        RestaurantEfficiency efficiency = RestaurantEfficiency.from(traces);

        assertEquals(FAST_EMPLOYEE, efficiency.orders().getFirst().employeeId());
        assertEquals(List.of(FAST_EMPLOYEE),
                efficiency.employeeRanking().stream().map(EmployeeEfficiency::employeeId).toList());
    }

    @Test
    void from_whenOrderHasNoAssignmentTrace_keepsItWithoutEmployeeAndOutOfTheRanking() {
        List<OrderTrace> traces = List.of(
                trace(1L, null, OrderStatus.PENDING, 0),
                trace(1L, FAST_EMPLOYEE, OrderStatus.DELIVERED, 20));

        RestaurantEfficiency efficiency = RestaurantEfficiency.from(traces);

        assertNull(efficiency.orders().getFirst().employeeId());
        assertTrue(efficiency.employeeRanking().isEmpty());
    }

    @Test
    void from_withoutDeliveredOrders_returnsEmptyLists() {
        RestaurantEfficiency efficiency = RestaurantEfficiency.from(List.of(trace(1L, null, OrderStatus.PENDING, 0)));

        assertEquals(RestaurantEfficiency.empty(), efficiency);
    }

    private List<OrderTrace> deliveredOrder(Long orderId, Long employeeId, int createdMinute, int deliveredMinute) {
        return List.of(
                trace(orderId, null, OrderStatus.PENDING, createdMinute),
                trace(orderId, employeeId, OrderStatus.IN_PREPARATION, createdMinute + 1),
                trace(orderId, employeeId, OrderStatus.DELIVERED, deliveredMinute));
    }

    private OrderTrace trace(Long orderId, Long employeeId, OrderStatus status, int minute) {
        return new OrderTrace(null, orderId, 7L, 10L, 2L, employeeId, null, status,
                START.plus(Duration.ofMinutes(minute)));
    }
}
