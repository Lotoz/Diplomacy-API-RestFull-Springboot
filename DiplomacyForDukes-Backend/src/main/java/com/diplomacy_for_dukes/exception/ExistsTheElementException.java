package com.diplomacy_for_dukes.exception;


public class ExistsTheElementException extends PersonalizadeExceptions {


    public ExistsTheElementException( String message) {
        super(message);
        this.code = "401";
    }
}
