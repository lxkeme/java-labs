package scotlandyard.model;

import java.util.ArrayList;
import java.util.List;

/** Создаёт игровое поле: 40 остановок на сетке 8x5 и связи между ними. */
public final class BoardFactory {

    private static final int COLS = 8;
    private static final int ROWS = 5;
    private static final int CELL = 105;
    private static final int MARGIN = 70;

    private BoardFactory() {
    }

    public static Board create() {
        List<Station> stations = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                stations.add(new Station(row * COLS + col + 1, MARGIN + col * CELL, MARGIN + row * CELL));
            }
        }

        connectTaxi(stations);
        connectBus(stations);
        connectUnderground(stations, 2, 33);
        connectUnderground(stations, 7, 22);
        connectUnderground(stations, 12, 35);
        connectUnderground(stations, 18, 29);
        connectUnderground(stations, 24, 9);
        connectUnderground(stations, 31, 14);
        connectRiver(stations);

        return new Board(stations, startStations(stations));
    }

    /** Такси ходит к соседям по горизонтали, вертикали и диагонали. */
    private static void connectTaxi(List<Station> stations) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Station from = stations.get(row * COLS + col);
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        if (dr == 0 && dc == 0) {
                            continue;
                        }
                        if (inside(row + dr, col + dc)) {
                            from.connect(stations.get((row + dr) * COLS + col + dc), Transport.TAXI);
                        }
                    }
                }
            }
        }
    }

    /** Автобус идёт вдоль линии через одну и через две остановки. */
    private static void connectBus(List<Station> stations) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Station from = stations.get(row * COLS + col);
                int[] steps = {2, 3};
                for (int step : steps) {
                    if (col + step < COLS) {
                        from.connect(stations.get(row * COLS + col + step), Transport.BUS);
                    }
                    if (row + step < ROWS) {
                        from.connect(stations.get((row + step) * COLS + col), Transport.BUS);
                    }
                }
            }
        }
    }

    private static void connectUnderground(List<Station> stations, int first, int second) {
        stations.get(first - 1).connect(stations.get(second - 1), Transport.UNDERGROUND);
    }

    /** Четыре станции у Темзы: между ними только паром, и только для Мистера Икс. */
    private static void connectRiver(List<Station> stations) {
        int[] river = {8, 16, 28, 36};
        for (int i = 0; i < river.length; i++) {
            for (int j = i + 1; j < river.length; j++) {
                stations.get(river[i] - 1).connect(stations.get(river[j] - 1), Transport.FERRY);
            }
        }
    }

    /** 18 стартовых тайлов, разбросанных по всему полю. */
    private static List<Station> startStations(List<Station> stations) {
        int[] numbers = {1, 4, 6, 9, 12, 15, 18, 20, 23, 25, 27, 30, 32, 34, 37, 38, 39, 40};
        List<Station> starts = new ArrayList<>();
        for (int number : numbers) {
            starts.add(stations.get(number - 1));
        }
        return starts;
    }

    private static boolean inside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }
}
