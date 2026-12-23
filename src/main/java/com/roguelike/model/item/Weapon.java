package com.roguelike.model.item;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Hero;

public record Weapon(
        String name,
        int attackBonus,
        int minDamageBonus,
        int maxDamageBonus
) implements Equippable {
    public Weapon {
        if (maxDamageBonus < minDamageBonus) {
            throw new IllegalArgumentException("maxDamageBonus cannot be less than minDamageBonus");
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Оружие (атака +%d, урон +%d..+%d)".formatted(attackBonus, minDamageBonus, maxDamageBonus);
    }

    @Override
    public void equip(Hero hero, GameContext context) {
        hero.equipWeapon(this);
        System.out.println("Вы экипировали оружие: " + name + " (" + getDescription() + ").");
    }
}
