package com.roguelike.model.item.effect;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;

public record BuffAttackEffect(int attackBonus, int damageBonus) implements Effect {
    @Override
    public String getDescription() {
        return "повышает атаку на +" + attackBonus + " и урон на +" + damageBonus;
    }

    @Override
    public boolean requiresEnemyTarget() {
        return false;
    }

    @Override
    public void apply(GameContext context, Creature target) {
        target.getStats().increaseAttack(attackBonus);
        target.getStats().increaseDamage(damageBonus);
        System.out.println("Сила " + target.getName() + " возрастает! Атака +"
                + attackBonus + ", урон +" + damageBonus + ".");
    }
}
