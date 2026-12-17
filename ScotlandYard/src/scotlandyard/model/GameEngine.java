package scotlandyard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Движок игры: здесь живут все правила.
 *
 * Порядок раунда: сначала ходит Мистер Икс (его ход записывается в журнал
 * и скрыт от детективов), затем по очереди ходят детективы. После хода
 * последнего детектива начинается новый раунд.
 *
 * Условия окончания: детективы встали на остановку Мистера Икс - победа
 * детективов; Мистер Икс сделал 22 хода или у детективов кончились билеты -
 * победа Мистера Икс.
 */
public class GameEngine {

    /** Этап, на котором сейчас находится игра. */
    public enum Phase { MRX, DETECTIVES, OVER }

    /** Итог партии. */
    public enum Result { RUNNING, DETECTIVES_WIN, MRX_WIN }

    public static final int TOTAL_ROUNDS = 22;
    /** Раунды, в которые Мистер Икс открывает своё местоположение. */
    private static final Set<Integer> REVEAL_ROUNDS = Set.of(3, 8, 13, 18);
    private static final double DOUBLE_MOVE_CHANCE = 0.2;

    private final Board board;
    private final MrX mrX;
    private final List<Detective> detectives;
    private final Random random;
    private final MrXStrategy strategy;

    private int round = 1;
    private int detectiveIndex;
    private Phase phase = Phase.MRX;
    private Result result = Result.RUNNING;
    private String resultText = "Мистер Икс делает ход";

    public GameEngine(Board board, MrX mrX, List<Detective> detectives, Random random) {
        this(board, mrX, detectives, random, new MrXBrain(random));
    }

    /**
     * Конструктор с явной стратегией Мистера Икс.
     * Позволяет подставить любую реализацию MrXStrategy, не меняя движок.
     */
    public GameEngine(Board board, MrX mrX, List<Detective> detectives, Random random,
                      MrXStrategy strategy) {
        this.board = board;
        this.mrX = mrX;
        this.detectives = List.copyOf(detectives);
        this.random = random;
        this.strategy = strategy;
    }

    /**
     * Новая партия: раздаём стартовые тайлы, билеты и ставим фишки.
     *
     * @param detectiveCount сколько детективов играет (1..4)
     */
    public static GameEngine newGame(Board board, int detectiveCount, Random random) {
        return newGame(board, detectiveCount, random, new MrXBrain(random));
    }

    /**
     * Новая партия с явной стратегией Мистера Икс.
     */
    public static GameEngine newGame(Board board, int detectiveCount, Random random,
                                     MrXStrategy strategy) {
        List<Station> starts = new ArrayList<>(board.startStations());
        Collections.shuffle(starts, random);

        Map<Transport, Integer> mrxTickets = new EnumMap<>(Transport.class);
        mrxTickets.put(Transport.TAXI, 4);
        mrxTickets.put(Transport.BUS, 3);
        mrxTickets.put(Transport.UNDERGROUND, 3);

        MrX mrX = new MrX("Мистер Икс", detectiveCount, mrxTickets);
        mrX.setStation(starts.get(detectiveCount));

        List<Detective> detectives = new ArrayList<>();
        for (int i = 0; i < detectiveCount; i++) {
            Map<Transport, Integer> tickets = new EnumMap<>(Transport.class);
            tickets.put(Transport.TAXI, 11);
            tickets.put(Transport.BUS, 8);
            tickets.put(Transport.UNDERGROUND, 4);

            Detective detective = new Detective("Детектив " + (i + 1), i, tickets);
            detective.setStation(starts.get(i));
            detectives.add(detective);
        }
        return new GameEngine(board, mrX, detectives, random, strategy);
    }

    // ── состояние ───────────────────────────────────────────────────────────

    public Board board() {
        return board;
    }

    public MrX mrX() {
        return mrX;
    }

    public List<Detective> detectives() {
        return detectives;
    }

    public int round() {
        return round;
    }

    public Phase phase() {
        return phase;
    }

    public Result result() {
        return result;
    }

    public String resultText() {
        return resultText;
    }

    public boolean isOver() {
        return phase == Phase.OVER;
    }

    /** Чей сейчас ход среди детективов. */
    public Detective currentDetective() {
        if (phase != Phase.DETECTIVES || detectives.isEmpty()) {
            return null;
        }
        return detectives.get(detectiveIndex);
    }

    // ── ходы детективов ─────────────────────────────────────────────────────

    /** Куда может пойти детектив этим транспортом: есть билет и остановка свободна. */
    public List<Station> legalTargets(Detective detective, Transport transport) {
        List<Station> targets = new ArrayList<>();
        if (!detective.hasTicket(transport)) {
            return targets;
        }
        for (Station station : board.neighbours(detective.getStation(), transport)) {
            if (!occupiedByDetective(station, detective)) {
                targets.add(station);
            }
        }
        return targets;
    }

