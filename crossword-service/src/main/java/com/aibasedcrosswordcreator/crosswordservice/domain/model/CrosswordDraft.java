package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.CannotPlaceWordException;
import lombok.Getter;

import java.util.*;

public class CrosswordDraft {

    private final CrosswordCell[][] body;

    @Getter
    private final IdentifierDisplayMode identifierDisplayMode;

    private final List<CrosswordDraftWord> words = new ArrayList<>();

    public CrosswordDraft(
            int height,
            int width,
            IdentifierDisplayMode identifierDisplayMode
    ) {
        if (height <= 0 || width <= 0) {
            throw new IllegalArgumentException("Invalid crossword dimensions");
        }

        this.identifierDisplayMode = Objects.requireNonNull(identifierDisplayMode);
        this.body = new CrosswordCell[height][width];

        for (int h = 0; h < height; h++) {
            for (int w = 0; w < width; w++) {
                body[h][w] = new CrosswordCell();
            }
        }
    }

    public int getHeight() {
        return body.length;
    }

    public int getWidth() {
        return body[0].length;
    }

    public List<CrosswordDraftWord> getWords() {
        return List.copyOf(words);
    }

    public CrosswordCell getCellAt(Point point) {
        Objects.requireNonNull(point, "Point cannot be null");

        if (isOutside(point)) {
            throw new IndexOutOfBoundsException("Point outside crossword: " + point);
        }

        return getCell(point);
    }

    public void placeWord(
            String content,
            String identifier,
            WordOrientation orientation,
            Point startPoint
    ) {
        Objects.requireNonNull(content, "Word cannot be null");
        Objects.requireNonNull(identifier, "Identifier cannot be null");
        Objects.requireNonNull(orientation, "Orientation cannot be null");
        Objects.requireNonNull(startPoint, "Start point cannot be null");

        if (content.isBlank()) {
            throw new CannotPlaceWordException("Word cannot be blank");
        }

        if (identifier.isBlank()) {
            throw new CannotPlaceWordException("Identifier cannot be blank");
        }

        if (words.stream().anyMatch(word ->
                word.getIdentifier().equals(identifier))) {
            throw new CannotPlaceWordException("Identifier already exists: " + identifier);
        }

        var normalizedContent = content.toLowerCase(Locale.ROOT);

        var word = new CrosswordDraftWord(
                orientation,
                startPoint,
                normalizedContent,
                identifier
        );

        var letterPositions = getLetterPositions(word);

        validatePlacement(word, letterPositions);

        applyPlacement(word, letterPositions);
    }

    private List<Point> getLetterPositions(CrosswordDraftWord word) {
        var positions = new ArrayList<Point>();

        for (int i = 0; i < word.getContent().length(); i++) {
            var h = word.getStartPoint().hIndex();
            var w = word.getStartPoint().wIndex();

            if (word.getOrientation() == WordOrientation.HORIZONTAL) {
                w += i;
            } else {
                h += i;
            }

            positions.add(new Point(h, w));
        }

        return positions;
    }

    private void validatePlacement(
            CrosswordDraftWord word,
            List<Point> letterPositions
    ) {
        validateLetterPositions(word, letterPositions);
        validateIdentifierPosition(word);
        validateWordAdjacency(letterPositions);
    }

    private void validateLetterPositions(
            CrosswordDraftWord word,
            List<Point> positions
    ) {
        for (int i = 0; i < positions.size(); i++) {
            var position = positions.get(i);

            if (isOutside(position)) {
                throw new CannotPlaceWordException("Word exceeds crossword boundaries");
            }

            var cell = getCell(position);

            if (cell.isIdentifier()) {
                throw new CannotPlaceWordException(
                        "Word cannot overlap an identifier"
                );
            }

            if (cell.isLetter() &&
                    !cell.getContent().equals(
                            String.valueOf(word.getContent().charAt(i))
                    )) {
                throw new CannotPlaceWordException(
                        "Conflicting letters at " + position
                );
            }
        }
    }

