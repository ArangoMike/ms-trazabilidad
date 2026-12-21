package com.pragma.plazoleta.traceability.domain.usecase;

import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterOrderTraceUseCaseTest {

    @Mock
    private IOrderTracePersistencePort orderTracePersistencePort;
    @InjectMocks
    private RegisterOrderTraceUseCase registerOrderTraceUseCase;

    @Test
    void registerTrace_savesTheTrace() {
        OrderTrace trace = new OrderTrace(null, 1L, 7L, 10L, 2L, 15L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION,
                Instant.parse("2026-12-19T17:00:00Z"));
        OrderTrace saved = new OrderTrace("abc", 1L, 7L, 10L, 2L, 15L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION,
                trace.changedAt());
        when(orderTracePersistencePort.save(trace)).thenReturn(saved);

        assertSame(saved, registerOrderTraceUseCase.registerTrace(trace));
    }
}
