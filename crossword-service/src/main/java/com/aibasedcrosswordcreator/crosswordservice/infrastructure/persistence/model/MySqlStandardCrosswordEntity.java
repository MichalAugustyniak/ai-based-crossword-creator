package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordId;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "standard_crosswords")
public class MySqlStandardCrosswordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false)
    private String uuid;

    @Column(nullable = false)
    private Integer width;

    @Column(nullable = false)
    private Integer height;

    private String creator;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST},
            fetch = FetchType.LAZY, optional = false)
    private MySqlThemeEntity theme;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST},
            fetch = FetchType.LAZY, optional = false)
    private MySqlLanguageEntity language;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST},
            fetch = FetchType.LAZY)
    private MySqlProviderModelEntity providerModel;

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST},
            fetch = FetchType.LAZY, mappedBy = "crossword", orphanRemoval = true)
    private Set<MySqlCoordinatesEntity> coordinates = new HashSet<>();

    @Column(nullable = false)
    private IdentifierDisplayMode identifierDisplayMode;

    public StandardCrossword toDomain() {
        var words = coordinates.stream()
                .map(c -> new StandardCrossword.PlacedWord(
                        c.getX(),
                        c.getY(),
                        c.getClue().getWord().getText(),
                        c.getClue().getText(),
                        StandardCrossword.PlacedWord.Orientation.valueOf(c.getOrientation()),
                        c.getIdentifier()))
                .collect(Collectors.toSet());

        return new StandardCrossword(
                new CrosswordId(uuid),
                width,
                height,
                creator,
                theme.getName(),
                language.getText(),
                providerModel == null || providerModel.getProvider() == null ? null : providerModel.getProvider().getName(),
                providerModel == null || providerModel.getModel().getName() == null ? null : providerModel.getModel().getName(),
                words,
                identifierDisplayMode,
                createdAt
        );
    }
}