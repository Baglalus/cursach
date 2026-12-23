package com.roguelike.model.item;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;

/**
 * Расходуемый предмет (зелье, свиток магии и т.д.).
 */
public interface Consumable extends Item {
    boolean canUseInCombat();

    boolean canUseOutOfCombat();

    boolean requiresEnemyTarget();

    /**
     * Применяет предмет. Возвращает true, если предмет был успешно использован и должен быть удалён из инвентаря.
     */
    boolean use(GameContext context, Creature target);
}
