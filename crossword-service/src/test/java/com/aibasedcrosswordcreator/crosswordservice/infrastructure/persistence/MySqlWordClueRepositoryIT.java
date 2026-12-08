package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.domain.port.WordClueRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.model.WordWithClue;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlWordEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers
@Import(MySqlWordClueRepository.class)
class MySqlWordClueRepositoryIT {

    @Container
    static final MySQLContainer MYSQL =
            new MySQLContainer("mysql:8.4");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name",
                MYSQL::getDriverClassName);
    }

    private static final String THEME = "Food";
    private static final String LANGUAGE = "English";
    private static final String PROVIDER = "OpenAI";
    private static final String MODEL = "GPT-6";

    @Autowired
    private WordClueRepository wordClueRepository;

    @Autowired
    private MySqlWordRepository wordRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Should save a new word with a clue")
    void shouldSaveNewWordWithClue() {
        // given
        var input = List.of(
                new WordWithClue("apple", "A fruit")
        );

        // when
        save(input, THEME, LANGUAGE, PROVIDER, MODEL);
        flushAndClear();

        // then
        assertWordExists("apple");

        var result = findWords(
                List.of("apple"), THEME, LANGUAGE, PROVIDER, MODEL
        );

        assertThat(result)
                .hasSize(1)
                .extracting(WordWithClue::clue)
                .containsExactly("A fruit");
    }

    @Test
    @DisplayName("Should save a new word without a clue")
    void shouldSaveNewWordWithoutClue() {
        // given
        var input = List.of(
                new WordWithClue("apple", null)
        );

        // when
        save(input, THEME, LANGUAGE, PROVIDER, MODEL);
        flushAndClear();

        // then
        assertWordExists("apple");

        var result = findWords(
                List.of("apple"), THEME, LANGUAGE, PROVIDER, MODEL
        );

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should update existing clue")
    void shouldUpdateExistingClue() {
        // given
        save(
                List.of(new WordWithClue("apple", "Old clue")),
                THEME, LANGUAGE, PROVIDER, MODEL
        );

        flushAndClear();

        // when
        save(
                List.of(new WordWithClue("apple", "New clue")),
                THEME, LANGUAGE, PROVIDER, MODEL
        );

        flushAndClear();

        // then
        var result = findWords(
                List.of("apple"), THEME, LANGUAGE, PROVIDER, MODEL
        );

        assertThat(result)
                .hasSize(1)
                .extracting(WordWithClue::clue)
                .containsExactly("New clue");
    }

    @Test
    @DisplayName("Should save a new clue without a provider and model")
    void shouldSaveClueWithoutProviderModel() {
        // given
        var input = List.of(
                new WordWithClue("apple", "A fruit")
        );

        // when
        save(input, THEME, LANGUAGE, null, null);
        flushAndClear();

        // then
        assertWordExists("apple");

        var result = findWords(
                List.of("apple"), THEME, LANGUAGE, null, null
        );

        assertThat(result)
                .hasSize(1)
                .extracting(WordWithClue::clue)
                .containsExactly("A fruit");
    }

    @Test
    @DisplayName("Should save separate clues for different providers and models")
    void shouldSaveSeparateCluesForDifferentProviderModels() {
        // given
        save(
                List.of(new WordWithClue("apple", "First clue")),
                THEME, LANGUAGE, "OpenAI", "GPT-6"
        );

        // when
        save(
                List.of(new WordWithClue("apple", "Second clue")),
                THEME, LANGUAGE, "Anthropic", "Claude"
        );

        flushAndClear();

        // then
        var firstResult = findWords(
                List.of("apple"), THEME, LANGUAGE, "OpenAI", "GPT-6"
        );

        var secondResult = findWords(
                List.of("apple"), THEME, LANGUAGE,
                "Anthropic", "Claude"
        );

        assertThat(firstResult)
                .extracting(WordWithClue::clue)
                .containsExactly("First clue");

        assertThat(secondResult)
                .extracting(WordWithClue::clue)
                .containsExactly("Second clue");

        // Słowo powinno istnieć tylko raz.
        assertWordExists("apple");
    }

    @Test
    @DisplayName("Should not create duplicate word or clue")
    void shouldNotCreateDuplicateWordOrClue() {
        // given
        var input = List.of(
                new WordWithClue("apple", "A fruit")
        );

        // when
        save(input, THEME, LANGUAGE, PROVIDER, MODEL);
        save(input, THEME, LANGUAGE, PROVIDER, MODEL);

        flushAndClear();

        // then
        assertWordExists("apple");

        var result = findWords(
                List.of("apple"), THEME, LANGUAGE, PROVIDER, MODEL
        );

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Should do nothing for empty input")
    void shouldDoNothingForEmptyInput() {
        // when
        save(List.of(), THEME, LANGUAGE, PROVIDER, MODEL);

        // then
        assertThat(wordRepository.findAllByTextIn(List.of()))
                .isEmpty();
    }

    @Test
    @DisplayName("Should reject duplicate words in input")
    void shouldRejectDuplicateWordsInInput() {
        // given
        var input = List.of(
                new WordWithClue("apple", "First clue"),
                new WordWithClue("apple", "Second clue")
        );

        // when & then
        assertThatThrownBy(() ->
                save(input, THEME, LANGUAGE, PROVIDER, MODEL)
        ).isInstanceOf(IllegalStateException.class);

        assertThat(wordRepository.findAllByTextIn(List.of("apple")))
                .isEmpty();
    }

    @Test
    @DisplayName("Should not modify input list")
    void shouldNotModifyInputList() {
        // given
        var input = List.of(
                new WordWithClue("apple", "A fruit")
        );

        // when
        save(input, THEME, LANGUAGE, PROVIDER, MODEL);

        // then
        assertThat(input).hasSize(1);
        assertThat(input.get(0).word()).isEqualTo("apple");
        assertThat(input.get(0).clue()).isEqualTo("A fruit");
    }


    // --------------------------------------------------
    // Helper methods
    // --------------------------------------------------

    private void save(
            List<WordWithClue> words,
            String theme,
            String language,
            String provider,
            String model
    ) {
        wordClueRepository.saveAllWordsWithClues(
                words, theme, language, provider, model
        );
    }

    private List<WordWithClue> findWords(
            List<String> words,
            String theme,
            String language,
            String provider,
            String model
    ) {
        return wordClueRepository.findWordsWithClues(
                words, theme, language, provider, model
        );
    }

    private void assertWordExists(String word) {
        List<MySqlWordEntity> result =
                wordRepository.findAllByTextIn(List.of(word));

        assertThat(result)
                .hasSize(1)
                .extracting(MySqlWordEntity::getText)
                .containsExactly(word);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}

