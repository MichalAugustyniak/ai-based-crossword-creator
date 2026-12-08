package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlCoordinatesEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlStandardCrosswordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MySqlCoordinatesRepository extends JpaRepository<MySqlCoordinatesEntity, Long> {
    List<MySqlCoordinatesEntity> findAllByCrossword(MySqlStandardCrosswordEntity crossword);

    @Query("SELECT c " +
            "FROM MySqlCoordinatesEntity c " +
            "JOIN FETCH c.clue AS cc " +
            "JOIN FETCH cc.word " +
            "WHERE c.crossword = :crossword")
    List<MySqlCoordinatesEntity> findAllByCrosswordFetchedClueAndWord(@Param("crossword") MySqlStandardCrosswordEntity crossword);
}
