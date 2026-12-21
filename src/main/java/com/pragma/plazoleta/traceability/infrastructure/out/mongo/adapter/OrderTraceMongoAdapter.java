package com.pragma.plazoleta.traceability.infrastructure.out.mongo.adapter;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.document.OrderTraceDocument;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.mapper.IOrderTraceDocumentMapper;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.repository.IOrderTraceRepository;
import lombok.RequiredArgsConstructor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    @Override
    public Optional<Long> findCurrentOwnerIdOfRestaurant(Long restaurantId) {
        return orderTraceRepository.findFirstByRestaurantIdAndOwnerIdNotNullOrderByChangedAtDesc(restaurantId)
                .map(OrderTraceDocument::getOwnerId);
    }

    @Override
    public List<OrderTrace> findByRestaurantIdAndStatusIn(Long restaurantId, Collection<OrderStatus> statuses) {
        return orderTraceRepository.findByRestaurantIdAndNewStatusIn(restaurantId, statuses).stream()
                .map(orderTraceDocumentMapper::toOrderTrace)
                .toList();
    }
}
