package scotlandyard.model;

import java.util.Map;

/** Детектив: фишка, которая всегда видна на поле. */
public class Detective extends Player {

    private final int colourIndex;

    public Detective(String name, int colourIndex, Map<Transport, Integer> tickets) {
        super(name, tickets);
        this.colourIndex = colourIndex;
    }

    @Override
    public boolean isMrX() {
        return false;
    }

    /** Номер цвета для отрисовки (0..3). */
    public int colourIndex() {
        return colourIndex;
    }
}
