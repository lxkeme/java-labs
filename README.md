# Java labs

Две учебные работы по Java: библиотека отрезков и настольная игра.

## RangeLibrary — RangeSet и RangeMap

Библиотека целочисленных множеств и отображений, которые хранятся отрезками.

```java
RangeSet numbers = new TreeRangeSet();
numbers.add(Range.of(1, 5));
numbers.add(Range.of(4, 8));   // сольётся в [1; 8]
numbers.remove(Range.of(5, 6)); // распадётся на [1; 4] и [7; 8]
```

* интерфейсы `RangeSet`, `RangeMap` и реализации `TreeRangeSet`, `TreeRangeMap`;
* неизменяемый `Range` с `Comparable`, `equals`, `hashCode`;
* консольная демонстрация в `Main`.

Запуск:

```bat
cd RangeLibrary
run.bat
```

Тесты:

```bat
cd RangeLibrary
run-tests.bat
```

## ScotlandYard — Преступник и детективы

Настольная игра (Scotland Yard) на Swing: Мистер Икс скрывается, детективы ловят.

* поле из 40 остановок, связи такси / автобус / метро / паром;
* журнал ходов, раскрытие на ходах 3, 8, 13, 18;
* чёрные билеты, двойной ход, поимка, победа по 22 ходам;
* архитектура MVC: `model` не зависит от Swing.

![Игра](ScotlandYard/docs/preview.png)

Запуск:

```bat
cd ScotlandYard
run.bat
```

Тесты:

```bat
cd ScotlandYard
run-tests.bat
```

## Требования

* JDK 17 или новее;
* сторонних библиотек нет — только стандартная Java (Swing и Java2D).

## Тесты

В каждом проекте есть консольные проверки без внешних библиотек: после запуска
печатается список `ok`/`FAIL` и итог. При ошибке код выхода 1.

* `RangeLibrary/test/RangeLibraryTest.java` — 42 проверки (`Range`, `RangeSet`, `RangeMap`);
* `ScotlandYard/test/scotlandyard/ScotlandYardTest.java` — 35 проверок правил игры.

## Расширяемость

* В `RangeLibrary` можно добавить новую реализацию `RangeSet` или `RangeMap` —
  остальной код работает с ними через интерфейсы.
* В `ScotlandYard` стратегия Мистера Икс вынесена в интерфейс `MrXStrategy`
  и передаётся в движок снаружи; карта передаётся в окно как объект `Board`.
  Подробнее — в README проектов.

## Структура

```
java-labs/
├── RangeLibrary/
│   ├── src/           исходники
│   ├── test/          тесты
│   ├── README.md
│   ├── run.bat
│   └── run-tests.bat
└── ScotlandYard/
    ├── src/scotlandyard/
    ├── test/scotlandyard/
    ├── docs/          скриншот
    ├── README.md
    ├── run.bat
    └── run-tests.bat
```
