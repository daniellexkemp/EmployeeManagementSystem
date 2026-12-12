package com.employeemanagement.service;

public class InvalidManagerException extends RuntimeException {

    public InvalidManagerException(String message) {
        super(message);
    }
}