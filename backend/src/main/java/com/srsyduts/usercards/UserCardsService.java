package com.srsyduts.usercards;

import java.util.Set;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.srsyduts.srs.IntroduceRequest;
import com.srsyduts.vocab.Vocab;
import com.srsyduts.vocab.VocabService;

import jakarta.transaction.Transactional;

@Service
public class UserCardsService {
    private static final Set<String> CARD_TYPES = Set.of("kanji", "vocab");
    public static final int KANJI_LIMIT = 3;
    public static final int VOCAB_LIMIT = 8;
    
    private final UserCardsRepository userCardsRepository;
    private final VocabService vocabService;

    public UserCardsService(UserCardsRepository userCardsRepository, VocabService vocabService) {
        this.userCardsRepository = userCardsRepository;
        this.vocabService = vocabService;
    }

    @Transactional
    public String introduceCardForUser(UUID uuid, IntroduceRequest request) {
        // Check if the card the user is trying to introduce is even available for them, or hasn't been introduced before.
        // USE ENUMS FOR TYPES?
        String cardType = request.getCardType();
        Long cardId = request.getCardId();

        // ----------------- Check if type is valid ----------------- // 
        if (cardType == null || cardId == null || !CARD_TYPES.contains(cardType)) 
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "Type: " + cardType + ", is not valid type"); 

        // ----------------- Check if card exists ----------------- //
        if (existsByUserIdAndVocabIdAndCardType(uuid, cardId, cardType))
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "Card already exists in user_cards: " + request.getCardId());

        // ----------------- Check daily limit ----------------- // 
        int limit = cardType.equals("kanji") ? KANJI_LIMIT : VOCAB_LIMIT;
        if (countIntroducedToday(uuid, cardType) >= limit)
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
            "Cannot introduce: Reached daily kanji lesson limit.");

        // ----------------- If vocab, check if roots are ready ----------------- //
        if (cardType.equals("vocab") && !vocabService.isVocabReadyForUser(uuid, cardId))
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "Vocab isn't ready for review, id: " + request.getCardId());
        

        // ----------------- Make cards ----------------- // 
        switch (cardType) {
            case "kanji" -> makeKanjiCard(uuid, request);
            case "vocab" -> makeVocabCard(uuid, request);
        }

        return "Added: type_" + cardType + " to user_cards: id_" + cardId;
    }
    
    private void makeKanjiCard(UUID uuid, IntroduceRequest request) {
        UserCard card = new UserCard();
        card.setUserId(uuid);
        card.setVocabId(request.getCardId());
        card.setCardType(request.getCardType());
        card.setDirection("writing");
        card.setSrsLevel((short) 0);

        save(card);
    }

    private void makeVocabCard(UUID uuid, IntroduceRequest request) {
        UserCard writing = new UserCard();
        writing.setUserId(uuid);
        writing.setVocabId(request.getCardId());
        writing.setSrsLevel((short) 0);
        writing.setCardType("vocab");
        writing.setDirection("writing");
        save(writing); // Set Writing

        UserCard typing1 = new UserCard();
        typing1.setUserId(uuid);
        typing1.setVocabId(request.getCardId());
        typing1.setSrsLevel((short) 0);
        typing1.setCardType("vocab");
        typing1.setDirection("jpn_eng");
        
        UserCard typing2 = new UserCard();
        typing2.setUserId(uuid);
        typing2.setVocabId(request.getCardId());
        typing2.setSrsLevel((short) 0);
        typing2.setCardType("vocab");
        typing2.setDirection("jpn_hira");

        save(typing1);
        save(typing2);
    }

    public int countIntroducedToday(UUID userId, String cardType) {
        return userCardsRepository.countIntroducedToday(userId, cardType);
    }
    
    public List<UserCard> getAllUserCards() {
        return userCardsRepository.findAll();
    }

    public UserCard getUserCardById(Long id) {
        return userCardsRepository.findById(id).orElseThrow();
    }

    public List<UserCard> findByUserId(UUID userId) {       
        return userCardsRepository.findByUserId(userId);       
    }

    public boolean existsByUserIdAndVocabIdAndCardType(UUID userId, Long vocabId, String cardType) {
        return userCardsRepository.existsByUserIdAndVocabIdAndCardType(userId, vocabId, cardType);
    }

    public boolean writingIsReady(UUID userId, Long cardId, String cardType, String cardDirection) {
        return userCardsRepository.writingIsReady(userId, cardId, cardType, cardDirection);
    }

    public UserCard getWritingUserCard(UUID userId, Long cardId, String cardType, String direction) {
        return userCardsRepository.findByUserIdAndVocabIdAndCardTypeAndDirection(userId, cardId, cardType, direction);
    }

    public boolean typingIsReady(UUID userId, Long cardId, String direction) {
        return userCardsRepository.writingIsReady(userId, cardId, "vocab", direction);
    }

    public UserCard getTypingUserCard(UUID userId, Long cardId, String direction) {
        return userCardsRepository.findByUserIdAndVocabIdAndCardTypeAndDirection(userId, cardId, "vocab", direction);
    }

    public SrsSummary getSrsSummary(UUID userId) {
        return userCardsRepository.getSrsSummary(userId);
    }


    public void save(UserCard card) {
        userCardsRepository.save(card);
    }
}