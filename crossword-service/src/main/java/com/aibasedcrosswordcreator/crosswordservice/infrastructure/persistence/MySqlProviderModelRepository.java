package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlModelEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlProviderEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlProviderModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MySqlProviderModelRepository extends JpaRepository<MySqlProviderModelEntity, Long> {
    Optional<MySqlProviderModelEntity> findByProviderAndModel(MySqlProviderEntity provider, MySqlModelEntity model);
}
