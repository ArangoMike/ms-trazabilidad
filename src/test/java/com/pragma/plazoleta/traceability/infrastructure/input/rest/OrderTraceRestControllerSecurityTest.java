package com.pragma.plazoleta.traceability.infrastructure.input.rest;

import com.pragma.plazoleta.traceability.application.dto.response.OrderTraceResponseDto;
import com.pragma.plazoleta.traceability.application.handler.IOrderTraceHandler;
import com.pragma.plazoleta.traceability.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.traceability.domain.exception.OrderTraceNotFoundException;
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
    private static final String VALID_TRACE_JSON = """
            {
              "orderId": 1, "customerId": 7, "restaurantId": 10, "employeeId": 15,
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
                { "orderId": 1, "customerId": 7, "restaurantId": 10,
                  "newStatus": "PENDING", "changedAt": "2026-12-19T17:00:00Z" }
                """).andExpect(status().isCreated());
    }

    @Test
    void registerTrace_withoutNewStatus_returns400() throws Exception {
        register("ROLE_EMPLOYEE", """
                { "orderId": 1, "customerId": 7, "restaurantId": 10, "changedAt": "2026-12-19T17:00:00Z" }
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
                new OrderTraceResponseDto("PENDING", "IN_PREPARATION", Instant.parse("2026-12-19T17:05:00Z"), 15L, null)));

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
}
