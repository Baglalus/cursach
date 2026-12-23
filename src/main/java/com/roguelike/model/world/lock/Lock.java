package com.roguelike.model.world.lock;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.world.Door;

import java.util.List;

/**
 * Паттерн Strategy: полиморфный замок двери.
 * Дверь делегирует замку проверку состояния и список действий по его открытию.
 */
public interface Lock {
    boolean isLocked();

    void unlock();

    String getDescription();

    List<Action> getUnlockActions(Door door, GameContext context);
}
