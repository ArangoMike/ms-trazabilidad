package com.pragma.plazoleta.traceability.application.dto.response;

import java.time.Instant;

public record OrderTraceResponseDto(
        String previousStatus,
        String newStatus,
        Instant changedAt,
        Long employeeId,
        String durationInStatus
) {
}
