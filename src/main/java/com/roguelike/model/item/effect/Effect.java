package com.roguelike.model.item.effect;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;

/**
 * Паттерн Strategy: полиморфный эффект зелья, свитка магии или объекта окружения.
 */
public interface Effect {
    String getDescription();

    boolean requiresEnemyTarget();

    void apply(GameContext context, Creature target);
}
