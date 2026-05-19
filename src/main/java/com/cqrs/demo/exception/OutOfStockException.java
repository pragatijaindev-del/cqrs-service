package com.cqrs.demo.exception;

public class OutOfStockException extends CustomException {

    public OutOfStockException(String productName) {

        super(" Ooops...,Sorry Product is out of stock: " + productName);
    }
}
