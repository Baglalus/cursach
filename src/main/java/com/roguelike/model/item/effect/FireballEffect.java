package com.roguelike.model.item.effect;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;

public record FireballEffect(int damage) implements Effect {
    public FireballEffect {
        if (damage <= 0) {
            throw new IllegalArgumentException("Fireball damage must be positive");
        }
    }

    @Override
    public String getDescription() {
        return "наносит " + damage + " урона огнём (игнорирует броню)";
    }

    @Override
    public boolean requiresEnemyTarget() {
        return true;
    }

    @Override
    public void apply(GameContext context, Creature target) {
        target.receiveDamage(damage);
        System.out.println("Огненный шар обрушивается на " + target.getName()
                + " и наносит " + damage + " магического урона! "
                + "(HP цели: " + target.getStats().getHp() + "/" + target.getStats().getMaxHp() + ")");
    }
}
