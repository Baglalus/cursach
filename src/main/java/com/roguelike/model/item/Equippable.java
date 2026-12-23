package com.roguelike.model.item;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Hero;

/**
 * Предмет, который герой может экипировать для повышения характеристик.
 */
public interface Equippable extends Item {
    void equip(Hero hero, GameContext context);
}
