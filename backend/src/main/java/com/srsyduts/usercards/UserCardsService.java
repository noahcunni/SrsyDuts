package com.srsyduts.usercards;

import java.util.Set;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.srsyduts.exceptions.usercards.CardAlreadyExistsException;
import com.srsyduts.exceptions.usercards.InvalidCardTypeException;
import com.srsyduts.exceptions.usercards.NewCardLimitReachedException;
import com.srsyduts.exceptions.vocab.VocabNotReadyException;
import com.srsyduts.srs.IntroduceRequest;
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

    // ----------------- Introduce Cards ----------------- // 
    @Transactional
    public String introduceCardForUser(UUID uuid, IntroduceRequest request) {
        String cardType = request.getCardType();
        Long cardId = request.getCardId();

        // ----------------- Check if type is valid ----------------- // 
        if (!CARD_TYPES.contains(cardType)) 
            throw new InvalidCardTypeException(cardType);

        // ----------------- Check if card exists ----------------- //
        if (existsByUserIdAndVocabIdAndCardType(uuid, cardId, cardType))
            throw new CardAlreadyExistsException(cardId, cardType);

        // ----------------- Check daily limit ----------------- //
        int added = countIntroducedToday(uuid, cardType); 
        int limit = cardType.equals("kanji") ? KANJI_LIMIT : VOCAB_LIMIT;
        if (added >= limit)
            throw new NewCardLimitReachedException(cardType, added, limit);

        // ----------------- If vocab, check if roots are ready ----------------- //
        if (cardType.equals("vocab") && !vocabService.isVocabReadyForUser(uuid, cardId))
            throw new VocabNotReadyException(cardId);        

        // ----------------- Make cards ----------------- // 
        switch (cardType) {
            case "kanji" -> makeKanjiCard(uuid, request);
            case "vocab" -> makeVocabCard(uuid, request);
        }

        return "Added type/id: " + cardType + "/" + cardId + " to user_cards";
    }
    
    private void makeKanjiCard(UUID uuid, IntroduceRequest request) {
        save(buildCard(uuid, request, "writing"));
    }

    private void makeVocabCard(UUID uuid, IntroduceRequest request) {
        save(buildCard(uuid, request, "writing"));
        save(buildCard(uuid, request, "jpn_eng"));
        save(buildCard(uuid, request, "jpn_hira"));
    }

    private UserCard buildCard(UUID uuid, IntroduceRequest request, String direction) {
        return UserCard.builder()
            .userId(uuid)
            .vocabId(request.getCardId())
            .cardType(request.getCardType())
            .srsLevel((short) 0)
            .direction(direction)
            .build();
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