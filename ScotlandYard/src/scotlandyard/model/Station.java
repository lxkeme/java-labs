package scotlandyard.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Остановка на поле: номер, координаты для отрисовки и список соседей
 * для каждого вида транспорта.
 *
 * Связи создаются методом connect() и сразу в обе стороны, поэтому
 * отдельно хранить обратные рёбра не нужно.
 */
public class Station {

    private final int number;
    private final int x;
    private final int y;

    private final Map<Transport, List<Station>> links = new EnumMap<>(Transport.class);

    public Station(int number, int x, int y) {
        this.number = number;
        this.x = x;
        this.y = y;
    }

    /** Соединяет две остановки этим видом транспорта (в обе стороны). */
    public void connect(Station other, Transport transport) {
        if (other == null || other == this) {
            return;
        }
        addLink(other, transport);
        other.addLink(this, transport);
    }

    private void addLink(Station other, Transport transport) {
        List<Station> list = links.computeIfAbsent(transport, key -> new ArrayList<>());
        if (!list.contains(other)) {
            list.add(other);
        }
    }

    /** Куда можно уехать отсюда этим транспортом. */
    public List<Station> neighbours(Transport transport) {
        return List.copyOf(links.getOrDefault(transport, List.of()));
    }

    /** Есть ли у остановки паромное сообщение (только для чёрного билета). */
    public boolean isRiverStation() {
        return links.containsKey(Transport.FERRY);
    }

    public int number() {
        return number;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    @Override
    public String toString() {
        return "Остановка " + number;
    }
}
