package com.diplomacy_for_dukes.exception;

import lombok.Data;

@Data
public class PersonalizadeExceptions extends RuntimeException {
    protected String code;
    public PersonalizadeExceptions(String message) {
        super(message);
    }
}
