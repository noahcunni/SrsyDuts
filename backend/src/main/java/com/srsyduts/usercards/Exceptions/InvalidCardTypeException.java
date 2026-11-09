package com.srsyduts.usercards.Exceptions;

public class InvalidCardTypeException extends RuntimeException {
    public InvalidCardTypeException(String type) {
        super("Card type: " + type + ", is not a valid type");
    }
}



