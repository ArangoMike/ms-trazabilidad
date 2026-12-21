package com.pragma.plazoleta.traceability.domain.model;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record RestaurantEfficiency(List<OrderEfficiency> orders, List<EmployeeEfficiency> employeeRanking) {

    public static final Set<OrderStatus> REQUIRED_STATUSES =
            Set.of(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, OrderStatus.DELIVERED);

    public static RestaurantEfficiency empty() {
        return new RestaurantEfficiency(List.of(), List.of());
    }

    public static RestaurantEfficiency from(List<OrderTrace> traces) {
        List<OrderEfficiency> orders = traces.stream()
                .collect(Collectors.groupingBy(OrderTrace::orderId))
                .values().stream()
                .map(OrderEfficiency::from)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(OrderEfficiency::deliveredAt).reversed())
                .toList();
        return new RestaurantEfficiency(orders, rankEmployees(orders));
    }

    private static List<EmployeeEfficiency> rankEmployees(List<OrderEfficiency> orders) {
        return orders.stream()
                .filter(order -> order.employeeId() != null)
                .collect(Collectors.groupingBy(OrderEfficiency::employeeId))
                .entrySet().stream()
                .map(entry -> EmployeeEfficiency.of(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(EmployeeEfficiency::averageDuration)
                        .thenComparing(EmployeeEfficiency::employeeId))
                .toList();
    }
}
