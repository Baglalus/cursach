package com.roguelike.model.item;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;
import com.roguelike.model.item.effect.Effect;

/**
 * Свиток магии: применяет полиморфный Effect, может требовать ману (MP).
 */
public record MagicScroll(String name, int manaCost, Effect effect) implements Consumable {
    public MagicScroll {
        if (manaCost < 0) {
            throw new IllegalArgumentException("manaCost cannot be negative");
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Свиток магии (MP: %d): %s".formatted(manaCost, effect.getDescription());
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
        if (!context.getHero().getStats().spendMana(manaCost)) {
            System.out.println("Недостаточно маны для чтения свитка «" + name + "»! "
                    + "Нужно " + manaCost + " MP, у вас " + context.getHero().getStats().getMp() + " MP.");
            return false;
        }
        System.out.println("Вы зачитываете свиток «" + name + "», и пергамент вспыхивает магическим пламенем!");
        effect.apply(context, target);
        return true;
    }
}
