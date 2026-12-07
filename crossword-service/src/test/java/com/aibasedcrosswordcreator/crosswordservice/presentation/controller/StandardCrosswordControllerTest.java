package com.aibasedcrosswordcreator.crosswordservice.presentation.controller;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordsResult;
import com.aibasedcrosswordcreator.crosswordservice.application.service.StandardCrosswordService;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.security.JwtConverterProperties;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.security.SecurityConfig;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetStandardCrosswordResponseDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper.GetStandardCrosswordResponseDtoMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StandardCrosswordController.class)
@ActiveProfiles("test")
@Import({
        SecurityConfig.class,
        StandardCrosswordControllerTest.TestConfig.class
})
class StandardCrosswordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StandardCrosswordService service;

    @MockitoBean
    private GetStandardCrosswordResponseDtoMapper mapper;

    @TestConfiguration
    @EnableConfigurationProperties(JwtConverterProperties.class)
    static class TestConfig {
    }

    @Nested
    @DisplayName("POST /api/standard-crosswords")
    class CreateCrossword {

        @Test
        @DisplayName("Should create crossword and return 201")
        void shouldCreateCrossword() throws Exception {
            var result = createCrosswordResult();
            var response = createCrosswordResponse();

            when(service.generateCrossword(any(GenerateStandardCrosswordCommand.class)))
                    .thenReturn(result);
            when(mapper.map(result)).thenReturn(response);

            mockMvc.perform(post("/api/standard-crosswords")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                        "theme": "animals",
                                        "height": 5,
                                        "width": 5,
                                        "provider": null,
                                        "model": null,
                                        "language": "pl",
                                        "identifierDisplayMode": "OUTSIDE_GRID"
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value("crossword-id"))
                    .andExpect(jsonPath("$.theme").value("animals"))
                    .andExpect(jsonPath("$.height").value(5))
                    .andExpect(jsonPath("$.width").value(5))
                    .andExpect(jsonPath("$.language").value("pl"))
                    .andExpect(jsonPath("$.creator").value("creator"))
                    .andExpect(jsonPath("$.identifierDisplayMode").value("OUTSIDE_GRID"));

            verify(service).generateCrossword(
                    new GenerateStandardCrosswordCommand(
                            "animals",
                            5,
                            5,
                            null,
                            null,
                            "pl",
                            IdentifierDisplayMode.OUTSIDE_GRID
                    )
            );
            verify(mapper).map(result);
        }

        @Test
        @DisplayName("Should return 400 when language is blank")
        void shouldReturnBadRequestWhenLanguageIsBlank() throws Exception {
            mockMvc.perform(post("/api/standard-crosswords")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                        "theme": "animals",
                                        "height": 5,
                                        "width": 5,
                                        "language": " ",
                                        "identifierDisplayMode": "OUTSIDE_GRID"
                                    }
                                    """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(service, mapper);
        }

        @Test
        @DisplayName("Should return 400 when identifier display mode is null")
        void shouldReturnBadRequestWhenIdentifierDisplayModeIsNull() throws Exception {
            mockMvc.perform(post("/api/standard-crosswords")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                        "theme": "animals",
                                        "height": 5,
                                        "width": 5,
                                        "language": "pl",
                                        "identifierDisplayMode": null
                                    }
                                    """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(service, mapper);
        }

        @Test
        @DisplayName("Should return 400 when height is below minimum")
        void shouldReturnBadRequestWhenHeightIsBelowMinimum() throws Exception {
            mockMvc.perform(post("/api/standard-crosswords")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                        "theme": "animals",
                                        "height": 4,
                                        "width": 5,
                                        "language": "pl",
                                        "identifierDisplayMode": "OUTSIDE_GRID"
                                    }
                                    """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(service, mapper);
        }

        @Test
        @DisplayName("Should return 400 when width is above maximum")
        void shouldReturnBadRequestWhenWidthIsAboveMaximum() throws Exception {
            mockMvc.perform(post("/api/standard-crosswords")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                        "theme": "animals",
                                        "height": 5,
                                        "width": 21,
                                        "language": "pl",
                                        "identifierDisplayMode": "OUTSIDE_GRID"
                                    }
                                    """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(service, mapper);
        }
    }

    @Nested
    @DisplayName("GET /api/standard-crosswords/{id}")
    class GetCrossword {

        @Test
        @DisplayName("Should return crossword by ID")
        void shouldReturnCrosswordById() throws Exception {
            var result = createCrosswordResult();
            var response = createCrosswordResponse();

            when(service.getCrosswordById(new GetStandardCrosswordCommand("crossword-id")))
                    .thenReturn(result);
            when(mapper.map(result)).thenReturn(response);

            mockMvc.perform(get("/api/standard-crosswords/crossword-id"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value("crossword-id"))
                    .andExpect(jsonPath("$.theme").value("animals"))
                    .andExpect(jsonPath("$.language").value("pl"));

            verify(service).getCrosswordById(
                    new GetStandardCrosswordCommand("crossword-id")
            );
            verify(mapper).map(result);
        }
    }

    @Nested
    @DisplayName("GET /api/standard-crosswords")
    class GetCrosswords {

        @Test
        @DisplayName("Should return crosswords with default pagination")
        void shouldReturnCrosswordsWithDefaultPagination() throws Exception {
            var result = createCrosswordResult();
            var response = createCrosswordResponse();

            var crosswordsResult = new GetStandardCrosswordsResult(
                    1,
                    1,
                    1,
                    List.of(result)
            );

            when(service.getCrosswords(new GetStandardCrosswordsCommand(
                    10, 0, null, null, null, null, null, null, null
            ))).thenReturn(crosswordsResult);

            when(mapper.map(result)).thenReturn(response);

            mockMvc.perform(get("/api/standard-crosswords"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.totalPages").value(1))
                    .andExpect(jsonPath("$.numberOfElements").value(1))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.crosswords[0].id").value("crossword-id"));

            verify(service).getCrosswords(new GetStandardCrosswordsCommand(
                    10, 0, null, null, null, null, null, null, null
            ));
            verify(mapper).map(result);
        }

        @Test
        @DisplayName("Should return crosswords with filters and pagination")
        void shouldReturnCrosswordsWithFiltersAndPagination() throws Exception {
            var crosswordsResult = new GetStandardCrosswordsResult(
                    2,
                    3,
                    6,
                    List.of()
            );

            when(service.getCrosswords(new GetStandardCrosswordsCommand(
                    20,
                    1,
                    10,
                    15,
                    "provider",
                    "model",
                    "creator",
                    "pl",
                    "animals"
            ))).thenReturn(crosswordsResult);

            mockMvc.perform(get("/api/standard-crosswords")
                            .param("creator", "creator")
                            .param("height", "10")
                            .param("width", "15")
                            .param("provider", "provider")
                            .param("model", "model")
                            .param("language", "pl")
                            .param("theme", "animals")
                            .param("page", "1")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalPages").value(2))
                    .andExpect(jsonPath("$.numberOfElements").value(3))
                    .andExpect(jsonPath("$.totalElements").value(6))
                    .andExpect(jsonPath("$.crosswords").isEmpty());

            verify(service).getCrosswords(new GetStandardCrosswordsCommand(
                    20,
                    1,
                    10,
                    15,
                    "provider",
                    "model",
                    "creator",
                    "pl",
                    "animals"
            ));

            verifyNoInteractions(mapper);
        }

        @Test
        @DisplayName("Should return 400 when page size exceeds maximum")
        void shouldReturnBadRequestWhenPageSizeExceedsMaximum() throws Exception {
            mockMvc.perform(get("/api/standard-crosswords")
                            .param("size", "101"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(service, mapper);
        }
    }

    private GetStandardCrosswordResult createCrosswordResult() {
        return new GetStandardCrosswordResult(
                "crossword-id",
                "animals",
                5,
                5,
                "pl",
                "creator",
                Set.of(),
                IdentifierDisplayMode.OUTSIDE_GRID
        );
    }

    private GetStandardCrosswordResponseDto createCrosswordResponse() {
        return new GetStandardCrosswordResponseDto(
                "crossword-id",
                "animals",
                5,
                5,
                "pl",
                "creator",
                new String[5][5],
                List.of(),
                IdentifierDisplayMode.OUTSIDE_GRID
        );
    }
}
