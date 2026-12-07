package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "provider_model", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"provider", "model"})
})
public class MySqlProviderModelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY, optional = false)
    private MySqlProviderEntity provider;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY, optional = false)
    private MySqlModelEntity model;

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY, mappedBy = "providerModel", orphanRemoval = true)
    private Set<MySqlClueEntity> clues = new HashSet<>();

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY, mappedBy = "providerModel", orphanRemoval = true)
    private Set<MySqlStandardCrosswordEntity> crosswords = new HashSet<>();
}
