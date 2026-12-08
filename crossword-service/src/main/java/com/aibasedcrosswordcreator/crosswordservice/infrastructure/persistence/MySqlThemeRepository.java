package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlThemeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MySqlThemeRepository extends JpaRepository<MySqlThemeEntity, Long> {
    Optional<MySqlThemeEntity> findByName(String name);
}
