package com.cqrs.demo.exception;

public class CustomException extends RuntimeException {

    public CustomException(String message) {
        super(message);
    }
}
