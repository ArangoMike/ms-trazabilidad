package com.pragma.plazoleta.traceability.domain.api;

import com.pragma.plazoleta.traceability.domain.model.OrderTrace;

public interface IRegisterOrderTraceServicePort {
    OrderTrace registerTrace(OrderTrace trace);
}
