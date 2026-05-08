package ch.hevs.focusForest.model;

import java.time.LocalDate;

/**
 * Represents a planted focus session.
 * A Plant stores the duration of the session, the planting date,
 * and the type of plant that was grown.
 */
public class Plant {
    private int duration;
    private LocalDate localDate;
    private PlantType type;

    /**
     * Creates a new Plant.
     *
     * @param duration duration of the focus session in minutes
     * @param type type of plant that was grown
     * @param localDate date when the plant was created
     */

    public Plant(int duration, PlantType type, LocalDate localDate) {
        this.type = type;
        this.localDate = localDate;
        this.duration = duration;
    }
    public PlantType getType() {
        return type;
    }
    public void setType(PlantType type) {
        this.type = type;
    }

    public int getDuration() {
        return duration;
    }
    public LocalDate getLocalDate() {
        return localDate;
    }
    public void setLocalDate(LocalDate localDate) {
        this.localDate = localDate;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }
}
