package com.aibasedcrosswordcreator.crosswordservice.presentation.controller;

import com.aibasedcrosswordcreator.crosswordservice.application.service.WordService;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GenerateWordsRequestDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.SaveWordsAndGenerateCluesRequestDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.SaveWordsWithCluesRequestDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.WordsResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordController {
    private final WordService service;

    @PostMapping("/generate")
    public ResponseEntity<WordsResponseDto> createWords(@Valid @RequestBody GenerateWordsRequestDto request) {
        return new ResponseEntity<>(WordsResponseDto.fromApplication(
                service.generateWordCluePairs(request.toApplication())), HttpStatus.CREATED);
    }

    @PostMapping("/save-with-clues")
    public ResponseEntity<WordsResponseDto> saveWithClues(@Valid @RequestBody SaveWordsWithCluesRequestDto request) {
        service.saveWordsWithClues(request.toApplication());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/save-and-generate-clues")
    public ResponseEntity<WordsResponseDto> saveAndGenerateClues(@Valid @RequestBody SaveWordsAndGenerateCluesRequestDto request) {
        service.saveWordsAndGenerateClues(request.toApplication());
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
