package com.canteenx.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic repository implementation demonstrating Java Generics,
 * Functional Interfaces (Predicate, Function, Consumer, Comparator),
 * and Stream API.
 *
 * @param <T> the type of entity managed by this repository
 */
public class GenericRepository<T> {

    private final List<T> items = new ArrayList<>();

    public GenericRepository() {
    }

    public GenericRepository(List<T> initialItems) {
        if (initialItems != null) {
            this.items.addAll(initialItems);
        }
    }

    /**
     * Adds an item to the repository.
     */
    public void add(T item) {
        if (item != null) {
            items.add(item);
        }
    }

    /**
     * Adds all items from a list.
     */
    public void addAll(List<T> itemList) {
        if (itemList != null) {
            items.addAll(itemList);
        }
    }

    /**
     * Returns a copy of all items in the repository.
     */
    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    /**
     * Finds the first item matching the given predicate.
     */
    public Optional<T> findFirst(Predicate<T> predicate) {
        return items.stream()
                .filter(predicate)
                .findFirst();
    }

    /**
     * Filters items matching the given predicate.
     */
    public List<T> filter(Predicate<T> predicate) {
        return items.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    /**
     * Transforms items using the provided mapper function.
     */
    public <R> List<R> map(Function<T, R> mapper) {
        return items.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }

    /**
     * Sorts items using the provided comparator.
     */
    public List<T> sort(Comparator<T> comparator) {
        return items.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Executes an action for each item.
     */
    public void forEach(Consumer<T> action) {
        items.forEach(action);
    }

    /**
     * Returns the total count of items.
     */
    public int count() {
        return items.size();
    }

    /**
     * Checks if any item satisfies the given predicate.
     */
    public boolean exists(Predicate<T> predicate) {
        return items.stream().anyMatch(predicate);
    }

    /**
     * Clears all items from the repository.
     */
    public void clear() {
        items.clear();
    }
}
