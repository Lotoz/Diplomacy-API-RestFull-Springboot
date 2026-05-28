package com.diplomacy_for_dukes.exception;

public class DBFailedMethodException extends PersonalizadeExceptions {

    public DBFailedMethodException( String message) {
        super( message);
        code = "501";
    }
}
