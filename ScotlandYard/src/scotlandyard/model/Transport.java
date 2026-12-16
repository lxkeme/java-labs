package scotlandyard.model;

/** Виды транспорта на поле. */
public enum Transport {

    TAXI("Такси"),
    BUS("Автобус"),
    UNDERGROUND("Метро"),
    FERRY("Паром");

    private final String title;

    Transport(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
