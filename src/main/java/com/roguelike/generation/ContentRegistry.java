package com.roguelike.generation;

import com.roguelike.model.entity.Monster;
import com.roguelike.model.item.Item;
import com.roguelike.model.world.lock.Lock;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Реестр фабрик контента: позволяет добавлять новых монстров, предметы,
 * замки и любые Interactable-объекты одной строкой регистрации без изменения движка (OCP).
 */
public class ContentRegistry {
    private final List<Supplier<Monster>> monsterFactories = new ArrayList<>();
    private final List<Supplier<Item>> itemFactories = new ArrayList<>();
    private final List<Supplier<Lock>> nonKeyLockFactories = new ArrayList<>();

    public ContentRegistry registerMonster(Supplier<Monster> factory) {
        monsterFactories.add(factory);
        return this;
    }

    public ContentRegistry registerItem(Supplier<Item> factory) {
        itemFactories.add(factory);
        return this;
    }

    public ContentRegistry registerLock(Supplier<Lock> factory) {
        nonKeyLockFactories.add(factory);
        return this;
    }

    public Optional<Monster> createRandomMonster(Random random) {
        return pickRandom(monsterFactories, random);
    }

    public Optional<Item> createRandomItem(Random random) {
        return pickRandom(itemFactories, random);
    }

    public Optional<Lock> createRandomNonKeyLock(Random random) {
        return pickRandom(nonKeyLockFactories, random);
    }

    public boolean hasMonsters() {
        return !monsterFactories.isEmpty();
    }

    public boolean hasItems() {
        return !itemFactories.isEmpty();
    }

    public boolean hasNonKeyLocks() {
        return !nonKeyLockFactories.isEmpty();
    }

    private static <T> Optional<T> pickRandom(List<Supplier<T>> factories, Random random) {
        if (factories.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(factories.get(random.nextInt(factories.size())).get());
    }
}
