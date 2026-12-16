import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Реализация RangeSet на обычном ArrayList.
 *
 * Список всегда отсортирован по началу отрезка, а сами отрезки
 * не пересекаются и не примыкают друг к другу. Такое состояние
 * поддерживается в методах add() и remove().
 */
public class TreeRangeSet implements RangeSet {

    private final List<Range> ranges = new ArrayList<>();

    @Override
    public void add(Range range) {
        Range merged = range;
        List<Range> result = new ArrayList<>();

        // Всё, что пересекается с новым отрезком или примыкает к нему,
        // превращается в один общий отрезок.
        for (Range current : ranges) {
            if (current.touches(merged)) {
                merged = merged.span(current);
            } else {
                result.add(current);
            }
        }
        result.add(merged);

        // Range реализует Comparable, поэтому сортировка без компаратора.
        Collections.sort(result);

        ranges.clear();
        ranges.addAll(result);
    }

    @Override
    public void remove(Range range) {
        List<Range> result = new ArrayList<>();

        for (Range current : ranges) {
            if (!current.intersects(range)) {
                result.add(current);
                continue;
            }

            // Пересечение вырезаем: от текущего отрезка могут остаться
            // левый и правый "огрызки".
            Range common = current.intersection(range);
            if (current.from() < common.from()) {
                result.add(Range.of(current.from(), common.from() - 1));
            }
            if (common.to() < current.to()) {
                result.add(Range.of(common.to() + 1, current.to()));
            }
        }

        ranges.clear();
        ranges.addAll(result);
    }

    @Override
    public boolean contains(int value) {
        return rangeContaining(value) != null;
    }

    @Override
    public Range rangeContaining(int value) {
        for (Range range : ranges) {
            if (range.contains(value)) {
                return range;
            }
        }
        return null;
    }

    @Override
    public List<Range> asRanges() {
        return Collections.unmodifiableList(new ArrayList<>(ranges));
    }

    @Override
    public Range span() {
        if (ranges.isEmpty()) {
            return null;
        }
        return Range.of(ranges.get(0).from(), ranges.get(ranges.size() - 1).to());
    }

    @Override
    public boolean isEmpty() {
        return ranges.isEmpty();
    }

    @Override
    public void clear() {
        ranges.clear();
    }

    @Override
    public String toString() {
        return asRanges().toString();
    }
}
