import java.util.List;
import java.util.Map;

/**
 * Простые проверки библиотеки RangeSet / RangeMap.
 *
 * Тесты не используют сторонних библиотек: каждый метод сам проверяет
 * ожидаемое условие, а в конце печатается итог. Если что-то не так,
 * программа завершается с кодом 1.
 *
 * Запуск: java -cp out-test RangeLibraryTest
 */
public class RangeLibraryTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testRangeBasics();
        testRangeIntersectionAndTouch();
        testSetAddMerges();
        testSetRemoveSplits();
        testSetClear();
        testMapPutAndGet();
        testMapRemoveSplits();

        System.out.println();
        System.out.println("Пройдено проверок: " + passed + ", провалено: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ── Range ────────────────────────────────────────────────────────────────

    private static void testRangeBasics() {
        System.out.println("Range: базовые операции");

        Range range = Range.of(3, 7);
        check("from = 3", range.from() == 3);
        check("to = 7", range.to() == 7);
        check("size = 5", range.size() == 5);
        check("contains(3) = true", range.contains(3));
        check("contains(7) = true", range.contains(7));
        check("contains(2) = false", !range.contains(2));
        check("contains(8) = false", !range.contains(8));

        check("Range.point(4) равен [4; 4]", Range.point(4).equals(Range.of(4, 4)));

        boolean thrown = false;
        try {
            Range.of(10, 5);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Range.of(10, 5) бросает IllegalArgumentException", thrown);
    }

    private static void testRangeIntersectionAndTouch() {
        System.out.println("Range: пересечение и примыкание");

        Range a = Range.of(1, 5);
        Range b = Range.of(4, 8);
        check("пересечение [1; 5] и [4; 8] = [4; 5]", Range.of(4, 5).equals(a.intersection(b)));
        check("[1; 5] и [4; 8] пересекаются", a.intersects(b));
        check("пересечение [1; 2] и [4; 5] = null",
                Range.of(1, 2).intersection(Range.of(4, 5)) == null);

        check("[1; 4] примыкает к [5; 7]", Range.of(1, 4).touches(Range.of(5, 7)));
        check("[1; 3] не примыкает к [5; 7]", !Range.of(1, 3).touches(Range.of(5, 7)));
        check("span [1; 4] и [5; 7] = [1; 7]", Range.of(1, 7).equals(Range.of(1, 4).span(Range.of(5, 7))));
    }

    // ── RangeSet ─────────────────────────────────────────────────────────────

    private static void testSetAddMerges() {
        System.out.println("RangeSet: добавление и слияние");

        RangeSet set = new TreeRangeSet();
        set.add(Range.of(1, 5));
        set.add(Range.of(10, 15));
        set.add(Range.of(4, 8));

        check("отрезки после add = [[1; 8], [10; 15]]",
                List.of(Range.of(1, 8), Range.of(10, 15)).equals(set.asRanges()));
        check("contains(6) = true", set.contains(6));
        check("contains(9) = false", !set.contains(9));
        check("rangeContaining(12) = [10; 15]",
                Range.of(10, 15).equals(set.rangeContaining(12)));
        check("rangeContaining(9) = null", set.rangeContaining(9) == null);
        check("span = [1; 15]", Range.of(1, 15).equals(set.span()));

        // примыкающие отрезки тоже сливаются
        RangeSet adjacent = new TreeRangeSet();
        adjacent.add(Range.of(1, 4));
        adjacent.add(Range.of(5, 7));
        check("примыкающие [1; 4] и [5; 7] дают [1; 7]",
                List.of(Range.of(1, 7)).equals(adjacent.asRanges()));
    }

    private static void testSetRemoveSplits() {
        System.out.println("RangeSet: удаление и распад отрезка");

        RangeSet set = new TreeRangeSet();
        set.add(Range.of(1, 5));
        set.add(Range.of(10, 15));

        set.remove(Range.of(5, 12));

        check("после remove [5; 12] осталось [[1; 4], [13; 15]]",
                List.of(Range.of(1, 4), Range.of(13, 15)).equals(set.asRanges()));
        check("contains(5) = false", !set.contains(5));
        check("contains(13) = true", set.contains(13));
        check("span = [1; 15]", Range.of(1, 15).equals(set.span()));
    }

    private static void testSetClear() {
        System.out.println("RangeSet: очистка");

        RangeSet set = new TreeRangeSet();
        set.add(Range.of(1, 10));
        set.clear();

        check("после clear() isEmpty = true", set.isEmpty());
        check("после clear() span = null", set.span() == null);
        check("после clear() asRanges пуст", set.asRanges().isEmpty());
    }

    // ── RangeMap ─────────────────────────────────────────────────────────────

    private static void testMapPutAndGet() {
        System.out.println("RangeMap: перекрытие значений и поиск");

        RangeMap<String> map = new TreeRangeMap<>();
        map.put(Range.of(1, 10), "дешёвый");
        map.put(Range.of(5, 15), "средний");

        Map<Range, String> ranges = map.asMapOfRanges();
        check("после перекрытия 2 отрезка", ranges.size() == 2);
        check("[1; 4] -> дешёвый", "дешёвый".equals(ranges.get(Range.of(1, 4))));
        check("[5; 15] -> средний", "средний".equals(ranges.get(Range.of(5, 15))));
        check("get(3) = дешёвый", "дешёвый".equals(map.get(3)));
        check("get(7) = средний", "средний".equals(map.get(7)));
        check("get(20) = null", map.get(20) == null);
        check("span = [1; 15]", Range.of(1, 15).equals(map.span()));
    }

    private static void testMapRemoveSplits() {
        System.out.println("RangeMap: удаление части отрезка");

        RangeMap<String> map = new TreeRangeMap<>();
        map.put(Range.of(1, 20), "значение");
        map.remove(Range.of(5, 10));

        Map<Range, String> ranges = map.asMapOfRanges();
        check("после remove осталось 2 отрезка", ranges.size() == 2);
        check("[1; 4] -> значение", "значение".equals(ranges.get(Range.of(1, 4))));
        check("[11; 20] -> значение", "значение".equals(ranges.get(Range.of(11, 20))));
        check("get(7) = null", map.get(7) == null);
        check("get(15) = значение", "значение".equals(map.get(15)));

        map.clear();
        check("после clear() isEmpty = true", map.isEmpty());
    }

    // ── проверка условия ─────────────────────────────────────────────────────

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
