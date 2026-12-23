package com.roguelike.model.item.effect;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;

public record HealEffect(int amount) implements Effect {
    public HealEffect {
        if (amount <= 0) {
            throw new IllegalArgumentException("Heal amount must be positive");
        }
    }

    @Override
    public String getDescription() {
        return "восстанавливает " + amount + " HP";
    }

    @Override
    public boolean requiresEnemyTarget() {
        return false;
    }

    @Override
    public void apply(GameContext context, Creature target) {
        int before = target.getStats().getHp();
        target.getStats().heal(amount);
        int restored = target.getStats().getHp() - before;
        System.out.println(target.getName() + " восстанавливает " + restored + " HP. "
                + "(HP: " + target.getStats().getHp() + "/" + target.getStats().getMaxHp() + ")");
    }
}
