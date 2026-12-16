import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Реализация RangeMap на ArrayList пар "отрезок -> значение".
 *
 * Пары лежат по возрастанию начала отрезка. put() сначала вырезает
 * старые значения на новом отрезке, потом вставляет новую пару
 * на нужное место.
 */
public class TreeRangeMap<V> implements RangeMap<V> {

    /** Одна пара: отрезок и значение на нём. */
    private static class RangeEntry<V> {

        private final Range range;
        private final V value;

        RangeEntry(Range range, V value) {
            this.range = range;
            this.value = value;
        }

        Range getRange() {
            return range;
        }

        V getValue() {
            return value;
        }
    }

    private final List<RangeEntry<V>> entries = new ArrayList<>();

    @Override
    public void put(Range range, V value) {
        // Старое покрытие на этом отрезке больше не нужно.
        remove(range);

        // Вставляем на нужное место, чтобы список остался отсортированным.
        int index = 0;
        while (index < entries.size() && entries.get(index).getRange().from() < range.from()) {
            index++;
        }
        entries.add(index, new RangeEntry<>(range, value));
    }

    @Override
    public V get(int key) {
        for (RangeEntry<V> entry : entries) {
            if (entry.getRange().contains(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    @Override
    public void remove(Range range) {
        List<RangeEntry<V>> result = new ArrayList<>();

        for (RangeEntry<V> entry : entries) {
            Range current = entry.getRange();
            if (!current.intersects(range)) {
                result.add(entry);
                continue;
            }

            Range common = current.intersection(range);

            // Левая часть отрезка остаётся со старым значением.
            if (current.from() < common.from()) {
                result.add(new RangeEntry<>(Range.of(current.from(), common.from() - 1), entry.getValue()));
            }
            // И правая часть тоже.
            if (common.to() < current.to()) {
                result.add(new RangeEntry<>(Range.of(common.to() + 1, current.to()), entry.getValue()));
            }
        }

        entries.clear();
        entries.addAll(result);
    }

    @Override
    public Map<Range, V> asMapOfRanges() {
        Map<Range, V> map = new LinkedHashMap<>();
        for (RangeEntry<V> entry : entries) {
            map.put(entry.getRange(), entry.getValue());
        }
        return map;
    }

    @Override
    public Range span() {
        if (entries.isEmpty()) {
            return null;
        }
        Range first = entries.get(0).getRange();
        Range last = entries.get(entries.size() - 1).getRange();
        return Range.of(first.from(), last.to());
    }

    @Override
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    @Override
    public void clear() {
        entries.clear();
    }

    @Override
    public String toString() {
        return asMapOfRanges().toString();
    }
}
