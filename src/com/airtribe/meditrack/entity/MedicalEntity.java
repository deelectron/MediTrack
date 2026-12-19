package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base of every domain object: common id, creation time, equality and display contract.
 */
public abstract class MedicalEntity {

    private final int id;
    private final LocalDateTime createdAt;

    protected MedicalEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }

    /** Returns the id. */
    public int getId() {
        return id;
    }

    /** Returns the created at. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** One-line human readable description; each subclass decides what to show. */
    public abstract String getDisplayInfo();

    /** Two entities are equal when they are of the same class and have the same id. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((MedicalEntity) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}
