package scotlandyard.model;

/** Решение Мистера Икс о ходе: каким транспортом и куда. */
public record MrXMove(Transport transport, Station destination, boolean black) {
}
