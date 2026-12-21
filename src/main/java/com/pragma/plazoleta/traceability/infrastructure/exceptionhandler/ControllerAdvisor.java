package com.pragma.plazoleta.traceability.infrastructure.exceptionhandler;

import com.pragma.plazoleta.traceability.domain.exception.DomainException;
import com.pragma.plazoleta.traceability.domain.exception.InvalidOrderTraceException;
import com.pragma.plazoleta.traceability.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.traceability.domain.exception.OrderTraceNotFoundException;
import com.pragma.plazoleta.traceability.domain.exception.RestaurantNotFromOwnerException;
import com.pragma.plazoleta.traceability.infrastructure.exception.UnauthenticatedUserException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getMostSpecificCause() instanceof UnrecognizedPropertyException unknownProperty) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(MESSAGE,
                            "El campo '" + unknownProperty.getPropertyName()
                                    + "' no está permitido en esta petición"));
        }
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE,
                        "El cuerpo de la petición no es válido o tiene campos con un tipo incorrecto"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE,
                        "El parámetro '" + ex.getName() + "' tiene un formato inválido"));
    }

    @ExceptionHandler(InvalidOrderTraceException.class)
    public ResponseEntity<Map<String, String>> handleInvalidTrace(InvalidOrderTraceException ex) {
        return ResponseEntity.badRequest().body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(UnauthenticatedUserException.class)
    public ResponseEntity<Map<String, String>> handleUnauthenticated(UnauthenticatedUserException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler({OrderNotFromCustomerException.class, RestaurantNotFromOwnerException.class})
    public ResponseEntity<Map<String, String>> handleForbidden(DomainException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(OrderTraceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(OrderTraceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }
}
