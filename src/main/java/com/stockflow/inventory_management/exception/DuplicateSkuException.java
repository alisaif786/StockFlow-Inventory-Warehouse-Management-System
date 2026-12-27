package com.stockflow.inventory_management.exception;

public class DuplicateSkuException extends RuntimeException{

    public DuplicateSkuException(String message) {
        super(message);
    }
}
