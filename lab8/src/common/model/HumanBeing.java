package common.model;

import common.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDate;

public record HumanBeing(Integer id, String name, Coordinates coordinates, LocalDate creationDate, Boolean realHero, Boolean hasToothpick, double impactSpeed, String soundtrackName, Integer minutesOfWaiting, Mood mood, Car car, String owner) implements Comparable<HumanBeing>, Serializable {
    private static final long serialVersionUID = 1L;

    public HumanBeing {
        if (id == null) {
            throw new ValidationException("id cannot be null");
        } else if (name != null && !name.isBlank()) {
            if (coordinates == null) {
                throw new ValidationException("coordinates cannot be null");
            } else if (creationDate == null) {
                throw new ValidationException("creationDate cannot be null");
            } else if (realHero == null) {
                throw new ValidationException("realHero cannot be null");
            } else if (impactSpeed <= (double)-64.0F) {
                throw new ValidationException("impactSpeed must be > -64");
            } else if (soundtrackName == null) {
                throw new ValidationException("soundtrackName cannot be null");
            } else if (mood == null) {
                throw new ValidationException("mood cannot be null");
            }
        } else {
            throw new ValidationException("name cannot be empty");
        }
    }

    public int compareTo(HumanBeing other) {
        int cmp = Double.compare(this.impactSpeed, other.impactSpeed);
        return cmp != 0 ? cmp : this.id.compareTo(other.id);
    }

    public String toString() {
        Integer var10000 = this.id;
        return "HumanBeing{id=" + var10000 + ", name='" + this.name + "', owner='" + this.owner + "', coordinates=" + String.valueOf(this.coordinates) + ", creationDate=" + String.valueOf(this.creationDate) + ", realHero=" + this.realHero + ", impactSpeed=" + this.impactSpeed + ", mood=" + String.valueOf(this.mood) + "}";
    }
}
