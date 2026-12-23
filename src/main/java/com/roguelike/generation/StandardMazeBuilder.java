package com.roguelike.generation;

import com.roguelike.model.item.ItemPickup;
import com.roguelike.model.world.Direction;
import com.roguelike.model.world.Door;
import com.roguelike.model.world.Maze;
import com.roguelike.model.world.Room;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

/**
 * Конкретная реализация MazeBuilder: строит связный граф комнат с циклами,
 * размещает старт и максимально удалённый портал, а также расставляет полиморфные замки
 * и ключи с гарантией проходимости (ключ всегда лежит в области, достижимой ДО своей двери).
 */
public class StandardMazeBuilder implements MazeBuilder {
    private final DungeonThemeFactory themeFactory;
    private final Random random;

    private List<Room> rooms;
    private List<Door> allDoors;
    private Room startRoom;
    private Room portalRoom;

    public StandardMazeBuilder(DungeonThemeFactory themeFactory, Random random) {
        this.themeFactory = themeFactory;
        this.random = random;
        reset();
    }

    @Override
    public MazeBuilder reset() {
        this.rooms = new ArrayList<>();
        this.allDoors = new ArrayList<>();
        this.startRoom = null;
        this.portalRoom = null;
        return this;
    }

    @Override
    public MazeBuilder buildRooms(int roomCount) {
        int count = Math.max(2, roomCount);
        for (int i = 1; i <= count; i++) {
            rooms.add(themeFactory.createRoom(i, random));
        }
        return this;
    }

    @Override
    public MazeBuilder connectRooms() {
        if (rooms.size() < 2) {
            return this;
        }

        // 1. Строим связное остовное дерево
        List<Room> connected = new ArrayList<>();
        connected.add(rooms.getFirst());

        for (int i = 1; i < rooms.size(); i++) {
            Room nextRoom = rooms.get(i);
            List<Room> candidates = connected.stream()
                    .filter(r -> !getFreeDirections(r).isEmpty())
                    .toList();

            Room parent = candidates.get(random.nextInt(candidates.size()));
            List<Direction> freeDirs = getFreeDirections(parent);
            Direction dir = freeDirs.get(random.nextInt(freeDirs.size()));

            connectPair(parent, nextRoom, dir);
            connected.add(nextRoom);
        }

        // 2. Добавляем дополнительные двери (циклы)
        int extraDoorsTarget = Math.max(1, rooms.size() / 4);
        int attempts = extraDoorsTarget * 5;
        int added = 0;
        while (added < extraDoorsTarget && attempts-- > 0) {
            Room a = rooms.get(random.nextInt(rooms.size()));
            Room b = rooms.get(random.nextInt(rooms.size()));
            if (a == b || areDirectlyConnected(a, b)) {
                continue;
            }
            List<Direction> compatible = getCompatibleFreeDirections(a, b);
            if (!compatible.isEmpty()) {
                Direction dir = compatible.get(random.nextInt(compatible.size()));
                connectPair(a, b, dir);
                added++;
            }
        }
        return this;
    }

    @Override
    public MazeBuilder placeStartAndPortal() {
        if (rooms.isEmpty()) {
            throw new IllegalStateException("Сначала необходимо создать комнаты");
        }
        startRoom = rooms.getFirst();
        portalRoom = findFarthestRoom(startRoom);
        portalRoom.addInteractable(themeFactory.createPortal());
        return this;
    }

