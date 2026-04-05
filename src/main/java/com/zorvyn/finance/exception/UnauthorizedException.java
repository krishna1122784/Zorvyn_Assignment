package com.zorvyn.finance.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String requiredRole, String actualRole) {
        super(String.format("Access denied. Required role: [%s], but user has role: [%s]", requiredRole, actualRole));
    }
}
