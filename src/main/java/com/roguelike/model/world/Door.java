package com.roguelike.model.world;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.core.Interactable;
import com.roguelike.model.world.lock.Lock;

import java.util.List;
import java.util.Optional;

/**
 * Дверь, соединяющая две комнаты. Реализует Interactable и делегирует
 * логику открытия полиморфному замку Lock (если он установлен).
 */
public class Door implements Interactable {
    private final String name;
    private final Room roomA;
    private final Room roomB;
    private final Direction directionFromA;
    private Lock lock;

    public Door(
            String name,
            Room roomA,
            Room roomB,
            Direction directionFromA,
            Lock lock
    ) {
        this.name = name;
        this.roomA = roomA;
        this.roomB = roomB;
        this.directionFromA = directionFromA;
        this.lock = lock;
    }

    public Room getRoomA() {
        return roomA;
    }

    public Room getRoomB() {
        return roomB;
    }

    public Direction getDirectionFromA() {
        return directionFromA;
    }

    public Optional<Lock> getLock() {
        return Optional.ofNullable(lock);
    }

    public void setLock(Lock lock) {
        this.lock = lock;
    }

    public boolean isLocked() {
        return lock != null && lock.isLocked();
    }

    public Room getOtherRoom(Room current) {
        if (current == roomA) {
            return roomB;
        }
        if (current == roomB) {
            return roomA;
        }
        throw new IllegalArgumentException("Комната не связана с этой дверью");
    }

    public Direction getDirectionFrom(Room current) {
        if (current == roomA) {
            return directionFromA;
        }
        if (current == roomB) {
            return directionFromA.opposite();
        }
        throw new IllegalArgumentException("Комната не связана с этой дверью");
    }

    public String getDirectionLabelFrom(Room current) {
        return getDirectionFrom(current).getLabel();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        if (isLocked()) {
            return name + " (" + lock.getDescription() + ")";
        }
        return name + " (открыта)";
    }

    @Override
    public List<Action> getActions(GameContext context) {
        if (isLocked()) {
            return lock.getUnlockActions(this, context);
        }

        Room current = context.getCurrentRoom();

        Room target = getOtherRoom(current);
        String dir = getDirectionLabelFrom(current);
        String targetHint = target.isVisited() ? target.getName() : "неизвестная комната";
        return List.of(Action.of(
                "Пройти в " + name + " (" + dir + " -> " + targetHint + ")",
                ctx -> ctx.moveToRoom(target)
        ));
    }
}