    @Override
    public MazeBuilder placeLocksAndKeys(int lockedDoorsCount) {
        if (allDoors.isEmpty() || startRoom == null || lockedDoorsCount <= 0) {
            return this;
        }

        List<Door> candidates = new ArrayList<>(allDoors);
        Collections.shuffle(candidates, random);

        int keyCounter = 0;
        int placed = 0;

        for (Door door : candidates) {
            if (placed >= lockedDoorsCount) {
                break;
            }
            if (door.isLocked()) {
                continue;
            }

            boolean useKeyLock = (placed % 2 == 0) || !themeFactory.getRegistry().hasNonKeyLocks();
            if (useKeyLock) {
                Set<Room> reachableWithoutDoor = findReachableRoomsWithout(startRoom, door);
                if (reachableWithoutDoor.isEmpty()) {
                    continue;
                }
                keyCounter++;
                DungeonThemeFactory.KeyPair pair = themeFactory.createKeyAndLock(keyCounter);
                door.setLock(pair.lock());

                List<Room> keyRooms = new ArrayList<>(reachableWithoutDoor);
                if (keyRooms.size() > 1) {
                    keyRooms.remove(startRoom);
                }
                Room keyRoom = keyRooms.get(random.nextInt(keyRooms.size()));
                keyRoom.addInteractable(new ItemPickup(pair.key()));
                placed++;
            } else {
                var lockOpt = themeFactory.createNonKeyLock(random);
                if (lockOpt.isPresent()) {
                    door.setLock(lockOpt.get());
                    placed++;
                }
            }
        }
        return this;
    }

    @Override
    public MazeBuilder populateRooms() {
        for (Room room : rooms) {
            if (room == startRoom) {
                themeFactory.createItem(random)
                        .map(ItemPickup::new)
                        .ifPresent(room::addInteractable);
                continue;
            }

            if (random.nextInt(100) < 55) {
                themeFactory.createMonster(random).ifPresent(room::addInteractable);
            }

            if (random.nextInt(100) < 55) {
                themeFactory.createItem(random)
                        .map(ItemPickup::new)
                        .ifPresent(room::addInteractable);
            }
        }
        return this;
    }

    @Override
    public Maze build() {
        if (rooms.isEmpty() || startRoom == null || portalRoom == null) {
            throw new IllegalStateException("Лабиринт не полностью собран");
        }
        return new Maze(rooms, startRoom, portalRoom);
    }

    private void connectPair(Room a, Room b, Direction dirFromA) {
        Door door = themeFactory.createDoor(a, b, dirFromA, null, random);
        a.addDoor(door);
        b.addDoor(door);
        allDoors.add(door);
    }

    private boolean areDirectlyConnected(Room a, Room b) {
        return a.getDoors().stream().anyMatch(d -> d.getOtherRoom(a) == b);
    }

    private List<Direction> getFreeDirections(Room room) {
        return Arrays.stream(Direction.values())
                .filter(d -> !room.hasDoorInDirection(d))
                .toList();
    }

    private List<Direction> getCompatibleFreeDirections(Room a, Room b) {
        return Arrays.stream(Direction.values())
                .filter(d -> !a.hasDoorInDirection(d) && !b.hasDoorInDirection(d.opposite()))
                .toList();
    }

    private Room findFarthestRoom(Room origin) {
        Map<Room, Integer> dist = new HashMap<>();
        Queue<Room> queue = new ArrayDeque<>();
        dist.put(origin, 0);
        queue.add(origin);

        Room farthest = origin;
        int maxDist = 0;

        while (!queue.isEmpty()) {
            Room current = queue.poll();
            int currentDist = dist.get(current);
            if (currentDist > maxDist) {
                maxDist = currentDist;
                farthest = current;
            }
            for (Door door : current.getDoors()) {
                Room neighbor = door.getOtherRoom(current);
                if (!dist.containsKey(neighbor)) {
                    dist.put(neighbor, currentDist + 1);
                    queue.add(neighbor);
                }
            }
        }
        return farthest;
    }

    private Set<Room> findReachableRoomsWithout(Room origin, Door blockedDoor) {
        Set<Room> visited = new HashSet<>();
        Queue<Room> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty()) {
            Room current = queue.poll();
            for (Door door : current.getDoors()) {
                if (door == blockedDoor || door.isLocked()) {
                    continue;
                }
                Room neighbor = door.getOtherRoom(current);
                if (visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return visited;
    }
}
