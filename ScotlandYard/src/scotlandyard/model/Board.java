package scotlandyard.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Игровое поле: все остановки, стартовые тайлы и поиск расстояний для ИИ. */
public class Board {

    private final List<Station> stations;
    private final List<Station> startStations;

    public Board(List<Station> stations, List<Station> startStations) {
        this.stations = List.copyOf(stations);
        this.startStations = List.copyOf(startStations);
    }

    public List<Station> allStations() {
        return stations;
    }

    /** 18 стартовых остановок, с которых игроки начинают партию. */
    public List<Station> startStations() {
        return startStations;
    }

    public Station station(int number) {
        return stations.get(number - 1);
    }

    public List<Station> neighbours(Station from, Transport transport) {
        return from.neighbours(transport);
    }

    /**
     * Кратчайшее число перегонов между остановками (парому не доверяем,
     * им пользуется только Мистер Икс по чёрному билету).
     */
    public int distance(Station from, Station to) {
        if (from == to) {
            return 0;
        }

        Map<Station, Integer> visited = new HashMap<>();
        Deque<Station> queue = new ArrayDeque<>();

        visited.put(from, 0);
        queue.add(from);

        while (!queue.isEmpty()) {
            Station current = queue.poll();
            int nextDistance = visited.get(current) + 1;

            for (Transport transport : Transport.values()) {
                if (transport == Transport.FERRY) {
                    continue;
                }
                for (Station neighbour : current.neighbours(transport)) {
                    if (!visited.containsKey(neighbour)) {
                        visited.put(neighbour, nextDistance);
                        if (neighbour == to) {
                            return nextDistance;
                        }
                        queue.add(neighbour);
                    }
                }
            }
        }
        return Integer.MAX_VALUE;
    }
}
