package com.diplomacy_for_dukes.exception;

public class GameAlreadyStartedException extends PersonalizadeExceptions {

    public GameAlreadyStartedException(String message) {
        super(message);
        this.code = "401";
    }
}
