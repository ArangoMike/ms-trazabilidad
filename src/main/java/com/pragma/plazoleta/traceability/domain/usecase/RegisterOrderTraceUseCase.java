package com.pragma.plazoleta.traceability.domain.usecase;

import com.pragma.plazoleta.traceability.domain.api.IRegisterOrderTraceServicePort;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;

public class RegisterOrderTraceUseCase implements IRegisterOrderTraceServicePort {

    private final IOrderTracePersistencePort orderTracePersistencePort;

    public RegisterOrderTraceUseCase(IOrderTracePersistencePort orderTracePersistencePort) {
        this.orderTracePersistencePort = orderTracePersistencePort;
    }

    @Override
    public OrderTrace registerTrace(OrderTrace trace) {
        return orderTracePersistencePort.save(trace);
    }
}
