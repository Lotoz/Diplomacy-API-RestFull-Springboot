package com.diplomacy_for_dukes.exception;

import org.springframework.http.HttpStatus;

public class AuthException extends PersonalizadeExceptions{
    public AuthException(String message) {
        super(message);
        this.code = "401";
    }
}
