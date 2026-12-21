package com.pragma.plazoleta.traceability.infrastructure.out.mongo.repository;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.document.OrderTraceDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IOrderTraceRepository extends MongoRepository<OrderTraceDocument, String> {
    List<OrderTraceDocument> findByOrderIdOrderByChangedAtAsc(Long orderId);
    Optional<OrderTraceDocument> findFirstByRestaurantIdAndOwnerIdNotNullOrderByChangedAtDesc(Long restaurantId);
    List<OrderTraceDocument> findByRestaurantIdAndNewStatusIn(Long restaurantId, Collection<OrderStatus> statuses);
}
