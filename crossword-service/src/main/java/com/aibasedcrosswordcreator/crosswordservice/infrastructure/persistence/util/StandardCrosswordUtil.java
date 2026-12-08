package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.*;
import org.springframework.data.jpa.domain.Specification;

public class StandardCrosswordUtil {
    public static Specification<MySqlStandardCrosswordEntity> getCreatorSpecification(String creator) {
        if (creator != null && creator.equals("null")) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.isNull(root.get("creator"));
        } else {
            return (root, query, criteriaBuilder) ->
                    creator != null && creator.isEmpty() ? null : criteriaBuilder.equal(root.get("creator"), creator);
        }
    }

    public static Specification<MySqlStandardCrosswordEntity> getThemeSpecification(MySqlThemeEntity theme) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("theme"), theme);
    }

    public static Specification<MySqlStandardCrosswordEntity> getLanguageSpecification(MySqlLanguageEntity language) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("language"), language);
    }

    public static Specification<MySqlStandardCrosswordEntity> getProviderSpecification(MySqlProviderEntity provider) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.join("providerModel").get("provider"), provider);
    }

    public static Specification<MySqlStandardCrosswordEntity> getModelSpecification(MySqlModelEntity model) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.join("providerModel").get("model"), model);
    }

    public static Specification<MySqlStandardCrosswordEntity> getHeightSpecification(int height) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("height"), height);
    }

    public static Specification<MySqlStandardCrosswordEntity> getWidthSpecification(int width) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("width"), width);
    }
}