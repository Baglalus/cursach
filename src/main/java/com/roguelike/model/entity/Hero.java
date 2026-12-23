package com.roguelike.model.entity;

import com.roguelike.model.item.ArmorItem;
import com.roguelike.model.item.Item;
import com.roguelike.model.item.KeyItem;
import com.roguelike.model.item.Weapon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Герой под управлением игрока: обладает характеристиками, инвентарём и экипировкой.
 */
public class Hero extends Creature {
    private final List<Item> inventory = new ArrayList<>();
    private Weapon equippedWeapon;
    private ArmorItem equippedArmor;

    public Hero(String name, Stats stats) {
        super(name, stats);
    }

    public static Hero createDefault(String name) {
        return new Hero(name, new Stats(60, 30, 8, 6, 6, 10, 2));
    }

    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public void addItem(Item item) {
        inventory.add(item);
    }

    public boolean removeItem(Item item) {
        return inventory.remove(item);
    }

    public Optional<KeyItem> findKey(String keyId) {
        return inventory.stream()
                .filter(KeyItem.class::isInstance)
                .map(KeyItem.class::cast)
                .filter(key -> key.keyId().equals(keyId))
                .findFirst();
    }

    public Optional<Weapon> getEquippedWeapon() {
        return Optional.ofNullable(equippedWeapon);
    }

    public Optional<ArmorItem> getEquippedArmor() {
        return Optional.ofNullable(equippedArmor);
    }

    public void equipWeapon(Weapon weapon) {
        if (equippedWeapon != null) {
            inventory.add(equippedWeapon);
        }
        inventory.remove(weapon);
        equippedWeapon = weapon;
    }

    public void equipArmor(ArmorItem armor) {
        if (equippedArmor != null) {
            inventory.add(equippedArmor);
        }
        inventory.remove(armor);
        equippedArmor = armor;
    }

    @Override
    public int getEffectiveAttack() {
        return stats.getAttack() + getEquippedWeapon().map(Weapon::attackBonus).orElse(0);
    }

    @Override
    public int getEffectiveDefense() {
        return stats.getDefense() + getEquippedArmor().map(ArmorItem::defenseBonus).orElse(0);
    }

    @Override
    public int getEffectiveMinDamage() {
        return stats.getMinDamage() + getEquippedWeapon().map(Weapon::minDamageBonus).orElse(0);
    }

    @Override
    public int getEffectiveMaxDamage() {
        return stats.getMaxDamage() + getEquippedWeapon().map(Weapon::maxDamageBonus).orElse(0);
    }

    @Override
    public int getEffectiveArmor() {
        return stats.getArmor() + getEquippedArmor().map(ArmorItem::armorBonus).orElse(0);
    }

    public String getStatusSummary() {
        return """
                === %s ===
                Здоровье (HP): %d / %d
                Мана (MP):     %d / %d
                Атака:         %d
                Защита:        %d
                Урон:          %d - %d
                Броня:         %d
                Оружие:        %s
                Броня (вещь):  %s""".formatted(
                getName(),
                stats.getHp(), stats.getMaxHp(),
                stats.getMp(), stats.getMaxMp(),
                getEffectiveAttack(),
                getEffectiveDefense(),
                getEffectiveMinDamage(), getEffectiveMaxDamage(),
                getEffectiveArmor(),
                getEquippedWeapon().map(Weapon::getName).orElse("нет"),
                getEquippedArmor().map(ArmorItem::getName).orElse("нет")
        );
    }
}