    private boolean occupiedByDetective(Station station, Detective except) {
        for (Detective detective : detectives) {
            if (detective != except && detective.getStation() == station) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ход детектива. Возвращает false, если ход не разрешён правилами.
     */
    public boolean moveDetective(Transport transport, Station target) {
        if (phase != Phase.DETECTIVES || result != Result.RUNNING) {
            return false;
        }

        Detective detective = currentDetective();
        if (detective == null || !legalTargets(detective, transport).contains(target)) {
            return false;
        }

        detective.useTicket(transport);
        // по правилам потраченный детективом билет достаётся Мистеру Икс
        mrX.receiveTicket(transport);
        mrX.countCollectedTicket();
        detective.setStation(target);

        if (detective.getStation() == mrX.getStation()) {
            finish(Result.DETECTIVES_WIN, "Детективы поймали Мистера Икс!");
            return true;
        }

        advanceDetective();
        return true;
    }

    /**
     * Если текущему детективу некуда идти (нет билетов или все остановки
     * заняты), ход пропускается. Возвращает true, если пропуск произошёл.
     */
    public boolean skipStuckDetective() {
        if (phase != Phase.DETECTIVES || result != Result.RUNNING) {
            return false;
        }

        Detective detective = currentDetective();
        if (detective == null || hasAnyMove(detective)) {
            return false;
        }

        advanceDetective();
        return true;
    }

    private boolean hasAnyMove(Detective detective) {
        for (Transport transport : Transport.values()) {
            if (!legalTargets(detective, transport).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void advanceDetective() {
        detectiveIndex++;
        if (detectiveIndex >= detectives.size()) {
            endRound();
        }
    }

    // ── ход Мистера Икс ─────────────────────────────────────────────────────

    /** Все варианты хода Мистера Икс: обычными билетами и чёрным. */
    public List<MrXMove> legalMrXMoves() {
        List<MrXMove> moves = new ArrayList<>();
        Station from = mrX.getStation();

        for (Transport transport : Transport.values()) {
            if (mrX.tickets(transport) > 0) {
                for (Station station : board.neighbours(from, transport)) {
                    moves.add(new MrXMove(transport, station, false));
                }
            }
        }

        if (mrX.blackTickets() > 0) {
            for (Transport transport : Transport.values()) {
                for (Station station : board.neighbours(from, transport)) {
                    moves.add(new MrXMove(transport, station, true));
                }
            }
        }
        return moves;
    }

    /** Выполняет ход Мистера Икс и передаёт ход детективам. */
    public void performMrXTurn() {
        if (phase != Phase.MRX || result != Result.RUNNING) {
            return;
        }

        boolean reveal = REVEAL_ROUNDS.contains(round);

        MrXMove move = strategy.choose(this);
        if (move == null) {
            finish(Result.DETECTIVES_WIN, "Мистеру Икс некуда идти");
            return;
        }

        applyMrXMove(move, reveal);
        if (checkDetectivesOnMrX()) {
            return;
        }

        // двойной ход: две остановки подряд, карта сгорает
        if (mrX.doubleCards() > 0 && random.nextDouble() < DOUBLE_MOVE_CHANCE) {
            MrXMove second = strategy.choose(this);
            if (second != null && mrX.useDoubleCard()) {
                applyMrXMove(second, false);
                if (checkDetectivesOnMrX()) {
                    return;
                }
            }
        }

        mrX.setVisible(reveal);
        phase = Phase.DETECTIVES;
        detectiveIndex = 0;
    }

    private void applyMrXMove(MrXMove move, boolean reveal) {
        if (move.black()) {
            mrX.useBlackTicket();
        } else {
            mrX.useTicket(move.transport());
        }
        mrX.setStation(move.destination());
        mrX.addEntry(new JournalEntry(round, move.destination(), move.transport(), reveal, move.black()));
    }

    private boolean checkDetectivesOnMrX() {
        for (Detective detective : detectives) {
            if (detective.getStation() == mrX.getStation()) {
                finish(Result.DETECTIVES_WIN, "Детективы поймали Мистера Икс!");
                return true;
            }
        }
        return false;
    }

    // ── конец раунда и партии ───────────────────────────────────────────────

    private void endRound() {
        if (result != Result.RUNNING) {
            return;
        }
        mrX.setVisible(false);

        if (round >= TOTAL_ROUNDS) {
            finish(Result.MRX_WIN, "Мистер Икс продержался 22 хода и победил");
            return;
        }
        if (allDetectivesWithoutTickets()) {
            finish(Result.MRX_WIN, "У детективов закончились билеты - победил Мистер Икс");
            return;
        }

        round++;
        phase = Phase.MRX;
        detectiveIndex = 0;
        resultText = "Мистер Икс делает ход";
    }

    private boolean allDetectivesWithoutTickets() {
        for (Detective detective : detectives) {
            if (detective.totalTickets() > 0) {
                return false;
            }
        }
        return true;
    }

    private void finish(Result newResult, String text) {
        this.result = newResult;
        this.resultText = text;
        this.phase = Phase.OVER;
        this.mrX.setVisible(true);
    }

    /** Расстояние до ближайшего детектива - для стратегии Мистера Икс. */
    public int nearestDetectiveDistance(Station station) {
        int best = Integer.MAX_VALUE;
        for (Detective detective : detectives) {
            best = Math.min(best, board.distance(detective.getStation(), station));
        }
        return best;
    }
}
