package scotlandyard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Мистер Икс: скрывается от детективов.
 *
 * В отличие от детектива, он не показывается на поле постоянно:
 * его фишка появляется только в ходы раскрытия (3, 8, 13, 18) и в конце игры.
 * Все ходы он записывает в журнал, а детективы видят лишь вид транспорта.
 */
public class MrX extends Player {

    private final List<JournalEntry> journal = new ArrayList<>();
    private final int blackTotal;

    private int blackLeft;
    private int doubleCards = 2;
    private boolean visible;
    private int collectedTickets;

    public MrX(String name, int blackTickets, Map<Transport, Integer> tickets) {
        super(name, tickets);
        this.blackTotal = blackTickets;
        this.blackLeft = blackTickets;
    }

    @Override
    public boolean isMrX() {
        return true;
    }

    public List<JournalEntry> journal() {
        return List.copyOf(journal);
    }

    public void addEntry(JournalEntry entry) {
        journal.add(entry);
    }

    public int blackTotal() {
        return blackTotal;
    }

    public int blackTickets() {
        return blackLeft;
    }

    public void useBlackTicket() {
        if (blackLeft <= 0) {
            throw new IllegalStateException("Чёрных билетов не осталось");
        }
        blackLeft--;
    }

    public int doubleCards() {
        return doubleCards;
    }

    public boolean useDoubleCard() {
        if (doubleCards <= 0) {
            return false;
        }
        doubleCards--;
        return true;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /** Сколько билетов детективы уже отдали Мистеру Икс. */
    public int collectedTickets() {
        return collectedTickets;
    }

    public void countCollectedTicket() {
        collectedTickets++;
    }
}
