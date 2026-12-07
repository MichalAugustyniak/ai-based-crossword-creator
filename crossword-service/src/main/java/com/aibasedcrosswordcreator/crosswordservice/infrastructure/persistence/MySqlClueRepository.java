package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlClueEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlLanguageEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlProviderModelEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlThemeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface MySqlClueRepository extends JpaRepository<MySqlClueEntity, Long> {
    List<MySqlClueEntity> findAllByThemeAndLanguage(MySqlThemeEntity theme, MySqlLanguageEntity language);

    @Query("SELECT c " +
            "FROM MySqlClueEntity c " +
            "JOIN FETCH c.word cw " +
            "WHERE c.theme = :theme AND c.language = :language AND c.providerModel = :providerModel AND LENGTH(c.word.text) <= :maxLength")
    List<MySqlClueEntity> findByThemeAndLanguageAndProviderModelFetchedWord(
            @Param("theme") MySqlThemeEntity theme,
            @Param("language") MySqlLanguageEntity language,
            @Param("providerModel") MySqlProviderModelEntity providerModel,
            @Param("maxLength") int maxLength
    );

    @Query("SELECT c " +
            "FROM MySqlClueEntity c " +
            "JOIN FETCH c.word cw " +
            "WHERE c.theme = :theme AND c.language = :language AND c.providerModel IS null AND LENGTH(c.word.text) <= :maxLength")
    List<MySqlClueEntity> findByThemeAndLanguageAndProviderModelIsNullFetchedWord(
            @Param("theme") MySqlThemeEntity theme,
            @Param("language") MySqlLanguageEntity language,
            @Param("maxLength") int maxLength
    );

    @Query("SELECT c " +
            "FROM MySqlClueEntity c " +
            "JOIN FETCH c.word cw " +
            "WHERE c.theme = :theme AND c.language = :language AND c.providerModel = :providerModel")
    List<MySqlClueEntity> findByThemeAndLanguageAndProviderModelFetchedWord(
            @Param("theme") MySqlThemeEntity theme,
            @Param("language") MySqlLanguageEntity language,
            @Param("providerModel") MySqlProviderModelEntity providerModel);

    @Query("SELECT c " +
            "FROM MySqlClueEntity c " +
            "JOIN FETCH c.word cw " +
            "WHERE cw.text IN :texts AND c.language = :language AND c.theme = :theme AND c.providerModel = :providerModel")
    List<MySqlClueEntity> findAllByTextInAndThemeAndLanguageAndProviderModelFetchedWord(
            @Param("texts") Collection<String> texts,
            @Param("theme") MySqlThemeEntity theme,
            @Param("language") MySqlLanguageEntity language,
            @Param("providerModel") MySqlProviderModelEntity providerModel
    );

    @Query("SELECT c " +
            "FROM MySqlClueEntity c " +
            "JOIN FETCH c.word cw " +
            "WHERE cw.text IN :texts AND c.language = :language AND c.theme = :theme AND c.providerModel IS null")
    List<MySqlClueEntity> findAllByTextInAndThemeAndLanguageAndProviderModelIsNullFetchedWord(
            @Param("texts") Collection<String> texts,
            @Param("theme") MySqlThemeEntity theme,
            @Param("language") MySqlLanguageEntity language
    );
}
