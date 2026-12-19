package com.pragma.plazoleta.traceability.infrastructure.input.rest;

import com.pragma.plazoleta.traceability.application.dto.request.OrderTraceRequestDto;
import com.pragma.plazoleta.traceability.application.dto.response.OrderTraceResponseDto;
import com.pragma.plazoleta.traceability.application.handler.IOrderTraceHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/traces")
@RequiredArgsConstructor
@Tag(name = "Trazabilidad", description = "Historial de cambios de estado de los pedidos")
public class OrderTraceRestController {

    private final IOrderTraceHandler orderTraceHandler;

    @Operation(summary = "Registrar un cambio de estado de un pedido",
            description = "Lo invoca ms-plazoleta cada vez que un pedido cambia de estado, reenviando el token del "
                    + "cliente o del empleado que hizo el cambio. Guarda el estado anterior, el nuevo, la fecha y "
                    + "hora del cambio y el empleado (vacío cuando el cambio lo hace el cliente).")
    @ApiResponse(responseCode = "201", description = "Cambio registrado")
    @ApiResponse(responseCode = "400", description = "Datos incompletos o inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es cliente ni empleado", content = @Content)
    @PostMapping
    public ResponseEntity<Void> registerTrace(@Valid @RequestBody OrderTraceRequestDto requestDto) {
        orderTraceHandler.registerTrace(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Consultar la trazabilidad de un pedido",
            description = "Solo un CLIENTE, y únicamente sobre sus propios pedidos (el cliente se toma del token). "
                    + "Devuelve los cambios de estado en orden cronológico. Cada registro trae cuánto tiempo estuvo "
                    + "el pedido en ese estado, en formato ISO-8601 (por ejemplo PT12M30S); el último viene vacío "
                    + "porque es el estado actual.")
    @ApiResponse(responseCode = "200", description = "Cambios de estado en orden cronológico")
    @ApiResponse(responseCode = "400", description = "Id de pedido inválido", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "No es cliente o el pedido es de otro cliente", content = @Content)
    @ApiResponse(responseCode = "404", description = "El pedido no tiene trazabilidad registrada", content = @Content)
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<OrderTraceResponseDto>> getOrderTraceability(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderTraceHandler.getOrderTraceability(orderId));
    }
}
