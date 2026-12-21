package com.pragma.plazoleta.traceability.domain.spi;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IOrderTracePersistencePort {
    OrderTrace save(OrderTrace trace);
    List<OrderTrace> findByOrderId(Long orderId);
    Optional<Long> findCurrentOwnerIdOfRestaurant(Long restaurantId);
    List<OrderTrace> findByRestaurantIdAndStatusIn(Long restaurantId, Collection<OrderStatus> statuses);
}
