package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlWordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface MySqlWordRepository extends JpaRepository<MySqlWordEntity, Long> {
    @Query("SELECT w FROM MySqlWordEntity w WHERE w.text IN :texts")
    List<MySqlWordEntity> findAllByTextIn(Collection<String> texts);
}
