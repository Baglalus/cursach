package com.roguelike.model.world.lock;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.world.Door;

import java.util.List;

/**
 * Заклинившая или заколоченная дверь, которую можно выбить силой (проверка атаки героя).
 */
public class StrengthLock implements Lock {
    private final int requiredAttack;
    private boolean locked = true;

    public StrengthLock(int requiredAttack) {
        this.requiredAttack = requiredAttack;
    }

    public int getRequiredAttack() {
        return requiredAttack;
    }

    @Override
    public boolean isLocked() {
        return locked;
    }

    @Override
    public void unlock() {
        this.locked = false;
    }

    @Override
    public String getDescription() {
        return "заколочена (требуется атака >= " + requiredAttack + ")";
    }

    @Override
    public List<Action> getUnlockActions(Door door, GameContext context) {
        if (!locked) {
            return List.of();
        }
        String dir = door.getDirectionLabelFrom(context.getCurrentRoom());
        return List.of(Action.of("Выбить дверь силой (" + dir + ") — " + getDescription(), ctx -> {
            int heroAttack = ctx.getHero().getEffectiveAttack();
            if (heroAttack >= requiredAttack) {
                unlock();
                System.out.println("Мощным ударом плеча вы выбиваете заколоченную дверь! Путь свободен.");
            } else {
                ctx.getHero().receiveDamage(2);
                System.out.println("Дверь не поддаётся! Ваша атака (" + heroAttack + ") ниже требуемой ("
                        + requiredAttack + "). Вы ушибли плечо (-2 HP). Попробуйте найти оружие получше.");
            }
        }));
    }
}
