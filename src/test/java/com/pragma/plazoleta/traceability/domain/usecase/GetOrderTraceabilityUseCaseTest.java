package com.pragma.plazoleta.traceability.domain.usecase;

import com.pragma.plazoleta.traceability.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.traceability.domain.exception.OrderTraceNotFoundException;
import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.model.TraceEntry;
import com.pragma.plazoleta.traceability.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrderTraceabilityUseCaseTest {

    private static final Long CUSTOMER_ID = 7L;
    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 12, 19, 12, 0);

    @Mock
    private IOrderTracePersistencePort orderTracePersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @InjectMocks
    private GetOrderTraceabilityUseCase getOrderTraceabilityUseCase;

    @BeforeEach
    void setUp() {
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(CUSTOMER_ID);
    }

    @Test
    void getOrderTraceability_ofOwnOrder_returnsChronologicalEntriesWithDurations() {
        when(orderTracePersistencePort.findByOrderId(1L)).thenReturn(List.of(
                trace(CUSTOMER_ID, null, OrderStatus.PENDING, CREATED),
                trace(CUSTOMER_ID, OrderStatus.PENDING, OrderStatus.CANCELLED, CREATED.plusMinutes(3))));

        List<TraceEntry> entries = getOrderTraceabilityUseCase.getOrderTraceability(1L);

        assertEquals(2, entries.size());
        assertEquals(OrderStatus.PENDING, entries.get(0).trace().newStatus());
        assertEquals(Duration.ofMinutes(3), entries.get(0).durationInStatus());
    }

    @Test
    void getOrderTraceability_whenOrderHasNoTraces_throwsOrderTraceNotFound() {
        when(orderTracePersistencePort.findByOrderId(1L)).thenReturn(List.of());

        assertThrows(OrderTraceNotFoundException.class, () -> getOrderTraceabilityUseCase.getOrderTraceability(1L));
    }

    @Test
    void getOrderTraceability_ofAnotherCustomerOrder_throwsOrderNotFromCustomer() {
        when(orderTracePersistencePort.findByOrderId(1L))
                .thenReturn(List.of(trace(99L, null, OrderStatus.PENDING, CREATED)));

        assertThrows(OrderNotFromCustomerException.class, () -> getOrderTraceabilityUseCase.getOrderTraceability(1L));
    }

    private OrderTrace trace(Long customerId, OrderStatus previous, OrderStatus next, LocalDateTime at) {
        return new OrderTrace("id", 1L, customerId, 10L, null, previous, next, at);
    }
}
