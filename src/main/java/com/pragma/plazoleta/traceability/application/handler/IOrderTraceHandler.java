package com.pragma.plazoleta.traceability.application.handler;

import com.pragma.plazoleta.traceability.application.dto.request.OrderTraceRequestDto;
import com.pragma.plazoleta.traceability.application.dto.response.OrderTraceResponseDto;
import com.pragma.plazoleta.traceability.application.dto.response.RestaurantEfficiencyResponseDto;

import java.util.List;

public interface IOrderTraceHandler {

    void registerTrace(OrderTraceRequestDto requestDto);

    List<OrderTraceResponseDto> getOrderTraceability(Long orderId);

    RestaurantEfficiencyResponseDto getRestaurantEfficiency(Long restaurantId);
}
