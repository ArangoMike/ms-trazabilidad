package com.pragma.plazoleta.traceability.application.dto.response;

import java.time.LocalDateTime;

public record OrderTraceResponseDto(
        String previousStatus,
        String newStatus,
        LocalDateTime changedAt,
        Long employeeId,
        String durationInStatus
) {
}
