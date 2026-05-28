package com.diplomacy_for_dukes.exception;

public class GameFullException extends PersonalizadeExceptions {

    public GameFullException(String message) {
        super(message);
        this.code = "401";
    }
}
