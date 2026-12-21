package com.pragma.plazoleta.traceability.domain.usecase;

import com.pragma.plazoleta.traceability.domain.api.IGetRestaurantEfficiencyServicePort;
import com.pragma.plazoleta.traceability.domain.exception.RestaurantNotFromOwnerException;
import com.pragma.plazoleta.traceability.domain.model.RestaurantEfficiency;
import com.pragma.plazoleta.traceability.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;

import java.util.Optional;

public class GetRestaurantEfficiencyUseCase implements IGetRestaurantEfficiencyServicePort {

    private final IOrderTracePersistencePort orderTracePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public GetRestaurantEfficiencyUseCase(IOrderTracePersistencePort orderTracePersistencePort,
                                          IAuthenticatedUserPort authenticatedUserPort) {
        this.orderTracePersistencePort = orderTracePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public RestaurantEfficiency getRestaurantEfficiency(Long restaurantId) {
        Long ownerId = authenticatedUserPort.getCurrentUserId();
        Optional<Long> currentOwnerId = orderTracePersistencePort.findCurrentOwnerIdOfRestaurant(restaurantId);
        if (currentOwnerId.isEmpty()) {
            return RestaurantEfficiency.empty();
        }
        if (!currentOwnerId.get().equals(ownerId)) {
            throw new RestaurantNotFromOwnerException();
        }
        return RestaurantEfficiency.from(orderTracePersistencePort.findByRestaurantIdAndStatusIn(
                restaurantId, RestaurantEfficiency.REQUIRED_STATUSES));
    }
}
