package com.diplomacy_for_dukes.exception;

public class NotValidMovementException extends PersonalizadeExceptions {

    public NotValidMovementException(String message) {
        super(message);
        this.code = "418";
    }
}
