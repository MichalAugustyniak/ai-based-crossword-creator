package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlStandardCrosswordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MySqlStandardCrosswordRepository extends JpaRepository<MySqlStandardCrosswordEntity, Long>, JpaSpecificationExecutor<MySqlStandardCrosswordEntity> {
    @Query("SELECT c " +
            "FROM MySqlStandardCrosswordEntity c " +
            "JOIN FETCH c.theme " +
            "JOIN FETCH c.coordinates co " +
            "JOIN FETCH co.clue cl " +
            "JOIN FETCH cl.word " +
            "JOIN FETCH c.language " +
            "WHERE c.uuid = :uuid ")
    Optional<MySqlStandardCrosswordEntity> findByUuidFetchedThemeAndCoordinatesAndClueAndWordAndLanguage(@Param("uuid") String uuid);
}
