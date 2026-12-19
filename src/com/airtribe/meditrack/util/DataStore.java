package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic in-memory store. A HashMap (LinkedHashMap, to keep insertion order) gives O(1) lookup by id,
 * and getAll() hands out an ArrayList snapshot so callers cannot modify the store's internals.
 *
 * @param <T> any domain entity (has an id)
 */
public class DataStore<T extends MedicalEntity> implements Iterable<T> {

    private final Map<Integer, T> items = new LinkedHashMap<>();

    public synchronized void add(T item) throws InvalidDataException {
        Validator.requireNonNull(item, "Item");
        if (items.containsKey(item.getId())) {
            throw new InvalidDataException("Duplicate id: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public synchronized Optional<T> get(int id) {
        return Optional.ofNullable(items.get(id));
    }

    public synchronized boolean contains(int id) {
        return items.containsKey(id);
    }

    /** @return true if something was removed */
    public synchronized boolean remove(int id) {
        return items.remove(id) != null;
    }

    /** Returns the all. */
    public synchronized List<T> getAll() {
        return new ArrayList<>(items.values());
    }

    public synchronized List<T> find(Predicate<? super T> filter) {
        List<T> result = new ArrayList<>();
        for (T item : items.values()) {
            if (filter.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public synchronized int size() {
        return items.size();
    }

    public synchronized void clear() {
        items.clear();
    }

    /**
     * Iterates over a snapshot, so the store may be modified (or read by the reminder thread) while a for-each
     * loop is running without causing a ConcurrentModificationException.
     */
    @Override
    public Iterator<T> iterator() {
        return getAll().iterator();
    }
}
