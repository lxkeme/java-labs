package scotlandyard.model;

import java.util.EnumMap;
import java.util.Map;

/**
 * Общий предок всех игроков.
 *
 * Здесь живёт всё, что одинаково у Мистера Икс и у детективов:
 * остановка, набор билетов и операции с ними. Наследники решают,
 * кто это - преступник или детектив.
 */
public abstract class Player {

    private final String name;
    private final Map<Transport, Integer> tickets = new EnumMap<>(Transport.class);
    private Station station;

    protected Player(String name, Map<Transport, Integer> initialTickets) {
        this.name = name;
        this.tickets.putAll(initialTickets);
    }

    public String getName() {
        return name;
    }

    public Station getStation() {
        return station;
    }

    public void setStation(Station station) {
        this.station = station;
    }

    public int tickets(Transport transport) {
        return tickets.getOrDefault(transport, 0);
    }

    public boolean hasTicket(Transport transport) {
        return tickets(transport) > 0;
    }

    public void useTicket(Transport transport) {
        if (!hasTicket(transport)) {
            throw new IllegalStateException("Нет билета: " + transport.title());
        }
        tickets.put(transport, tickets(transport) - 1);
    }

    /** Получить билет (Мистеру Икс достаются билеты, потраченные детективами). */
    public void receiveTicket(Transport transport) {
        tickets.put(transport, tickets(transport) + 1);
    }

    /** Сколько всего билетов осталось - по нему и определяется проигрыш детективов. */
    public int totalTickets() {
        int total = 0;
        for (int count : tickets.values()) {
            total += count;
        }
        return total;
    }

    /** Кто это: Мистер Икс или детектив. Нужен для проверок в движке. */
    public abstract boolean isMrX();
}
