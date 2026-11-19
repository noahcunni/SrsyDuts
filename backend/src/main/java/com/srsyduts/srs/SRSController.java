package com.srsyduts.srs;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.srsyduts.usercards.UserCard;
import com.srsyduts.usercards.UserCardsService;
import com.srsyduts.vocab.VocabService;

import jakarta.validation.Valid;

@RestController // Tell spring that this accepts http requests
public class SRSController {
    private final UserCardsService userCardsService;
    private final VocabService vocabService;

    public SRSController(UserCardsService userCardsService, VocabService vocabService) {
        this.userCardsService = userCardsService;
        this.vocabService = vocabService;
    }

    @PostMapping("api/introduce")
    public ResponseEntity<String> introduceCard(Authentication auth,
           @Valid @RequestBody IntroduceRequest request) {

        UUID uuid = UUID.fromString(auth.getName());
        String resultMessage = userCardsService.introduceCardForUser(uuid, request);
        return ResponseEntity.ok(resultMessage);
    }

    @PostMapping("api/srs/writingCorrect")
    public String writingCorrect(Authentication auth,
            @RequestBody WritingRequest request) {
        UUID uuid = UUID.fromString(auth.getName());


        // Validate first if this card can be even be updated.
        // UserCardService.updateCard
        if (userCardsService.writingIsReady(uuid, request.getCardId(), request.getCardType(), "writing")) {
            UserCard userCard = userCardsService.getWritingUserCard(uuid, request.getCardId(), request.getCardType(), "writing");
            setWritingSRS(userCard, true);
        } else {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Card is not due");
        }
        return "Success, added card: " + request.getCardId() + " " + request.getCardType();
    }

    @PostMapping("api/srs/writingIncorrect")
    public String writingIncorrect(Authentication auth,
            @RequestBody WritingRequest request) {
        
        UUID uuid = UUID.fromString(auth.getName());

        // Validate first if this card can be even be updated.
        // UserCardService.updateCard
        if (userCardsService.writingIsReady(uuid, request.getCardId(), request.getCardType(), "writing")) {
            UserCard userCard = userCardsService.getWritingUserCard(uuid, request.getCardId(), request.getCardType(), "writing");
            setWritingSRS(userCard, false);
        } else {
            return "Failed to update card, reason: Next_Review > Now";
        }
        return "Success, added card: " + request.getCardId() + " " + request.getCardType();
    }

    private void setWritingSRS(UserCard userCard, boolean correct) {
        short srs = userCard.getSrsLevel();
        OffsetDateTime next = userCard.getNextReview();
        OffsetDateTime last = userCard.getLastReview();
        OffsetDateTime now = OffsetDateTime.now();

        if (correct) {
            if (srs == 0) {
                userCard.setLastReview(now);
                userCard.setNextReview(setNextDate(srs));
                userCard.setSrsLevel((short) (srs + 1));
            } else if (last.compareTo(next) >= 0) { 
                // Last is a sentinal value and tells the card to derank in this case 
                userCard.setLastReview(now);
                userCard.setNextReview(setNextDate((short) Math.max(0, srs - 2)));                
                userCard.setSrsLevel((short) (srs - 1));

            } else if (next.compareTo(now) < 0) {
                userCard.setLastReview(now);
                userCard.setNextReview(setNextDate(srs));
                userCard.setSrsLevel((short) (srs + 1));
            } 
        }
        else {
            // Incorrect.
            userCard.setLastReview(now);
            userCard.setNextReview(now);
        }
        userCardsService.save(userCard);
    }

    private OffsetDateTime setNextDate(short srs) {
        return switch (srs) {
            case 0 -> OffsetDateTime.now().plusHours(4);
            case 1 -> OffsetDateTime.now().plusHours(8);
            case 2 -> OffsetDateTime.now().plusDays(1);
            case 3 -> OffsetDateTime.now().plusDays(2);
            case 4 -> OffsetDateTime.now().plusDays(7);
            case 5 -> OffsetDateTime.now().plusDays(14);
            case 6 -> OffsetDateTime.now().plusDays(30);
            case 7 -> OffsetDateTime.now().plusDays(120);
            case 8 -> OffsetDateTime.now().plusDays(270);
            default -> OffsetDateTime.now().plusDays(540);
        };
    }

    @PostMapping("api/srs/typingAnswer")
    public Map<String, String> typingAnswer(Authentication auth,
        @RequestBody TypingRequest request)
    {
        UUID uuid = UUID.fromString(auth.getName());

        UserCard userCard = userCardsService.getTypingUserCard(uuid, request.getCardId(), request.getDirection());

        if (userCard == null || !isDue(userCard))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Card is not due");

        setWritingSRS(userCard, request.isCorrect());
        return Map.of("message", "Success, card processed");
    }

    private boolean isDue(UserCard userCard) {
        return userCard.getNextReview() == null
            || userCard.getNextReview().isBefore(OffsetDateTime.now());
    }
}

