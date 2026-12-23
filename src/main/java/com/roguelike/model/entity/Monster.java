package com.roguelike.model.entity;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.core.Interactable;
import com.roguelike.state.CombatState;

import java.util.List;

/**
 * Базовый класс монстра. Реализует Interactable, поэтому в комнате
 * автоматически появляется в общем списке доступных действий.
 * Подклассы (например, DarkMage) могут переопределять performTurn() для особого поведения в бою.
 */
public class Monster extends Creature implements Interactable {
    private final String description;

    public Monster(String name, String description, Stats stats) {
        super(name, stats);
        this.description = description;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public boolean isActive() {
        return isAlive();
    }

    @Override
    public List<Action> getActions(GameContext context) {
        if (!isAlive()) {
            return List.of();
        }
        String label = "Сразиться с: " + getName() + " (HP: " + stats.getHp() + "/" + stats.getMaxHp() + ")";
        return List.of(Action.of(label, ctx -> {
            System.out.println("Вы вступаете в бой с " + getName() + "!");
            ctx.setState(new CombatState(this));
        }));
    }

    /**
     * Полиморфный ход монстра в бою.
     */
    public void performTurn(GameContext context, Hero target) {
        AttackResult result = attack(target, context.getRandom());
        switch (result) {
            case AttackResult.Hit(int damage) -> System.out.println(
                    getName() + " атакует вас и наносит " + damage + " урона! "
                            + "(Ваше HP: " + target.getStats().getHp() + "/" + target.getStats().getMaxHp() + ")");
            case AttackResult.Missed() -> System.out.println(getName() + " промахивается по вам!");
        }
    }
}
