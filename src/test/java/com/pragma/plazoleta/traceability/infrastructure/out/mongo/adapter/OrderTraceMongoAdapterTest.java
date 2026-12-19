package com.pragma.plazoleta.traceability.infrastructure.out.mongo.adapter;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.document.OrderTraceDocument;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.mapper.IOrderTraceDocumentMapper;
import com.pragma.plazoleta.traceability.infrastructure.out.mongo.repository.IOrderTraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderTraceMongoAdapterTest {

    private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 19, 12, 0);

    @Mock
    private IOrderTraceRepository orderTraceRepository;
    private OrderTraceMongoAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new OrderTraceMongoAdapter(orderTraceRepository, Mappers.getMapper(IOrderTraceDocumentMapper.class));
    }

    @Test
    void save_mapsEveryFieldToTheDocumentAndBack() {
        when(orderTraceRepository.save(any())).thenAnswer(invocation -> {
            OrderTraceDocument document = invocation.getArgument(0);
            document.setId("abc");
            return document;
        });

        OrderTrace saved = adapter.save(new OrderTrace(null, 1L, 7L, 10L, 15L,
                OrderStatus.PENDING, OrderStatus.IN_PREPARATION, AT));

        ArgumentCaptor<OrderTraceDocument> captor = ArgumentCaptor.forClass(OrderTraceDocument.class);
        verify(orderTraceRepository).save(captor.capture());
        assertEquals(OrderStatus.PENDING, captor.getValue().getPreviousStatus());
        assertEquals(15L, captor.getValue().getEmployeeId());
        assertEquals(new OrderTrace("abc", 1L, 7L, 10L, 15L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, AT), saved);
    }

    @Test
    void findByOrderId_returnsTheTracesInRepositoryOrder() {
        OrderTraceDocument first = document(OrderStatus.PENDING, AT);
        OrderTraceDocument second = document(OrderStatus.CANCELLED, AT.plusMinutes(2));
        when(orderTraceRepository.findByOrderIdOrderByChangedAtAsc(1L)).thenReturn(List.of(first, second));

        List<OrderTrace> traces = adapter.findByOrderId(1L);

        assertEquals(List.of(OrderStatus.PENDING, OrderStatus.CANCELLED),
                traces.stream().map(OrderTrace::newStatus).toList());
    }

    private OrderTraceDocument document(OrderStatus status, LocalDateTime at) {
        OrderTraceDocument document = new OrderTraceDocument();
        document.setOrderId(1L);
        document.setCustomerId(7L);
        document.setRestaurantId(10L);
        document.setNewStatus(status);
        document.setChangedAt(at);
        return document;
    }
}
