package com.pragma.plazoleta.traceability.infrastructure.out.security;

import com.pragma.plazoleta.traceability.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.traceability.infrastructure.exception.UnauthenticatedUserException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Objects;

public class JwtAuthenticatedUserAdapter implements IAuthenticatedUserPort {

    @Override
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new UnauthenticatedUserException();
        }
        try {
            return Long.valueOf(Objects.requireNonNull(jwtAuthentication.getToken().getSubject()));
        } catch (NumberFormatException ex) {
            throw new UnauthenticatedUserException();
        }
    }
}