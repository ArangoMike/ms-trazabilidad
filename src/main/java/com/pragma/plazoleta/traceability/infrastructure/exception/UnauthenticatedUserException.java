package com.pragma.plazoleta.traceability.infrastructure.exception;

public class UnauthenticatedUserException extends RuntimeException {
    public UnauthenticatedUserException() {
        super("No se pudo identificar al usuario que realiza la petición");
    }
}