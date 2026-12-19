package com.pragma.plazoleta.traceability.application.mapper;

import com.pragma.plazoleta.traceability.application.dto.request.OrderTraceRequestDto;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IOrderTraceRequestMapper {

    @Mapping(target = "id", ignore = true)
    OrderTrace toOrderTrace(OrderTraceRequestDto requestDto);
}
