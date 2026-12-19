package com.pragma.plazoleta.traceability.domain.api;

import com.pragma.plazoleta.traceability.domain.model.TraceEntry;

import java.util.List;

public interface IGetOrderTraceabilityServicePort {
    List<TraceEntry> getOrderTraceability(Long orderId);
}
