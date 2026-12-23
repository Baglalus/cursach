package com.roguelike.model.world;

import com.roguelike.core.Interactable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Комната лабиринта: хранит описание и полиморфный список Interactable-объектов
 * (монстры, предметы, объекты окружения, портал, двери).
 */
public class Room {
    private final int id;
    private final String name;
    private final String description;
    private final List<Interactable> interactables = new ArrayList<>();
    private final List<Door> doors = new ArrayList<>();
    private boolean visited = false;

    public Room(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isVisited() {
        return visited;
    }

    public void markVisited() {
        this.visited = true;
    }

    public void addInteractable(Interactable interactable) {
        interactables.add(interactable);
    }

    public void addDoor(Door door) {
        if (!doors.contains(door)) {
            doors.add(door);
            interactables.add(door);
        }
    }

    public List<Door> getDoors() {
        return Collections.unmodifiableList(doors);
    }

    public List<Interactable> getInteractables() {
        return Collections.unmodifiableList(interactables);
    }

    public List<Interactable> getActiveInteractables() {
        return interactables.stream()
                .filter(Interactable::isActive)
                .toList();
    }

    public boolean hasDoorInDirection(Direction direction) {
        return doors.stream().anyMatch(d -> d.getDirectionFrom(this) == direction);
    }
}
