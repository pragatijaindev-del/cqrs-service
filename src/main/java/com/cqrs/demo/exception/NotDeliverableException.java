package com.cqrs.demo.exception;

public class NotDeliverableException extends CustomException {

    public NotDeliverableException(String location) {

        super("Product is not deliverable at this location: " + location);
    }
}
