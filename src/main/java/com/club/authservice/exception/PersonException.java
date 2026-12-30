package com.club.authservice.exception;

import org.springframework.http.HttpStatus;

public class PersonException extends RuntimeException {
    private final HttpStatus status;

    public PersonException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}