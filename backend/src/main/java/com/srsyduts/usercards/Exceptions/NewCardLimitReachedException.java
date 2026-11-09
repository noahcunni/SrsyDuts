package com.srsyduts.usercards.Exceptions;

public class NewCardLimitReachedException extends RuntimeException {
    public NewCardLimitReachedException(String type, int added, int limit) {
        super("New card limit of type " + type + " reached: " + added + '/' + limit);
    }
}
