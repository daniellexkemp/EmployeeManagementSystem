package com.employeemanagement.service;

/**
 * Thrown when an employee record would share an email address with another employee.
 * EmployeeController returns it as a 409 Conflict response.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Another employee already uses the email address " + email + ".");
    }
}