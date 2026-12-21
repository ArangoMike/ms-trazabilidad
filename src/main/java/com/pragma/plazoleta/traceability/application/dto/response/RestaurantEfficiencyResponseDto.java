package com.pragma.plazoleta.traceability.application.dto.response;

import java.util.List;

public record RestaurantEfficiencyResponseDto(
        List<OrderEfficiencyResponseDto> orders,
        List<EmployeeEfficiencyResponseDto> employeeRanking
) {
}
