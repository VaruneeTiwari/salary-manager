package com.acme.salary.employee;

public class InvalidCountryException extends RuntimeException {
    public InvalidCountryException(String code) {
        super("Unsupported country code: " + code);
    }
}
