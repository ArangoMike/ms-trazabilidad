package com.pragma.plazoleta.traceability.infrastructure.out.mongo.mapper;

import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.document.OrderTraceDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IOrderTraceDocumentMapper {

    OrderTraceDocument toDocument(OrderTrace trace);

    OrderTrace toOrderTrace(OrderTraceDocument document);
}
