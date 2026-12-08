package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MySqlProviderRepository extends JpaRepository<MySqlProviderEntity, Long> {
    Optional<MySqlProviderEntity> findByName(String name);
}
