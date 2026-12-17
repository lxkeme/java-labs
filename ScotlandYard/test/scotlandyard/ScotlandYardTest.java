package scotlandyard;

import scotlandyard.model.Board;
import scotlandyard.model.BoardFactory;
import scotlandyard.model.Detective;
import scotlandyard.model.GameEngine;
import scotlandyard.model.JournalEntry;
import scotlandyard.model.MrXMove;
import scotlandyard.model.MrXStrategy;
import scotlandyard.model.Station;
import scotlandyard.model.Transport;

import java.util.List;
import java.util.Random;

/**
 * Простые проверки правил игры Scotland Yard.
 *
 * Тесты не используют сторонних библиотек: каждый метод сам проверяет
 * ожидаемое условие, а в конце печатается итог. Если что-то не так,
 * программа завершается с кодом 1.
 *
 * Запуск: java -cp out-test scotlandyard.ScotlandYardTest
 */
public class ScotlandYardTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testBoard();
        testInitialState();
        testMrXTurnIsLogged();
        testCustomStrategyCanBeInjected();
        testDetectiveMovePaysTicket();
        testOccupiedStationIsNotATarget();
        testCaptureEndsGame();
        testRevealOnlyOnAllowedRounds();

        System.out.println();
        System.out.println("Пройдено проверок: " + passed + ", провалено: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ── поле ─────────────────────────────────────────────────────────────────

    private static void testBoard() {
        System.out.println("Поле");

        Board board = BoardFactory.create();
        check("остановок 40", board.allStations().size() == 40);
        check("стартовых тайлов 18", board.startStations().size() == 18);

        long river = board.allStations().stream().filter(Station::isRiverStation).count();
        check("речных остановок 4", river == 4);

        boolean connected = true;
        Station first = board.station(1);
        for (Station station : board.allStations()) {
            if (board.distance(first, station) == Integer.MAX_VALUE) {
                connected = false;
            }
        }
        check("все остановки достижимы", connected);
    }

    // ── старт партии ─────────────────────────────────────────────────────────

    private static void testInitialState() {
        System.out.println("Старт партии");

        Board board = BoardFactory.create();
        GameEngine engine = GameEngine.newGame(board, 3, new Random(1));

        check("раунд 1", engine.round() == 1);
        check("первым ходит Мистер Икс", engine.phase() == GameEngine.Phase.MRX);
        check("в ход Мистера Икс детектив ходить не может",
                !engine.moveDetective(Transport.TAXI, board.station(2)));

        check("у Мистера Икс 4 такси, 3 автобуса, 3 метро",
                engine.mrX().tickets(Transport.TAXI) == 4
                        && engine.mrX().tickets(Transport.BUS) == 3
                        && engine.mrX().tickets(Transport.UNDERGROUND) == 3);
        check("чёрных билетов по числу детективов", engine.mrX().blackTickets() == 3);

        Detective detective = engine.detectives().get(0);
        check("у детектива 11 такси, 8 автобусов, 4 метро",
                detective.tickets(Transport.TAXI) == 11
                        && detective.tickets(Transport.BUS) == 8
                        && detective.tickets(Transport.UNDERGROUND) == 4);
    }

    // ── ход Мистера Икс ──────────────────────────────────────────────────────

    private static void testMrXTurnIsLogged() {
        System.out.println("Ход Мистера Икс");

        GameEngine engine = engineWithDetectiveTurn();
        check("Мистер Икс сделал ход и передал слово детективам", engine != null);
        if (engine == null) {
            return;
        }

        List<JournalEntry> journal = engine.mrX().journal();
        check("журнал не пуст", !journal.isEmpty());
        check("первая запись журнала — раунд 1", journal.get(0).round() == 1);
        check("в первый ход Мистер Икс не раскрывается", !journal.get(0).reveal());
        check("в первый ход фишка Мистера Икса скрыта", !engine.mrX().isVisible());
        check("последняя запись журнала указывает на текущую остановку",
                journal.get(journal.size() - 1).station() == engine.mrX().getStation());
    }

    // ── ходы детективов ──────────────────────────────────────────────────────

    private static void testCustomStrategyCanBeInjected() {
        System.out.println("Расширение: своя стратегия Мистера Икс");

        Board board = BoardFactory.create();
        // стратегия-лямбда: всегда берёт первый допустимый ход
        MrXStrategy strategy = engine -> engine.legalMrXMoves().get(0);

        GameEngine engine = GameEngine.newGame(board, 3, new Random(1), strategy);
        List<MrXMove> legal = engine.legalMrXMoves();
        check("есть доступные ходы", !legal.isEmpty());
        if (legal.isEmpty()) {
            return;
        }

        MrXMove expected = legal.get(0);
        engine.performMrXTurn();

        JournalEntry first = engine.mrX().journal().get(0);
        check("движок использовал переданную стратегию",
                first.transport() == expected.transport()
                        && first.station() == expected.destination());
    }

    private static void testDetectiveMovePaysTicket() {
        System.out.println("Ход детектива");

        GameEngine engine = engineWithDetectiveTurn();
        check("сейчас ход детектива", engine != null);
        if (engine == null) {
            return;
        }

        Detective detective = engine.currentDetective();
        Transport chosen = null;
        Station target = null;

        for (Transport transport : new Transport[]{
                Transport.TAXI, Transport.BUS, Transport.UNDERGROUND}) {
            List<Station> targets = engine.legalTargets(detective, transport);
            if (!targets.isEmpty()) {
                chosen = transport;
                target = targets.get(0);
                break;
            }
        }

        check("у детектива есть допустимый ход", chosen != null);
        if (chosen == null) {
            return;
        }

        int detectiveTickets = detective.tickets(chosen);
        int mrXTickets = engine.mrX().tickets(chosen);

        check("ход разрешён", engine.moveDetective(chosen, target));
        check("детектив потратил билет", detective.tickets(chosen) == detectiveTickets - 1);
        check("билет достался Мистеру Икс", engine.mrX().tickets(chosen) == mrXTickets + 1);
        check("детектив переместился на выбранную остановку",
                detective.getStation() == target);
    }

    private static void testOccupiedStationIsNotATarget() {
        System.out.println("Запрет на две фишки детективов на одной остановке");

        GameEngine engine = engineWithDetectiveTurn();
        check("сейчас ход детектива", engine != null);
        if (engine == null) {
            return;
        }

        Detective current = engine.currentDetective();
        Detective other = engine.detectives().get(1);

        boolean occupiedIsBlocked = true;
        for (Transport transport : Transport.values()) {
            if (engine.legalTargets(current, transport).contains(other.getStation())) {
                occupiedIsBlocked = false;
            }
        }
        check("нельзя встать на остановку другого детектива", occupiedIsBlocked);

        boolean onlyNeighbours = true;
        for (Transport transport : new Transport[]{
                Transport.TAXI, Transport.BUS, Transport.UNDERGROUND}) {
            List<Station> targets = engine.legalTargets(current, transport);
            for (Station station : targets) {
                if (!engine.board().neighbours(current.getStation(), transport).contains(station)) {
                    onlyNeighbours = false;
                }
            }
        }
        check("все допустимые ходы — соседние остановки", onlyNeighbours);
    }

    // ── окончание игры ───────────────────────────────────────────────────────

    private static void testCaptureEndsGame() {
        System.out.println("Поимка Мистера Икса");

        GameEngine engine = engineWithDetectiveTurn();
        check("сейчас ход детектива", engine != null);
        if (engine == null) {
            return;
        }

        Board board = engine.board();
        Detective detective = engine.currentDetective();

        // ставим Мистера Икса на остановку 2, детектива — на соседнюю 1,
        // остальных детективов убираем с этих остановок
        engine.mrX().setStation(board.station(2));
        detective.setStation(board.station(1));
        for (Detective other : engine.detectives()) {
            if (other != detective) {
                other.setStation(board.station(40));
            }
        }

        check("у детектива есть билет на такси", detective.hasTicket(Transport.TAXI));
        check("ход на остановку Мистера Икса разрешён",
                engine.moveDetective(Transport.TAXI, board.station(2)));
        check("игра окончена победой детективов",
                engine.result() == GameEngine.Result.DETECTIVES_WIN && engine.isOver());
        check("фишка Мистера Икса показана", engine.mrX().isVisible());
    }

    private static void testRevealOnlyOnAllowedRounds() {
        System.out.println("Раскрытие только на ходах 3, 8, 13, 18");

        Board board = BoardFactory.create();
        GameEngine engine = GameEngine.newGame(board, 3, new Random(7));
        Random random = new Random(7);

        int guard = 0;
        while (!engine.isOver() && guard++ < 2000) {
            if (engine.phase() == GameEngine.Phase.MRX) {
                engine.performMrXTurn();
            } else if (engine.phase() == GameEngine.Phase.DETECTIVES) {
                randomDetectiveMove(engine, random);
            }
        }

        check("партия доиграна", engine.isOver());
        check("раундов не больше 22", engine.round() <= GameEngine.TOTAL_ROUNDS);

        boolean revealsOk = true;
        for (JournalEntry entry : engine.mrX().journal()) {
            if (entry.reveal() && entry.round() != 3 && entry.round() != 8
                    && entry.round() != 13 && entry.round() != 18) {
                revealsOk = false;
            }
        }
        check("раскрытие только на 3, 8, 13 и 18 ходах", revealsOk);
    }

    // ── вспомогательные методы ───────────────────────────────────────────────

    /** Ищет сид, при котором первый ход Мистера Икс проходит без поимки. */
    private static GameEngine engineWithDetectiveTurn() {
        Board board = BoardFactory.create();
        for (int seed = 0; seed < 50; seed++) {
            GameEngine engine = GameEngine.newGame(board, 3, new Random(seed));
            engine.performMrXTurn();
            if (engine.phase() == GameEngine.Phase.DETECTIVES) {
                return engine;
            }
        }
        return null;
    }

    /** Случайный ход текущего детектива (если ходов нет — пропуск). */
    private static void randomDetectiveMove(GameEngine engine, Random random) {
        Detective detective = engine.currentDetective();
        if (detective == null) {
            return;
        }

        for (int attempt = 0; attempt < 20; attempt++) {
            Transport transport = new Transport[]{
                    Transport.TAXI, Transport.BUS, Transport.UNDERGROUND}[random.nextInt(3)];
            List<Station> targets = engine.legalTargets(detective, transport);
            if (!targets.isEmpty()) {
                engine.moveDetective(transport, targets.get(random.nextInt(targets.size())));
                return;
            }
        }
        engine.skipStuckDetective();
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name);
        }
    }
}
