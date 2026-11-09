package com.srsyduts.srs;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IntroduceRequest {
    @NotNull private Long cardId;
    @NotNull private String cardType;
}