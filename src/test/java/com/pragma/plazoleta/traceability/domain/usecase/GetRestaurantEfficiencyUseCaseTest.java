package com.pragma.plazoleta.traceability.domain.usecase;

import com.pragma.plazoleta.traceability.domain.exception.RestaurantNotFromOwnerException;
import com.pragma.plazoleta.traceability.domain.model.OrderStatus;
import com.pragma.plazoleta.traceability.domain.model.OrderTrace;
import com.pragma.plazoleta.traceability.domain.model.RestaurantEfficiency;
import com.pragma.plazoleta.traceability.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.traceability.domain.spi.IOrderTracePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetRestaurantEfficiencyUseCaseTest {

    private static final Long OWNER_ID = 2L;
    private static final Long RESTAURANT_ID = 10L;
    private static final Instant START = Instant.parse("2026-12-19T17:00:00Z");

    @Mock
    private IOrderTracePersistencePort orderTracePersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @InjectMocks
    private GetRestaurantEfficiencyUseCase getRestaurantEfficiencyUseCase;

    @BeforeEach
    void setUp() {
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
    }

    @Test
    void getRestaurantEfficiency_ofOwnRestaurant_computesItFromTheRequiredStatuses() {
        when(orderTracePersistencePort.findCurrentOwnerIdOfRestaurant(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(orderTracePersistencePort.findByRestaurantIdAndStatusIn(
                RESTAURANT_ID, RestaurantEfficiency.REQUIRED_STATUSES))
                .thenReturn(List.of(
                        trace(OrderStatus.PENDING, null, START),
                        trace(OrderStatus.IN_PREPARATION, 15L, START.plus(Duration.ofMinutes(2))),
                        trace(OrderStatus.DELIVERED, 15L, START.plus(Duration.ofMinutes(25)))));

        RestaurantEfficiency efficiency = getRestaurantEfficiencyUseCase.getRestaurantEfficiency(RESTAURANT_ID);

        assertEquals(Duration.ofMinutes(25), efficiency.orders().getFirst().duration());
        assertEquals(15L, efficiency.employeeRanking().getFirst().employeeId());
    }

    @Test
    void getRestaurantEfficiency_ofAnotherOwnerRestaurant_throwsRestaurantNotFromOwner() {
        when(orderTracePersistencePort.findCurrentOwnerIdOfRestaurant(RESTAURANT_ID)).thenReturn(Optional.of(99L));

        assertThrows(RestaurantNotFromOwnerException.class,
                () -> getRestaurantEfficiencyUseCase.getRestaurantEfficiency(RESTAURANT_ID));
        verify(orderTracePersistencePort, never()).findByRestaurantIdAndStatusIn(anyLong(), any());
    }

    @Test
    void getRestaurantEfficiency_whenRestaurantHasNoTraces_returnsEmptyLists() {
        when(orderTracePersistencePort.findCurrentOwnerIdOfRestaurant(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertEquals(RestaurantEfficiency.empty(),
                getRestaurantEfficiencyUseCase.getRestaurantEfficiency(RESTAURANT_ID));
        verify(orderTracePersistencePort, never()).findByRestaurantIdAndStatusIn(anyLong(), any());
    }

    private OrderTrace trace(OrderStatus status, Long employeeId, Instant at) {
        return new OrderTrace("id", 1L, 7L, RESTAURANT_ID, OWNER_ID, employeeId, null, status, at);
    }
}
