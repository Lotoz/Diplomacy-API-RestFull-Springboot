package com.diplomacy_for_dukes.exception;

public class TieException extends PersonalizadeExceptions{
    public TieException(String message) {
        super(message);
        this.code = "418";
    }
}
