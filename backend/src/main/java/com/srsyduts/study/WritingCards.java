package com.srsyduts.study;

import java.util.List;

import com.srsyduts.kanji.Kanji;
import com.srsyduts.vocab.Vocab;

import lombok.Data;
import lombok.AllArgsConstructor;
@Data
@AllArgsConstructor
public class WritingCards {
    List<Kanji> kanji;
    List<Vocab> vocab;
}
