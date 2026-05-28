package com.diplomacy_for_dukes.exception;

public class ResourceNotFoundException extends PersonalizadeExceptions {

    public ResourceNotFoundException(String message) {
        super(message);
        this.code = "404";
    }
}
