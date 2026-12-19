package com.pragma.plazoleta.traceability.domain.model;

import com.pragma.plazoleta.traceability.domain.exception.InvalidOrderTraceException;

import java.time.LocalDateTime;

public record OrderTrace(
        String id,
        Long orderId,
        Long customerId,
        Long restaurantId,
        Long employeeId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        LocalDateTime changedAt
) {
    public OrderTrace {
        if (orderId == null || customerId == null || restaurantId == null
                || newStatus == null || changedAt == null) {
            throw new InvalidOrderTraceException();
        }
    }

    public boolean belongsTo(Long customerId) {
        return this.customerId.equals(customerId);
    }
}
