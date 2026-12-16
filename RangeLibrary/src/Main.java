import java.util.Map;

/**
 * Консольная демонстрация библиотеки RangeSet / RangeMap.
 *
 * Показывает: добавление отрезков и их объединение, удаление
 * (когда один отрезок распадается на два), поиск значения,
 * span() и очистку.
 */
public class Main {

    public static void main(String[] args) {
        demoRangeSet();
        System.out.println();
        demoRangeMap();
    }

    private static void demoRangeSet() {
        System.out.println("=== RangeSet: множество чисел, заданное отрезками ===");

        // Переменная типа интерфейса - пример полиморфизма:
        // вместо TreeRangeSet можно подставить любую другую реализацию.
        RangeSet numbers = new TreeRangeSet();

        numbers.add(Range.of(1, 5));
        numbers.add(Range.of(10, 15));
        showSet("добавили [1; 5] и [10; 15]", numbers);

        numbers.add(Range.of(4, 8));
        showSet("добавили [4; 8], он пересекается с [1; 5]", numbers);

        System.out.println("  contains(3)          = " + numbers.contains(3));
        System.out.println("  contains(9)          = " + numbers.contains(9));
        System.out.println("  rangeContaining(12)  = " + numbers.rangeContaining(12));
        System.out.println("  rangeContaining(9)   = " + numbers.rangeContaining(9));

        numbers.remove(Range.of(5, 12));
        showSet("удалили [5; 12]: первый отрезок распался на два", numbers);

        numbers.add(Range.of(5, 10));
        showSet("добавили [5; 10]: первая часть дырки закрылась", numbers);

        numbers.add(Range.of(11, 12));
        showSet("добавили [11; 12]: всё слилось в один отрезок", numbers);

        System.out.println("  span = " + numbers.span() + ", isEmpty = " + numbers.isEmpty());

        numbers.clear();
        showSet("после clear()", numbers);
    }

    private static void demoRangeMap() {
        System.out.println("=== RangeMap: значение для каждого числа из отрезка ===");

        RangeMap<String> prices = new TreeRangeMap<>();

        prices.put(Range.of(1, 10), "дешёвый");
        prices.put(Range.of(5, 15), "средний");
        showMap("положили [1; 10] = дешёвый, потом [5; 15] = средний", prices);

        System.out.println("  get(3)  = " + prices.get(3));
        System.out.println("  get(7)  = " + prices.get(7));
        System.out.println("  get(20) = " + prices.get(20));

        prices.put(Range.of(12, 20), "дорогой");
        showMap("положили [12; 20] = дорогой", prices);

        prices.remove(Range.of(2, 6));
        showMap("удалили [2; 6]", prices);

        System.out.println("  get(1) = " + prices.get(1) + ", get(5) = " + prices.get(5)
                + ", get(8) = " + prices.get(8));
        System.out.println("  span = " + prices.span() + ", isEmpty = " + prices.isEmpty());
    }

    /** Печатает состояние множества. */
    private static void showSet(String action, RangeSet set) {
        System.out.println(action);
        System.out.println("  отрезки: " + set.asRanges() + ", span = " + set.span());
    }

    /** Печатает состояние отображения. */
    private static void showMap(String action, RangeMap<String> map) {
        System.out.println(action);
        for (Map.Entry<Range, String> entry : map.asMapOfRanges().entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
        }
        System.out.println("  всего отрезков: " + map.asMapOfRanges().size());
    }
}
