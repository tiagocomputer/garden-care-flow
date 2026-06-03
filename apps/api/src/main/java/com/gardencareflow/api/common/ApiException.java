package com.gardencareflow.api.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Exceção base de domínio que carrega o HTTP status a ser retornado. */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
