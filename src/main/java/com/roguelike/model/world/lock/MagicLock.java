package com.roguelike.model.world.lock;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.world.Door;

import java.util.List;

/**
 * Магическая печать: снимается затратой маны (MP) героя.
 */
public class MagicLock implements Lock {
    private final int manaCost;
    private boolean locked = true;

    public MagicLock(int manaCost) {
        this.manaCost = Math.max(1, manaCost);
    }

    public int getManaCost() {
        return manaCost;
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
        return "магическая печать (нужно " + manaCost + " MP)";
    }

    @Override
    public List<Action> getUnlockActions(Door door, GameContext context) {
        if (!locked) {
            return List.of();
        }
        String dir = door.getDirectionLabelFrom(context.getCurrentRoom());
        return List.of(Action.of("Развеять магическую печать на двери (" + dir + ") — " + getDescription(), ctx -> {
            if (ctx.getHero().getStats().spendMana(manaCost)) {
                unlock();
                System.out.println("Вы направляете поток маны на руны. Магическая печать рассыпается искрами — дверь открыта!");
            } else {
                System.out.println("Недостаточно маны! Требуется " + manaCost + " MP, у вас "
                        + ctx.getHero().getStats().getMp() + " MP.");
            }
        }));
    }
}
