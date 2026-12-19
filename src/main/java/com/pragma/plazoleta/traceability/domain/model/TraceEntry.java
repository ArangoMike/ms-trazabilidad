package com.pragma.plazoleta.traceability.domain.model;

import java.time.Duration;

public record TraceEntry(OrderTrace trace, Duration durationInStatus) {
}