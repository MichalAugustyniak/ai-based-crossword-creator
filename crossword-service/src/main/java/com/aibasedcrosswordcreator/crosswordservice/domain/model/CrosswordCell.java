package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Getter
@NoArgsConstructor
public class CrosswordCell {

    private String content;
    private CrosswordCellType type = CrosswordCellType.EMPTY;
    private final Set<CrosswordDraftWord> owners = new HashSet<>();

    public void placeLetter(String letter, CrosswordDraftWord owner) {
        if (type != CrosswordCellType.EMPTY && type != CrosswordCellType.LETTER) {
            throw new IllegalStateException("Cannot place a letter in this cell");
        }

        if (type == CrosswordCellType.LETTER && !content.equals(letter)) {
            throw new IllegalStateException("Conflicting letters");
        }

        this.content = letter;
        this.type = CrosswordCellType.LETTER;
        this.owners.add(owner);
    }

    public void placeIdentifier(String identifier, CrosswordDraftWord owner) {
        if (type != CrosswordCellType.EMPTY) {
            throw new IllegalStateException("Identifier cell must be empty");
        }

        this.content = identifier;
        this.type = CrosswordCellType.IDENTIFIER;
        this.owners.add(owner);
    }

    public boolean isEmpty() {
        return type == CrosswordCellType.EMPTY;
    }

    public boolean isLetter() {
        return type == CrosswordCellType.LETTER;
    }

    public boolean isIdentifier() {
        return type == CrosswordCellType.IDENTIFIER;
    }

    public Set<CrosswordDraftWord> getOwners() {
        return Collections.unmodifiableSet(owners);
    }
}
