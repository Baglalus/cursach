package com.roguelike;

import com.roguelike.core.Interactable;
import com.roguelike.generation.ClassicDungeonThemeFactory;
import com.roguelike.generation.StandardMazeBuilder;
import com.roguelike.model.item.ItemPickup;
import com.roguelike.model.item.KeyItem;
import com.roguelike.model.world.Door;
import com.roguelike.model.world.Maze;
import com.roguelike.model.world.Portal;
import com.roguelike.model.world.Room;
import com.roguelike.model.world.lock.KeyLock;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MazeGenerationTest {

    @Test
    void generatedMazesAreAlwaysConnectedAndPortalIsSolvableWithKeys() {
        for (long seed = 1; seed <= 30; seed++) {
            ClassicDungeonThemeFactory factory = new ClassicDungeonThemeFactory();
            Maze maze = new StandardMazeBuilder(factory, new Random(seed))
                    .buildRooms(10)
                    .connectRooms()
                    .placeStartAndPortal()
                    .placeLocksAndKeys(3)
                    .populateRooms()
                    .build();

            assertEquals(10, maze.rooms().size());
            assertNotNull(maze.startRoom());
            assertNotNull(maze.portalRoom());
            assertNotEquals(maze.startRoom(), maze.portalRoom());
            assertTrue(maze.portalRoom().getInteractables().stream().anyMatch(Portal.class::isInstance));

            // Симуляция прохождения: собираем ключи из доступных комнат, открываем KeyLock и не-ключевые замки
            Set<Room> visited = new HashSet<>();
            Set<String> collectedKeyIds = new HashSet<>();
            boolean progress = true;

            visited.add(maze.startRoom());
            while (progress) {
                progress = false;
                Queue<Room> queue = new ArrayDeque<>(visited);
                while (!queue.isEmpty()) {
                    Room room = queue.poll();
                    for (Interactable obj : room.getInteractables()) {
                        if (obj instanceof ItemPickup pickup && pickup.getItem() instanceof KeyItem key) {
                            if (collectedKeyIds.add(key.keyId())) {
                                progress = true;
                            }
                        }
                    }
                    for (Door door : room.getDoors()) {
                        boolean canPass = !door.isLocked()
                                || !(door.getLock().orElse(null) instanceof KeyLock keyLock)
                                || collectedKeyIds.contains(keyLock.getKeyId());
                        if (canPass) {
                            Room neighbor = door.getOtherRoom(room);
                            if (visited.add(neighbor)) {
                                queue.add(neighbor);
                                progress = true;
                            }
                        }
                    }
                }
            }

            assertTrue(visited.contains(maze.portalRoom()),
                    "Портал должен быть достижим с учётом расстановки ключей (seed=" + seed + ")");
            assertEquals(maze.rooms().size(), visited.size(),
                    "Все комнаты лабиринта должны быть достижимы (seed=" + seed + ")");
        }
    }
}
