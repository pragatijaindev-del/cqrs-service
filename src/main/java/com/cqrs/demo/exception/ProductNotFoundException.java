package com.cqrs.demo.exception;

public class ProductNotFoundException extends CustomException {

    public ProductNotFoundException(Long id) {
        super("Product not found with id: " + id);
    }
}
