package com.roguelike.generation;

import com.roguelike.model.entity.Monster;
import com.roguelike.model.item.Item;
import com.roguelike.model.item.KeyItem;
import com.roguelike.model.world.Direction;
import com.roguelike.model.world.Door;
import com.roguelike.model.world.Portal;
import com.roguelike.model.world.Room;
import com.roguelike.model.world.lock.KeyLock;
import com.roguelike.model.world.lock.Lock;

import java.util.Optional;
import java.util.Random;

/**
 * Паттерн Abstract Factory: создаёт согласованное семейство сущностей для темы подземелья.
 * Добавление новой темы (например, Башня мага или Ледяные пещеры) сводится к новой реализации этого интерфейса.
 */
public interface DungeonThemeFactory {
    String getThemeName();

    Room createRoom(int id, Random random);

    Door createDoor(
            Room roomA,
            Room roomB,
            Direction directionFromA,
            Lock lock,
            Random random
    );

    Portal createPortal();

    Optional<Monster> createMonster(Random random);

    Optional<Item> createItem(Random random);

    Optional<Lock> createNonKeyLock(Random random);

    KeyPair createKeyAndLock(int index);

    ContentRegistry getRegistry();

    record KeyPair(KeyItem key, KeyLock lock) {
    }
}
