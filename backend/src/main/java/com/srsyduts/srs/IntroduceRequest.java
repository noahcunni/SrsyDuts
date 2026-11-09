package com.srsyduts.srs;

import org.antlr.v4.runtime.misc.NotNull;

import lombok.Data;

@Data
public class IntroduceRequest {
    private Long cardId;
    private String cardType;
}