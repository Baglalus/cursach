package com.roguelike.model.item;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Hero;

public record ArmorItem(
        String name,
        int defenseBonus,
        int armorBonus
) implements Equippable {
    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Броня (защита +%d, броня +%d)".formatted(defenseBonus, armorBonus);
    }

    @Override
    public void equip(Hero hero, GameContext context) {
        hero.equipArmor(this);
        System.out.println("Вы надели броню: " + name + " (" + getDescription() + ").");
    }
}
