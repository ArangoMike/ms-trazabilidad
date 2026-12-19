package com.pragma.plazoleta.traceability.application.mapper;

import com.pragma.plazoleta.traceability.application.dto.response.OrderTraceResponseDto;
import com.pragma.plazoleta.traceability.domain.model.TraceEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Duration;
import java.util.List;

@Mapper(componentModel = "spring")
public interface IOrderTraceResponseMapper {

    @Mapping(target = "previousStatus", source = "trace.previousStatus")
    @Mapping(target = "newStatus", source = "trace.newStatus")
    @Mapping(target = "changedAt", source = "trace.changedAt")
    @Mapping(target = "employeeId", source = "trace.employeeId")
    @Mapping(target = "durationInStatus", source = "durationInStatus")
    OrderTraceResponseDto toResponse(TraceEntry entry);

    List<OrderTraceResponseDto> toResponseList(List<TraceEntry> entries);

    default String toIsoDuration(Duration duration) {
        return duration == null ? null : duration.toString();
    }
}
