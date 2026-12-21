package com.pragma.plazoleta.traceability.application.mapper;

import com.pragma.plazoleta.traceability.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.plazoleta.traceability.domain.model.RestaurantEfficiency;
import org.mapstruct.Mapper;

import java.time.Duration;

@Mapper(componentModel = "spring")
public interface IRestaurantEfficiencyResponseMapper {

    RestaurantEfficiencyResponseDto toResponse(RestaurantEfficiency efficiency);

    default String toIsoDuration(Duration duration) {
        return duration == null ? null : duration.toString();
    }
}
