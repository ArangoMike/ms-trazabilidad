package com.pragma.plazoleta.traceability.domain.exception;

public class OrderNotFromCustomerException extends DomainException {
    public OrderNotFromCustomerException() {
        super("El pedido no pertenece al cliente");
    }
}
