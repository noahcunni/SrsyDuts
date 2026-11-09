package com.srsyduts.usercards;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.srsyduts.usercards.Exceptions.CardAlreadyExistsException;
import com.srsyduts.usercards.Exceptions.InvalidCardTypeException;
import com.srsyduts.usercards.Exceptions.NewCardLimitReachedException;
import com.srsyduts.usercards.Exceptions.VocabNotReadyException;


/**
 * Handles endpoint responses in the case of an exception.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({
        InvalidCardTypeException.class,
        CardAlreadyExistsException.class,
        NewCardLimitReachedException.class,
        VocabNotReadyException.class
    })
    public ResponseEntity<Object> handleCardConflicts(RuntimeException ex) {
        Map<String, Object> body = new HashMap<>();

        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", HttpStatus.CONFLICT.getReasonPhrase());
        body.put("message", ex.getMessage());

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }
}