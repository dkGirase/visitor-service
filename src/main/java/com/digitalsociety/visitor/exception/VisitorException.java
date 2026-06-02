package com.digitalsociety.visitor.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class VisitorException extends RuntimeException {

    private final HttpStatus status;

    public VisitorException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public VisitorException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }
}