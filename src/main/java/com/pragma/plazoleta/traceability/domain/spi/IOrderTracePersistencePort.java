package com.pragma.plazoleta.traceability.domain.spi;

import com.pragma.plazoleta.traceability.domain.model.OrderTrace;

import java.util.List;

public interface IOrderTracePersistencePort {
    OrderTrace save(OrderTrace trace);
    List<OrderTrace> findByOrderId(Long orderId);
}
