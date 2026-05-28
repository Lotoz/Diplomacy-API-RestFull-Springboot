package com.diplomacy_for_dukes.exception;

public class TurnNotActive extends PersonalizadeExceptions {
    public TurnNotActive(String message) {
        super(message);
        this.code = "401";
    }
}
