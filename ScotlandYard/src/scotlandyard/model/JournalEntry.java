package scotlandyard.model;

/**
 * Одна запись в журнале Мистера Икс.
 *
 * Детективы видят только вид транспорта. Номер остановки становится
 * известен лишь в тот ход, когда преступник себя раскрывает.
 */
public record JournalEntry(int round, Station station, Transport transport, boolean reveal, boolean black) {
}
