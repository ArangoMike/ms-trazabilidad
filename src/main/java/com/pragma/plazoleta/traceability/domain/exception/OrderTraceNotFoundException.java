package com.pragma.plazoleta.traceability.domain.exception;

public class OrderTraceNotFoundException extends DomainException {
    public OrderTraceNotFoundException() {
        super("No hay trazabilidad registrada para el pedido");
    }
}
