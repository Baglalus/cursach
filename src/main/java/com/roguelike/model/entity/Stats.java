package com.roguelike.model.entity;

/**
 * Набор боевых характеристик существа: здоровье, мана, атака, защита, урон, броня.
 */
public class Stats {
    private int hp;
    private int maxHp;
    private int mp;
    private int maxMp;
    private int attack;
    private int defense;
    private int minDamage;
    private int maxDamage;
    private int armor;

    public Stats(int maxHp, int maxMp, int attack, int defense, int minDamage, int maxDamage, int armor) {
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
        this.maxMp = Math.max(0, maxMp);
        this.mp = this.maxMp;
        this.attack = attack;
        this.defense = defense;
        this.minDamage = Math.max(1, minDamage);
        this.maxDamage = Math.max(this.minDamage, maxDamage);
        this.armor = Math.max(0, armor);
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getMp() {
        return mp;
    }

    public int getMaxMp() {
        return maxMp;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getMinDamage() {
        return minDamage;
    }

    public int getMaxDamage() {
        return maxDamage;
    }

    public int getArmor() {
        return armor;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(hp, maxHp));
    }

    public void setMp(int mp) {
        this.mp = Math.max(0, Math.min(mp, maxMp));
    }

    public void heal(int amount) {
        if (amount > 0) {
            setHp(hp + amount);
        }
    }

    public void restoreMana(int amount) {
        if (amount > 0) {
            setMp(mp + amount);
        }
    }

    public boolean spendMana(int cost) {
        if (mp < cost) {
            return false;
        }
        mp -= cost;
        return true;
    }

    public void takeDamage(int rawDamage) {
        if (rawDamage > 0) {
            setHp(hp - rawDamage);
        }
    }

    public void increaseAttack(int delta) {
        this.attack += delta;
    }

    public void increaseDamage(int delta) {
        this.minDamage = Math.max(1, this.minDamage + delta);
        this.maxDamage = Math.max(this.minDamage, this.maxDamage + delta);
    }

    public void increaseDefense(int delta) {
        this.defense += delta;
    }

    public void increaseArmor(int delta) {
        this.armor = Math.max(0, this.armor + delta);
    }
}
