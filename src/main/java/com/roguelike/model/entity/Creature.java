package com.roguelike.model.entity;


import java.util.Random;

/**
 * Абстрактный базовый класс для всех живых существ (героя и монстров).
 */
public abstract class Creature {
    private final String name;
    protected final Stats stats;

    protected Creature(String name, Stats stats) {
        this.name = name;
        this.stats = stats;
    }

    public String getName() {
        return name;
    }

    public Stats getStats() {
        return stats;
    }

    public int getEffectiveAttack() {
        return stats.getAttack();
    }

    public int getEffectiveDefense() {
        return stats.getDefense();
    }

    public int getEffectiveMinDamage() {
        return stats.getMinDamage();
    }

    public int getEffectiveMaxDamage() {
        return stats.getMaxDamage();
    }

    public int getEffectiveArmor() {
        return stats.getArmor();
    }

    public boolean isAlive() {
        return stats.getHp() > 0;
    }

    /**
     * Выполняет физическую атаку по цели и возвращает алгебраический результат AttackResult.
     */
    public AttackResult attack(Creature target, Random random) {
        int hitChance = Math.max(25, Math.min(95, 70 + (getEffectiveAttack() - target.getEffectiveDefense()) * 5));
        int roll = random.nextInt(100) + 1;
        if (roll > hitChance) {
            return new AttackResult.Missed();
        }

        int minDmg = getEffectiveMinDamage();
        int maxDmg = getEffectiveMaxDamage();
        int rawDamage = minDmg + random.nextInt(maxDmg - minDmg + 1);
        int mitigatedDamage = Math.max(1, rawDamage - target.getEffectiveArmor());
        target.receiveDamage(mitigatedDamage);
        return new AttackResult.Hit(mitigatedDamage);
    }

    /**
     * Получает прямой (например, магический или уже рассчитанный) урон.
     */
    public void receiveDamage(int amount) {
        stats.takeDamage(amount);
    }

    /**
     * Sealed-иерархия результата атаки для исчерпывающего pattern matching в switch (Java 21).
     */
    public sealed interface AttackResult permits AttackResult.Hit, AttackResult.Missed {
        record Hit(int damage) implements AttackResult {
            public Hit {
                if (damage < 0) {
                    throw new IllegalArgumentException("damage cannot be negative");
                }
            }
        }

        record Missed() implements AttackResult {
        }
    }
}
