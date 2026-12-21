package com.pragma.plazoleta.traceability.domain.exception;

public class RestaurantNotFromOwnerException extends DomainException {
    public RestaurantNotFromOwnerException() {
        super("El restaurante no pertenece al propietario");
    }
}
