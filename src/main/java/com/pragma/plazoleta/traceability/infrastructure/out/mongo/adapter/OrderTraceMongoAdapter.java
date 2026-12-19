package com.pragma.plazoleta.traceability.infrastructure.out.mongo.adapter;

import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.mapper.IOrderTraceDocumentMapper;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.repository.IOrderTraceRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class OrderTraceMongoAdapter implements IOrderTracePersistencePort {

    private final IOrderTraceRepository orderTraceRepository;
    private final IOrderTraceDocumentMapper orderTraceDocumentMapper;

    @Override
    public OrderTrace save(OrderTrace trace) {
        return orderTraceDocumentMapper.toOrderTrace(
                orderTraceRepository.save(orderTraceDocumentMapper.toDocument(trace)));
    }

    @Override
    public List<OrderTrace> findByOrderId(Long orderId) {
        return orderTraceRepository.findByOrderIdOrderByChangedAtAsc(orderId).stream()
                .map(orderTraceDocumentMapper::toOrderTrace)
                .toList();
    }
}
