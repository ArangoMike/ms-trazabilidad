package com.pragma.plazoleta.traceability.domain.usecase;

import com.pragma.plazoleta.traceability.domain.api.IGetOrderTraceabilityServicePort;
import com.pragma.plazoleta.traceability.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.traceability.domain.exception.OrderTraceNotFoundException;
import com.pragma.plazoleta.traceability.domain.model.OrderTimeline;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.model.TraceEntry;
import com.pragma.plazoleta.traceability.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;

import java.util.List;

public class GetOrderTraceabilityUseCase implements IGetOrderTraceabilityServicePort {

    private final IOrderTracePersistencePort orderTracePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public GetOrderTraceabilityUseCase(IOrderTracePersistencePort orderTracePersistencePort,
                                       IAuthenticatedUserPort authenticatedUserPort) {
        this.orderTracePersistencePort = orderTracePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public List<TraceEntry> getOrderTraceability(Long orderId) {
        Long customerId = authenticatedUserPort.getCurrentUserId();
        List<OrderTrace> traces = orderTracePersistencePort.findByOrderId(orderId);
        if (traces.isEmpty()) {
            throw new OrderTraceNotFoundException();
        }
        if (traces.stream().anyMatch(trace -> !trace.belongsTo(customerId))) {
            throw new OrderNotFromCustomerException();
        }
        return OrderTimeline.from(traces);
    }
}
