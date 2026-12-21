package com.pragma.plazoleta.traceability.infrastructure.input.rest;

import com.pragma.plazoleta.traceability.application.dto.response.EmployeeEfficiencyResponseDto;
import com.pragma.plazoleta.traceability.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.plazoleta.traceability.application.dto.response.OrderTraceResponseDto;
import com.pragma.plazoleta.traceability.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.plazoleta.traceability.application.handler.IOrderTraceHandler;
import com.pragma.plazoleta.traceability.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.traceability.domain.exception.OrderTraceNotFoundException;
import com.pragma.plazoleta.traceability.domain.exception.RestaurantNotFromOwnerException;
import com.pragma.plazoleta.traceability.infrastructure.configuration.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderTraceRestController.class)
@Import(SecurityConfiguration.class)
class OrderTraceRestControllerSecurityTest {

    private static final String TRACES_URL = "/api/v1/traces";
    private static final String ORDER_TRACES_URL = "/api/v1/traces/orders/{orderId}";
    private static final String EFFICIENCY_URL = "/api/v1/traces/restaurants/{restaurantId}/efficiency";
    private static final String VALID_TRACE_JSON = """
            {
              "orderId": 1, "customerId": 7, "restaurantId": 10, "ownerId": 2, "employeeId": 15,
              "previousStatus": "PENDING", "newStatus": "IN_PREPARATION",
              "changedAt": "2026-12-19T17:05:00Z"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IOrderTraceHandler orderTraceHandler;

    @Test
    void registerTrace_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_TRACE_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerTrace_withOwnerRole_returns403() throws Exception {
        register("ROLE_OWNER", VALID_TRACE_JSON).andExpect(status().isForbidden());

        verify(orderTraceHandler, never()).registerTrace(any());
    }

    @Test
    void registerTrace_withEmployeeRole_returns201() throws Exception {
        register("ROLE_EMPLOYEE", VALID_TRACE_JSON).andExpect(status().isCreated());

        verify(orderTraceHandler).registerTrace(any());
    }

    @Test
    void registerTrace_withCustomerRoleAndNoPreviousStatus_returns201() throws Exception {
        register("ROLE_CUSTOMER", """
                { "orderId": 1, "customerId": 7, "restaurantId": 10, "ownerId": 2,
                  "newStatus": "PENDING", "changedAt": "2026-12-19T17:00:00Z" }
                """).andExpect(status().isCreated());
    }

    @Test
    void registerTrace_withoutNewStatus_returns400() throws Exception {
        register("ROLE_EMPLOYEE", """
                { "orderId": 1, "customerId": 7, "restaurantId": 10, "ownerId": 2, "changedAt": "2026-12-19T17:00:00Z" }
                """).andExpect(status().isBadRequest()).andExpect(jsonPath("$.newStatus").exists());

        verify(orderTraceHandler, never()).registerTrace(any());
    }

    @Test
    void registerTrace_withUnknownStatus_returns400() throws Exception {
        register("ROLE_EMPLOYEE", VALID_TRACE_JSON.replace("IN_PREPARATION", "COOKING"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrderTraceability_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(ORDER_TRACES_URL, 1L)).andExpect(status().isUnauthorized());
    }

    @Test
    void getOrderTraceability_withEmployeeRole_returns403() throws Exception {
        consult("ROLE_EMPLOYEE", 1L).andExpect(status().isForbidden());
    }

    @Test
    void getOrderTraceability_ofOwnOrder_returns200WithEntries() throws Exception {
        when(orderTraceHandler.getOrderTraceability(1L)).thenReturn(List.of(
                new OrderTraceResponseDto(null, "PENDING", Instant.parse("2026-12-19T17:00:00Z"), null, "PT5M"),
                new OrderTraceResponseDto("PENDING", "IN_PREPARATION", Instant.parse("2026-12-19T17:05:00Z"),
                        15L, null)));

        consult("ROLE_CUSTOMER", 1L)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].newStatus").value("PENDING"))
                .andExpect(jsonPath("$[0].changedAt").value("2026-12-19T17:00:00Z"))
                .andExpect(jsonPath("$[0].durationInStatus").value("PT5M"))
                .andExpect(jsonPath("$[1].employeeId").value(15));
    }

    @Test
    void getOrderTraceability_ofAnotherCustomerOrder_returns403() throws Exception {
        when(orderTraceHandler.getOrderTraceability(1L)).thenThrow(new OrderNotFromCustomerException());

        consult("ROLE_CUSTOMER", 1L)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El pedido no pertenece al cliente"));
    }

    @Test
    void getOrderTraceability_withoutTraces_returns404() throws Exception {
        when(orderTraceHandler.getOrderTraceability(1L)).thenThrow(new OrderTraceNotFoundException());

        consult("ROLE_CUSTOMER", 1L).andExpect(status().isNotFound());
    }

    @Test
    void registerTrace_withoutOwner_returns400() throws Exception {
        register("ROLE_EMPLOYEE", VALID_TRACE_JSON.replace("\"ownerId\": 2, ", ""))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.ownerId").exists());
    }

    @Test
    void getRestaurantEfficiency_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(EFFICIENCY_URL, 10L)).andExpect(status().isUnauthorized());
    }

    @Test
    void getRestaurantEfficiency_withCustomerRole_returns403() throws Exception {
        efficiency("ROLE_CUSTOMER", 10L).andExpect(status().isForbidden());
    }

    @Test
    void getRestaurantEfficiency_withEmployeeRole_returns403() throws Exception {
        efficiency("ROLE_EMPLOYEE", 10L).andExpect(status().isForbidden());
    }

    @Test
    void getRestaurantEfficiency_ofOwnRestaurant_returns200WithOrdersAndRanking() throws Exception {
        when(orderTraceHandler.getRestaurantEfficiency(10L)).thenReturn(new RestaurantEfficiencyResponseDto(
                List.of(new OrderEfficiencyResponseDto(1L, 15L, Instant.parse("2026-12-19T17:00:00Z"),
                        Instant.parse("2026-12-19T17:25:00Z"), "PT25M")),
                List.of(new EmployeeEfficiencyResponseDto(15L, "PT25M", 1))));

        efficiency("ROLE_OWNER", 10L)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[0].orderId").value(1))
                .andExpect(jsonPath("$.orders[0].duration").value("PT25M"))
                .andExpect(jsonPath("$.orders[0].deliveredAt").value("2026-12-19T17:25:00Z"))
                .andExpect(jsonPath("$.employeeRanking[0].employeeId").value(15))
                .andExpect(jsonPath("$.employeeRanking[0].averageDuration").value("PT25M"))
                .andExpect(jsonPath("$.employeeRanking[0].deliveredOrders").value(1));
    }

    @Test
    void getRestaurantEfficiency_ofAnotherOwnerRestaurant_returns403() throws Exception {
        when(orderTraceHandler.getRestaurantEfficiency(10L)).thenThrow(new RestaurantNotFromOwnerException());

        efficiency("ROLE_OWNER", 10L)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El restaurante no pertenece al propietario"));
    }

    @Test
    void getRestaurantEfficiency_withNonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/traces/restaurants/abc/efficiency")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER"))))
                .andExpect(status().isBadRequest());
    }

    private ResultActions register(String role, String body) throws Exception {
        return mockMvc.perform(post(TRACES_URL)
                .with(jwt().authorities(new SimpleGrantedAuthority(role)))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions consult(String role, Long orderId) throws Exception {
        return mockMvc.perform(get(ORDER_TRACES_URL, orderId)
                .with(jwt().authorities(new SimpleGrantedAuthority(role))));
    }

    private ResultActions efficiency(String role, Long restaurantId) throws Exception {
        return mockMvc.perform(get(EFFICIENCY_URL, restaurantId)
                .with(jwt().authorities(new SimpleGrantedAuthority(role))));
    }
}