    private void validateIdentifierPosition(CrosswordDraftWord word) {
        if (identifierDisplayMode == IdentifierDisplayMode.OUTSIDE_GRID) {
            return;
        }

        var identifierPosition = getIdentifierPosition(word);

        if (isOutside(identifierPosition)) {
            throw new CannotPlaceWordException(
                    "Identifier exceeds crossword boundaries"
            );
        }

        if (!getCell(identifierPosition).isEmpty()) {
            throw new CannotPlaceWordException(
                    "Identifier position is already occupied"
            );
        }
    }

    private Point getIdentifierPosition(CrosswordDraftWord word) {
        var h = word.getStartPoint().hIndex();
        var w = word.getStartPoint().wIndex();

        if (word.getOrientation() == WordOrientation.HORIZONTAL) {
            return new Point(h, w - 1);
        }

        return new Point(h - 1, w);
    }

    private void validateWordAdjacency(List<Point> letterPositions) {
        var wordPositions = new HashSet<>(letterPositions);

        for (var point : letterPositions) {
            var currentCell = getCell(point);

            for (var neighbor : getNeighbors(point)) {
                if (isOutside(neighbor) || wordPositions.contains(neighbor)) {
                    continue;
                }

                var neighborCell = getCell(neighbor);

                if (!neighborCell.isLetter()) {
                    continue;
                }

                boolean belongsToSameWord = currentCell.getOwners().stream()
                        .anyMatch(neighborCell.getOwners()::contains);

                if (!belongsToSameWord) {
                    throw new CannotPlaceWordException(
                            "Word touches another word without crossing"
                    );
                }
            }
        }
    }

    private List<Point> getNeighbors(Point point) {
        return List.of(
                new Point(point.hIndex() - 1, point.wIndex()),
                new Point(point.hIndex() + 1, point.wIndex()),
                new Point(point.hIndex(), point.wIndex() - 1),
                new Point(point.hIndex(), point.wIndex() + 1)
        );
    }

    private void applyPlacement(
            CrosswordDraftWord word,
            List<Point> positions
    ) {
        if (identifierDisplayMode == IdentifierDisplayMode.SEPARATE_CELL) {
            getCell(getIdentifierPosition(word))
                    .placeIdentifier(word.getIdentifier(), word);
        }

        for (int i = 0; i < positions.size(); i++) {
            var position = positions.get(i);

            getCell(position).placeLetter(
                    String.valueOf(word.getContent().charAt(i)),
                    word
            );
        }

        words.add(word);
    }

    private boolean isOutside(Point point) {
        return point.hIndex() < 0
                || point.hIndex() >= getHeight()
                || point.wIndex() < 0
                || point.wIndex() >= getWidth();
    }

    private CrosswordCell getCell(Point point) {
        return body[point.hIndex()][point.wIndex()];
    }

    public boolean touchesAllEdges() {
        return words.stream().anyMatch(this::touchesTopEdge)
                && words.stream().anyMatch(this::touchesBottomEdge)
                && words.stream().anyMatch(this::touchesLeftEdge)
                && words.stream().anyMatch(this::touchesRightEdge);
    }

    private boolean touchesTopEdge(CrosswordDraftWord word) {
        var start = word.getStartPoint();

        if (identifierDisplayMode == IdentifierDisplayMode.SEPARATE_CELL
                && word.getOrientation() == WordOrientation.VERTICAL) {
            return start.hIndex() - 1 == 0;
        }

        return start.hIndex() == 0;
    }

    private boolean touchesBottomEdge(CrosswordDraftWord word) {
        var start = word.getStartPoint();
        var end = start.hIndex()
                + (word.getOrientation() == WordOrientation.VERTICAL
                ? word.getContent().length() - 1 : 0);

        return end == body.length - 1;
    }

    private boolean touchesLeftEdge(CrosswordDraftWord word) {
        var start = word.getStartPoint();

        if (identifierDisplayMode == IdentifierDisplayMode.SEPARATE_CELL
                && word.getOrientation() == WordOrientation.HORIZONTAL) {
            return start.wIndex() - 1 == 0;
        }

        return start.wIndex() == 0;
    }

    private boolean touchesRightEdge(CrosswordDraftWord word) {
        var start = word.getStartPoint();
        var end = start.wIndex()
                + (word.getOrientation() == WordOrientation.HORIZONTAL
                ? word.getContent().length() - 1 : 0);

        return end == body[0].length - 1;
    }
}
