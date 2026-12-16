/**
 * Замкнутый целочисленный отрезок [from; to], например [3; 7].
 *
 * Класс неизменяемый: все поля final, меняются только через создание
 * нового объекта (Range.of(...)). Такой объект безопасно использовать
 * в коллекциях и как ключ в Map.
 */
public final class Range implements Comparable<Range> {

    private final int from;
    private final int to;

    private Range(int from, int to) {
        this.from = from;
        this.to = to;
    }

    /** Создаёт отрезок [from; to]. */
    public static Range of(int from, int to) {
        if (from > to) {
            throw new IllegalArgumentException("Начало больше конца: " + from + " > " + to);
        }
        return new Range(from, to);
    }

    /** Отрезок из одной точки: [value; value]. */
    public static Range point(int value) {
        return new Range(value, value);
    }

    public int from() {
        return from;
    }

    public int to() {
        return to;
    }

    /** Сколько целых чисел входит в отрезок. */
    public int size() {
        return to - from + 1;
    }

    public boolean contains(int value) {
        return from <= value && value <= to;
    }

    /** Пересекаются ли отрезки хотя бы одним числом. */
    public boolean intersects(Range other) {
        return from <= other.to && other.from <= to;
    }

    /**
     * Пересечение отрезков или null, если общего числа нет.
     * null выбран вместо исключения: "нет пересечения" - это нормальная
     * ситуация, а не ошибка.
     */
    public Range intersection(Range other) {
        int newFrom = Math.max(from, other.from);
        int newTo = Math.min(to, other.to);
        if (newFrom > newTo) {
            return null;
        }
        return new Range(newFrom, newTo);
    }

    /**
     * true, если отрезки пересекаются или примыкают вплотную:
     * [1; 4] и [5; 7] для целых чисел дают непрерывный [1; 7].
     */
    public boolean touches(Range other) {
        return (long) from <= (long) other.to + 1 && (long) other.from <= (long) to + 1;
    }

    /** Минимальный отрезок, содержащий оба исходных. */
    public Range span(Range other) {
        return new Range(Math.min(from, other.from), Math.max(to, other.to));
    }

    @Override
    public int compareTo(Range other) {
        if (from != other.from) {
            return Integer.compare(from, other.from);
        }
        return Integer.compare(to, other.to);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Range)) {
            return false;
        }
        Range other = (Range) o;
        return from == other.from && to == other.to;
    }

    @Override
    public int hashCode() {
        return 31 * from + to;
    }

    @Override
    public String toString() {
        return "[" + from + "; " + to + "]";
    }
}
