package com.aibasedcrosswordcreator.crosswordservice.presentation.controller;

import com.aibasedcrosswordcreator.crosswordservice.application.service.StandardCrosswordService;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GenerateStandardCrosswordRequestDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetCrosswordsRequestDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetStandardCrosswordResponseDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetStandardCrosswordsResponseDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper.GetStandardCrosswordResponseDtoMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/standard-crosswords")
@RequiredArgsConstructor
@Validated
public class StandardCrosswordController {
    private final StandardCrosswordService service;
    private final GetStandardCrosswordResponseDtoMapper mapper;

    @PostMapping
    public ResponseEntity<GetStandardCrosswordResponseDto> createCrossword(@Valid @RequestBody GenerateStandardCrosswordRequestDto request) {
        var crossword = service.generateCrossword(request.toApplication());
        var response = mapper.map(crossword);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetStandardCrosswordResponseDto> getCrossword(@PathVariable String id) {
        var crossword = service.getCrosswordById(new GetStandardCrosswordCommand(id));
        return ResponseEntity.ok(mapper.map(crossword));
    }

    @GetMapping
    public ResponseEntity<GetStandardCrosswordsResponseDto> getCrosswords(
            @RequestParam(required = false) String creator,
            @RequestParam(required = false) Integer height,
            @RequestParam(required = false) Integer width,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String theme,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") @Max(100) int size
    ) {
        var request = new GetCrosswordsRequestDto(
                size,
                page,
                height,
                width,
                provider,
                model,
                creator,
                language,
                theme
        );
        var crosswords = service.getCrosswords(request.toCommand());
        var mapped = crosswords.crosswords().stream()
                .map(mapper::map)
                .toList();
        var response = new GetStandardCrosswordsResponseDto(crosswords.totalPages(),
                crosswords.numberOfElements(), crosswords.totalElements(), mapped);
        return ResponseEntity.ok(response);
    }
}

