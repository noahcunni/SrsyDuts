package com.srsyduts.exceptions.usercards;

public class CardAlreadyExistsException extends RuntimeException {
    public CardAlreadyExistsException(Long cardId, String cardType) {
        super("Card id/type: " + cardId + "/" + cardType + ", already exists");
    }   

    // Card id: 105, card type: "wr" already exists
    // Card id/type: 105/writing, already exists
}
