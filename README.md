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

## Требования

* JDK 17 или новее;
* сторонних библиотек нет — только стандартная Java (Swing и Java2D).

## Структура

```
java-labs/
├── RangeLibrary/
│   ├── src/           исходники
│   ├── README.md
│   └── run.bat
└── ScotlandYard/
    ├── src/scotlandyard/
    ├── docs/          скриншот
    ├── README.md
    └── run.bat
```
