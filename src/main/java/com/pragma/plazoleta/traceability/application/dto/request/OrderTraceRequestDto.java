package com.pragma.plazoleta.traceability.application.dto.request;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record OrderTraceRequestDto(
        @NotNull(message = "El pedido es obligatorio")
        @Positive(message = "El pedido debe ser un id válido")
        Long orderId,
        @NotNull(message = "El cliente es obligatorio")
        @Positive(message = "El cliente debe ser un id válido")
        Long customerId,
        @NotNull(message = "El restaurante es obligatorio")
        @Positive(message = "El restaurante debe ser un id válido")
        Long restaurantId,
        @NotNull(message = "El propietario es obligatorio")
        @Positive(message = "El propietario debe ser un id válido")
        Long ownerId,
        @Positive(message = "El empleado debe ser un id válido")
        Long employeeId,
        OrderStatus previousStatus,
        @NotNull(message = "El estado nuevo es obligatorio")
        OrderStatus newStatus,
        @NotNull(message = "La fecha del cambio es obligatoria")
        Instant changedAt
) {
}
