package com.srsyduts.exceptions.usercards;

public class InvalidCardTypeException extends RuntimeException {
    public InvalidCardTypeException(String type) {
        super("Card type: " + type + ", is not a valid type");
    }
}



