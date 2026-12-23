package com.roguelike.model.item.effect;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;

public record RestoreManaEffect(int amount) implements Effect {
    public RestoreManaEffect {
        if (amount <= 0) {
            throw new IllegalArgumentException("Mana amount must be positive");
        }
    }

    @Override
    public String getDescription() {
        return "восстанавливает " + amount + " MP";
    }

    @Override
    public boolean requiresEnemyTarget() {
        return false;
    }

    @Override
    public void apply(GameContext context, Creature target) {
        int before = target.getStats().getMp();
        target.getStats().restoreMana(amount);
        int restored = target.getStats().getMp() - before;
        System.out.println(target.getName() + " восстанавливает " + restored + " MP. "
                + "(MP: " + target.getStats().getMp() + "/" + target.getStats().getMaxMp() + ")");
    }
}
