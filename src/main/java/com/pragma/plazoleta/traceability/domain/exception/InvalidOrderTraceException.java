package com.pragma.plazoleta.traceability.domain.exception;

public class InvalidOrderTraceException extends DomainException {
    public InvalidOrderTraceException() {
        super("El registro de trazabilidad debe tener pedido, cliente, restaurante, estado nuevo y fecha");
    }
}
