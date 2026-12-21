package com.pragma.plazoleta.traceability.application.handler.impl;

import com.pragma.plazoleta.traceability.application.dto.request.OrderTraceRequestDto;
import com.pragma.plazoleta.traceability.application.dto.response.OrderTraceResponseDto;
import com.pragma.plazoleta.traceability.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.plazoleta.traceability.application.handler.IOrderTraceHandler;
import com.pragma.plazoleta.traceability.application.mapper.IOrderTraceRequestMapper;
import com.pragma.plazoleta.traceability.application.mapper.IOrderTraceResponseMapper;
import com.pragma.plazoleta.traceability.application.mapper.IRestaurantEfficiencyResponseMapper;
import com.pragma.plazoleta.traceability.domain.api.IGetOrderTraceabilityServicePort;
import com.pragma.plazoleta.traceability.domain.api.IGetRestaurantEfficiencyServicePort;
import com.pragma.plazoleta.traceability.domain.api.IRegisterOrderTraceServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderTraceHandler implements IOrderTraceHandler {

    private final IRegisterOrderTraceServicePort registerOrderTraceServicePort;
    private final IGetOrderTraceabilityServicePort getOrderTraceabilityServicePort;
    private final IGetRestaurantEfficiencyServicePort getRestaurantEfficiencyServicePort;
    private final IOrderTraceRequestMapper orderTraceRequestMapper;
    private final IOrderTraceResponseMapper orderTraceResponseMapper;
    private final IRestaurantEfficiencyResponseMapper restaurantEfficiencyResponseMapper;

    @Override
    public void registerTrace(OrderTraceRequestDto requestDto) {
        registerOrderTraceServicePort.registerTrace(orderTraceRequestMapper.toOrderTrace(requestDto));
    }

    @Override
    public List<OrderTraceResponseDto> getOrderTraceability(Long orderId) {
        return orderTraceResponseMapper.toResponseList(
                getOrderTraceabilityServicePort.getOrderTraceability(orderId));
    }

    @Override
    public RestaurantEfficiencyResponseDto getRestaurantEfficiency(Long restaurantId) {
        return restaurantEfficiencyResponseMapper.toResponse(
                getRestaurantEfficiencyServicePort.getRestaurantEfficiency(restaurantId));
    }
}
