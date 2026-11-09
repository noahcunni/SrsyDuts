package com.srsyduts.usercards.Exceptions;

public class VocabNotReadyException extends RuntimeException {
    public VocabNotReadyException(Long cardId) {
        super("Vocab id: " + cardId + ", is not ready for intro/review");
    }
}
