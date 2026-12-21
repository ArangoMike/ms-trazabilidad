package com.pragma.plazoleta.traceability.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public record OrderEfficiency(
        Long orderId,
        Long employeeId,
        Instant createdAt,
        Instant deliveredAt,
        Duration duration
) {
    public static Optional<OrderEfficiency> from(List<OrderTrace> orderTraces) {
        Optional<OrderTrace> created = findByStatus(orderTraces, OrderStatus.PENDING);
        Optional<OrderTrace> delivered = findByStatus(orderTraces, OrderStatus.DELIVERED);
        if (created.isEmpty() || delivered.isEmpty()) {
            return Optional.empty();
        }
        Long employeeId = findByStatus(orderTraces, OrderStatus.IN_PREPARATION)
                .map(OrderTrace::employeeId)
                .orElse(null);
        Instant createdAt = created.get().changedAt();
        Instant deliveredAt = delivered.get().changedAt();
        return Optional.of(new OrderEfficiency(delivered.get().orderId(), employeeId, createdAt, deliveredAt,
                Duration.between(createdAt, deliveredAt)));
    }

    private static Optional<OrderTrace> findByStatus(List<OrderTrace> orderTraces, OrderStatus status) {
        return orderTraces.stream()
                .filter(trace -> trace.newStatus() == status)
                .findFirst();
    }
}
