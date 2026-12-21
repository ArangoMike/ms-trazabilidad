package com.pragma.plazoleta.traceability.application.dto.response;

import java.time.Instant;

public record OrderEfficiencyResponseDto(
        Long orderId,
        Long employeeId,
        Instant createdAt,
        Instant deliveredAt,
        String duration
) {
}
