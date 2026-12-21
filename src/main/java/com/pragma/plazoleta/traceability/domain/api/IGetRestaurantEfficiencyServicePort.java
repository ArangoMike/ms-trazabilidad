package com.pragma.plazoleta.traceability.domain.api;

import com.pragma.plazoleta.traceability.domain.model.RestaurantEfficiency;

public interface IGetRestaurantEfficiencyServicePort {
    RestaurantEfficiency getRestaurantEfficiency(Long restaurantId);
}
