package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.PlacedWordResult;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlCoordinatesEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlStandardCrosswordEntity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MySqlStandardCrosswordEntityMapper {
    public static GetStandardCrosswordResult mapToGetStandardCrosswordResult(
            MySqlStandardCrosswordEntity entity
    ) {
        return new GetStandardCrosswordResult(entity.getUuid(), entity.getTheme().getName(),
                entity.getHeight(), entity.getWidth(), entity.getLanguage().getText(),
                entity.getCreator(), new HashSet<>(mapToPlacedWordResults(entity.getCoordinates())),
                entity.getIdentifierDisplayMode());
    }

    public static PlacedWordResult mapToPlacedWordResult(MySqlCoordinatesEntity entity) {
        return new PlacedWordResult(entity.getClue().getWord().getText(), entity.getIdentifier(),
                entity.getClue().getText(), entity.getOrientation(),
                new PlacedWordResult.Coordinates(entity.getY(), entity.getX()));
    }

    public static List<PlacedWordResult> mapToPlacedWordResults(Set<MySqlCoordinatesEntity> entities) {
        return entities.stream()
                .map(MySqlStandardCrosswordEntityMapper::mapToPlacedWordResult)
                .toList();
    }
}
