package scotlandyard.model;

import java.util.List;
import java.util.Random;

/**
 * Стратегия Мистера Икс: выбирает ход, который уводит его подальше
 * от ближайшего детектива.
 *
 * Отдельный класс, а не метод в движке: стратегию можно заменить,
 * не трогая правила игры (принцип открытости-закрытости).
 */
public class MrXBrain implements MrXStrategy {

    private final Random random;

    public MrXBrain(Random random) {
        this.random = random;
    }

    @Override
    public MrXMove choose(GameEngine engine) {
        List<MrXMove> moves = engine.legalMrXMoves();
        if (moves.isEmpty()) {
            return null;
        }

        MrXMove best = null;
        double bestScore = -1;

        for (MrXMove move : moves) {
            int distance = engine.nearestDetectiveDistance(move.destination());
            if (distance == Integer.MAX_VALUE) {
                distance = 100;
            }

            // немного случайности, чтобы игра не была предсказуемой,
            // и небольшой бонус за обычный билет - чёрные надо беречь
            double score = distance + random.nextDouble();
            if (!move.black()) {
                score += 0.3;
            }

            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }
}
