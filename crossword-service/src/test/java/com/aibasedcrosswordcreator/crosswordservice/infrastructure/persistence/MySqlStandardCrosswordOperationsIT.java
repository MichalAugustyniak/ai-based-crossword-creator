package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordsResult;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordId;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MySqlStandardCrosswordOperations.class)
class MySqlStandardCrosswordOperationsIT {

    @Container
    static final MySQLContainer MYSQL =
            new MySQLContainer("mysql:8.4");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
    }

    @Autowired
    private MySqlStandardCrosswordOperations operations;

    @Autowired
    private MySqlStandardCrosswordRepository standardCrosswordRepository;

    @Autowired
    private MySqlLanguageRepository languageRepository;

    @Autowired
    private MySqlThemeRepository themeRepository;

    @Autowired
    private MySqlProviderRepository providerRepository;

    @Autowired
    private MySqlModelRepository modelRepository;

    @Autowired
    private MySqlProviderModelRepository providerModelRepository;

    @Autowired
    private EntityManager entityManager;

    private static final String PROVIDER = "OpenAI";
    private static final String MODEL = "GPT";

    private static final IdentifierDisplayMode OUTSIDE_GRID =
            IdentifierDisplayMode.OUTSIDE_GRID;

    private static final IdentifierDisplayMode SEPARATE_CELL =
            IdentifierDisplayMode.SEPARATE_CELL;

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("Should save new crossword")
        void shouldSaveNewCrossword() {
            // given
            var language = createLanguage("en");
            var theme = createTheme("Animals");
            var providerModel = createProviderModel(PROVIDER, MODEL);

            createClue("cat", "A feline", language, theme, providerModel);

            var crossword = createCrossword(
                    "Animals",
                    "en",
                    PROVIDER,
                    MODEL,
                    Set.of(placedWord("cat", "A feline", "1")),
                    OUTSIDE_GRID
            );

            // when
            var result = operations.save(crossword);

            // then
            assertThat(result.id()).isEqualTo(crossword.id());
            assertThat(result.width()).isEqualTo(crossword.width());
            assertThat(result.height()).isEqualTo(crossword.height());
            assertThat(result.theme()).isEqualTo("Animals");
            assertThat(result.language()).isEqualTo("en");
            assertThat(result.creator()).isEqualTo("tester");
            assertThat(result.provider()).isEqualTo(PROVIDER);
            assertThat(result.model()).isEqualTo(MODEL);
            assertThat(result.identifierDisplayMode()).isEqualTo(OUTSIDE_GRID);
            assertThat(result.words()).containsExactlyInAnyOrder(
                    placedWord("cat", "A feline", "1")
            );

            assertThat(standardCrosswordRepository.count()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should save crossword with separate cell identifiers")
        void shouldSaveCrosswordWithSeparateCellIdentifiers() {
            // given
            var language = createLanguage("en");
            var theme = createTheme("Animals");
            var providerModel = createProviderModel(PROVIDER, MODEL);

            createClue("cat", "A feline", language, theme, providerModel);

            var crossword = createCrossword(
                    "Animals",
                    "en",
                    PROVIDER,
                    MODEL,
                    Set.of(placedWord("cat", "A feline", "1")),
                    SEPARATE_CELL
            );

            // when
            var result = operations.save(crossword);

            // then
            assertThat(result.identifierDisplayMode()).isEqualTo(SEPARATE_CELL);
        }

        @Test
        @DisplayName("Should save crossword without provider and model")
        void shouldSaveCrosswordWithoutProviderAndModel() {
            // given
            var language = createLanguage("en");
            var theme = createTheme("Animals");

            createClue("cat", "A feline", language, theme, null);

            var crossword = createCrossword(
                    "Animals",
                    "en",
                    null,
                    null,
                    Set.of(placedWord("cat", "A feline", "1")),
                    OUTSIDE_GRID
            );

            // when
            var result = operations.save(crossword);

            // then
            assertThat(result.id()).isEqualTo(crossword.id());
            assertThat(result.provider()).isNull();
            assertThat(result.model()).isNull();
            assertThat(result.words()).hasSize(1);
        }

        @Test
        @DisplayName("Should update existing crossword")
        void shouldUpdateExistingCrossword() {
            // given
            var language = createLanguage("en");
            var theme = createTheme("Animals");
            var providerModel = createProviderModel(PROVIDER, MODEL);

            createClue("cat", "A feline", language, theme, providerModel);
            createClue("dog", "A canine", language, theme, providerModel);

            var original = createCrossword(
                    "Animals",
                    "en",
                    PROVIDER,
                    MODEL,
                    Set.of(placedWord("cat", "A feline", "1")),
                    OUTSIDE_GRID
            );

            operations.save(original);

            var updated = new StandardCrossword(
                    original.id(),
                    7,
                    6,
                    original.creator(),
                    original.theme(),
                    original.language(),
                    original.provider(),
                    original.model(),
                    Set.of(
                            placedWord("cat", "A feline", "1"),
                            placedWord("dog", "A canine", "2")
                    ),
                    SEPARATE_CELL,
                    original.createdAt()
            );

            // when
            var result = operations.save(updated);

            // then
            assertThat(standardCrosswordRepository.count()).isEqualTo(1);
            assertThat(result.id()).isEqualTo(original.id());
            assertThat(result.width()).isEqualTo(7);
            assertThat(result.height()).isEqualTo(6);
            assertThat(result.identifierDisplayMode()).isEqualTo(SEPARATE_CELL);
            assertThat(result.words()).containsExactlyInAnyOrder(
                    placedWord("cat", "A feline", "1"),
                    placedWord("dog", "A canine", "2")
            );
        }

        @Test
        @DisplayName("Should reuse existing theme language and provider model")
        void shouldReuseExistingThemeLanguageAndProviderModel() {
            // given
            var language = createLanguage("en");
            var theme = createTheme("Animals");
            var providerModel = createProviderModel(PROVIDER, MODEL);

            createClue("cat", "A feline", language, theme, providerModel);

            var crossword = createCrossword(
                    "Animals",
                    "en",
                    PROVIDER,
                    MODEL,
                    Set.of(placedWord("cat", "A feline", "1")),
                    OUTSIDE_GRID
            );

            // when
            operations.save(crossword);

            // then
            assertThat(languageRepository.count()).isEqualTo(1);
            assertThat(themeRepository.count()).isEqualTo(1);
            assertThat(providerRepository.count()).isEqualTo(1);
            assertThat(modelRepository.count()).isEqualTo(1);
            assertThat(providerModelRepository.count()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("Should return crossword when it exists")
        void shouldReturnCrosswordWhenItExists() {
            // given
            var saved = saveFixtureCrossword(
                    "Animals",
                    "en",
                    PROVIDER,
                    MODEL,
                    "cat",
                    "A feline",
                    "tester",
                    7,
                    5
            );

            entityManager.flush();
            entityManager.clear();

            // when
            var result = operations.findById(saved.id());

            // then
            assertThat(result).isPresent();
            assertThat(result.get().id()).isEqualTo(saved.id());
            assertThat(result.get().theme()).isEqualTo("Animals");
            assertThat(result.get().language()).isEqualTo("en");
            assertThat(result.get().provider()).isEqualTo(PROVIDER);
            assertThat(result.get().model()).isEqualTo(MODEL);
            assertThat(result.get().words()).containsExactlyInAnyOrder(
                    placedWord("cat", "A feline", "1")
            );
        }

        @Test
        @DisplayName("Should return empty when crossword does not exist")
        void shouldReturnEmptyWhenCrosswordDoesNotExist() {
            // given
            var id = new CrosswordId("missing-crossword");

            // when
            var result = operations.findById(id);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("fetch()")
    class Fetch {

        @BeforeEach
        void setUp() {
            saveFixtureCrossword(
                    "Animals",
                    "en",
                    "OpenAI",
                    "GPT",
                    "cat",
                    "A feline",
                    "alice",
                    7,
                    5
            );

            saveFixtureCrossword(
                    "Plants",
                    "pl",
                    "Anthropic",
                    "Claude",
                    "tree",
                    "A woody plant",
                    "bob",
                    10,
                    8
            );

            entityManager.flush();
            entityManager.clear();
        }

        @Test
        @DisplayName("Should return all crosswords")
        void shouldReturnAllCrosswords() {
            // given
            var command = command(10, 0);

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(2);
            assertThat(result.numberOfElements()).isEqualTo(2);
            assertThat(result.crosswords()).hasSize(2);
        }

        @Test
        @DisplayName("Should filter crosswords by creator")
        void shouldFilterCrosswordsByCreator() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    null, null, "alice", null, null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(1);
            assertThat(result.crosswords())
                    .extracting(GetStandardCrosswordResult::creator)
                    .containsExactly("alice");
        }

        @Test
        @DisplayName("Should filter crosswords by theme")
        void shouldFilterCrosswordsByTheme() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    null, null, null, null, "Animals"
            );

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(1);
            assertThat(result.crosswords())
                    .extracting(GetStandardCrosswordResult::theme)
                    .containsExactly("Animals");
        }

        @Test
        @DisplayName("Should filter crosswords by language")
        void shouldFilterCrosswordsByLanguage() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    null, null, null, "pl", null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(1);
            assertThat(result.crosswords())
                    .extracting(GetStandardCrosswordResult::language)
                    .containsExactly("pl");
        }

        @Test
        @DisplayName("Should filter crosswords by provider")
        void shouldFilterCrosswordsByProvider() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    "Anthropic", null, null, null, null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(1);
            assertThat(result.crosswords())
                    .extracting(GetStandardCrosswordResult::creator)
                    .containsExactly("bob");
        }

        @Test
        @DisplayName("Should filter crosswords by model")
        void shouldFilterCrosswordsByModel() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    null, "Claude", null, null, null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(1);
            assertThat(result.crosswords())
                    .extracting(GetStandardCrosswordResult::creator)
                    .containsExactly("bob");
        }

        @Test
        @DisplayName("Should filter crosswords by dimensions")
        void shouldFilterCrosswordsByDimensions() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, 8, 10,
                    null, null, null, null, null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertThat(result.totalElements()).isEqualTo(1);
            assertThat(result.crosswords())
                    .extracting(GetStandardCrosswordResult::creator)
                    .containsExactly("bob");
        }

        @Test
        @DisplayName("Should paginate crossword results")
        void shouldPaginateCrosswordResults() {
            // given
            var firstPageCommand = command(1, 0);
            var secondPageCommand = command(1, 1);

            // when
            var firstPage = operations.fetch(firstPageCommand);
            var secondPage = operations.fetch(secondPageCommand);

            // then
            assertThat(firstPage.totalElements()).isEqualTo(2);
            assertThat(firstPage.totalPages()).isEqualTo(2);
            assertThat(firstPage.numberOfElements()).isEqualTo(1);

            assertThat(secondPage.totalElements()).isEqualTo(2);
            assertThat(secondPage.totalPages()).isEqualTo(2);
            assertThat(secondPage.numberOfElements()).isEqualTo(1);

            assertThat(firstPage.crosswords().getFirst().id())
                    .isNotEqualTo(secondPage.crosswords().getFirst().id());
        }

        @Test
        @DisplayName("Should return empty result when language does not exist")
        void shouldReturnEmptyWhenLanguageDoesNotExist() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    null, null, null, "unknown-language", null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertEmptyResult(result);
        }

        @Test
        @DisplayName("Should return empty result when provider does not exist")
        void shouldReturnEmptyWhenProviderDoesNotExist() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    "Unknown provider", null, null, null, null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertEmptyResult(result);
        }

        @Test
        @DisplayName("Should return empty result when model does not exist")
        void shouldReturnEmptyWhenModelDoesNotExist() {
            // given
            var command = new GetStandardCrosswordsCommand(
                    10, 0, null, null,
                    null, "Unknown model", null, null, null
            );

            // when
            var result = operations.fetch(command);

            // then
            assertEmptyResult(result);
        }
    }

    private StandardCrossword saveFixtureCrossword(
            String themeName,
            String languageName,
            String providerName,
            String modelName,
            String word,
            String clueText,
            String creator,
            int width,
            int height
    ) {
        var language = createLanguage(languageName);
        var theme = createTheme(themeName);
        var providerModel = createProviderModel(providerName, modelName);

        createClue(word, clueText, language, theme, providerModel);

        var crossword = new StandardCrossword(
                width,
                height,
                creator,
                themeName,
                languageName,
                providerName,
                modelName,
                Set.of(placedWord(word, clueText, "1")),
                OUTSIDE_GRID
        );

        return operations.save(crossword);
    }

    private StandardCrossword createCrossword(
            String theme,
            String language,
            String provider,
            String model,
            Set<StandardCrossword.PlacedWord> words,
            IdentifierDisplayMode displayMode
    ) {
        return new StandardCrossword(
                7,
                5,
                "tester",
                theme,
                language,
                provider,
                model,
                words,
                displayMode
        );
    }

    private StandardCrossword.PlacedWord placedWord(
            String word,
            String clue,
            String identifier
    ) {
        return new StandardCrossword.PlacedWord(
                0,
                2,
                word,
                clue,
                StandardCrossword.PlacedWord.Orientation.HORIZONTAL,
                identifier
        );
    }

    private MySqlLanguageEntity createLanguage(String text) {
        return languageRepository.findByText(text)
                .orElseGet(() -> languageRepository.save(
                        MySqlLanguageEntity.builder()
                                .text(text)
                                .build()
                ));
    }

    private MySqlThemeEntity createTheme(String name) {
        return themeRepository.findByName(name)
                .orElseGet(() -> themeRepository.save(
                        MySqlThemeEntity.builder()
                                .name(name)
                                .build()
                ));
    }

    private MySqlProviderModelEntity createProviderModel(
            String providerName,
            String modelName
    ) {
        var provider = providerRepository.findByName(providerName)
                .orElseGet(() -> providerRepository.save(
                        MySqlProviderEntity.builder()
                                .name(providerName)
                                .description("Test provider")
                                .build()
                ));

        var model = modelRepository.findByName(modelName)
                .orElseGet(() -> modelRepository.save(
                        MySqlModelEntity.builder()
                                .name(modelName)
                                .description("Test model")
                                .build()
                ));

        return providerModelRepository.findByProviderAndModel(provider, model)
                .orElseGet(() -> providerModelRepository.save(
                        MySqlProviderModelEntity.builder()
                                .provider(provider)
                                .model(model)
                                .build()
                ));
    }

    private MySqlClueEntity createClue(
            String wordText,
            String clueText,
            MySqlLanguageEntity language,
            MySqlThemeEntity theme,
            MySqlProviderModelEntity providerModel
    ) {
        var word = new MySqlWordEntity();
        word.setText(wordText);
        entityManager.persist(word);

        var clue = MySqlClueEntity.builder()
                .text(clueText)
                .word(word)
                .language(language)
                .theme(theme)
                .providerModel(providerModel)
                .build();

        entityManager.persist(clue);
        entityManager.flush();

        return clue;
    }

    private GetStandardCrosswordsCommand command(int size, int page) {
        return new GetStandardCrosswordsCommand(
                size,
                page,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    private void assertEmptyResult(GetStandardCrosswordsResult result) {
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.numberOfElements()).isZero();
        assertThat(result.totalElements()).isZero();
        assertThat(result.crosswords()).isEmpty();
    }
}
