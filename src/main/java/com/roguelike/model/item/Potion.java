package com.roguelike.model.item;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;
import com.roguelike.model.item.effect.Effect;

public record Potion(String name, Effect effect) implements Consumable {
    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Зелье: " + effect.getDescription();
    }

    @Override
    public boolean canUseInCombat() {
        return true;
    }

    @Override
    public boolean canUseOutOfCombat() {
        return !effect.requiresEnemyTarget();
    }

    @Override
    public boolean requiresEnemyTarget() {
        return effect.requiresEnemyTarget();
    }

    @Override
    public boolean use(GameContext context, Creature target) {
        System.out.println("Вы выпиваете " + name + ".");
        effect.apply(context, target);
        return true;
    }
}
