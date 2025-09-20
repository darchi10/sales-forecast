package hr.java.salesforecast.model;

import java.util.Objects;

/**
 * Predstavlja nadklasu svim klasama i definira im ID
 */

public abstract class Entity {
    private Long id;

    protected Entity(Long id) {
        this.id = id;
    }

    protected Entity() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Entity entity = (Entity) o;
        return Objects.equals(id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
