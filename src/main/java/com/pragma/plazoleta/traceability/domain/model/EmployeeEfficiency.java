package com.pragma.plazoleta.traceability.domain.model;

import java.time.Duration;
import java.util.List;

public record EmployeeEfficiency(Long employeeId, Duration averageDuration, int deliveredOrders) {

    public static EmployeeEfficiency of(Long employeeId, List<OrderEfficiency> orders) {
        Duration total = orders.stream()
                .map(OrderEfficiency::duration)
                .reduce(Duration.ZERO, Duration::plus);
        return new EmployeeEfficiency(employeeId, total.dividedBy(orders.size()), orders.size());
    }
}
