package com.roguelike;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Hero;
import com.roguelike.model.item.KeyItem;
import com.roguelike.model.world.Direction;
import com.roguelike.model.world.Door;
import com.roguelike.model.world.Maze;
import com.roguelike.model.world.Room;
import com.roguelike.model.world.lock.KeyLock;
import com.roguelike.model.world.lock.MagicLock;
import com.roguelike.model.world.lock.RiddleLock;
import com.roguelike.model.world.lock.StrengthLock;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class LockAndDoorTest {

    private GameContext createContext(Room a, Room b, String input) {
        Maze maze = new Maze(List.of(a, b), a, b);
        Hero hero = Hero.createDefault("Тест");
        return new GameContext(hero, maze, new Scanner(input), new Random(42));
    }

    @Test
    void keyLockOpensOnlyWithMatchingKey() {
        Room a = new Room(1, "A", "A");
        Room b = new Room(2, "B", "B");
        Door door = new Door("дверь", a, b, Direction.NORTH, new KeyLock("k1", "Медный ключ"));
        a.addDoor(door);
        b.addDoor(door);

        GameContext ctx = createContext(a, b, "");

        door.getActions(ctx).getFirst().execute(ctx);
        assertTrue(door.isLocked());

        ctx.getHero().addItem(new KeyItem("k1", "Медный ключ"));
        door.getActions(ctx).getFirst().execute(ctx);
        assertFalse(door.isLocked());
        assertTrue(ctx.getHero().findKey("k1").isEmpty());
    }

    @Test
    void strengthLockChecksHeroAttack() {
        Room a = new Room(1, "A", "A");
        Room b = new Room(2, "B", "B");
        Door door = new Door("дверь", a, b, Direction.EAST, new StrengthLock(10));
        a.addDoor(door);
        b.addDoor(door);

        GameContext ctx = createContext(a, b, "");

        int hpBefore = ctx.getHero().getStats().getHp();
        door.getActions(ctx).getFirst().execute(ctx);
        assertTrue(door.isLocked());
        assertEquals(hpBefore - 2, ctx.getHero().getStats().getHp());

        ctx.getHero().getStats().increaseAttack(2);
        door.getActions(ctx).getFirst().execute(ctx);
        assertFalse(door.isLocked());
    }

    @Test
    void magicLockSpendsMana() {
        Room a = new Room(1, "A", "A");
        Room b = new Room(2, "B", "B");
        Door door = new Door("дверь", a, b, Direction.SOUTH, new MagicLock(12));
        a.addDoor(door);
        b.addDoor(door);

        GameContext ctx = createContext(a, b, "");

        int mpBefore = ctx.getHero().getStats().getMp();
        door.getActions(ctx).getFirst().execute(ctx);
        assertFalse(door.isLocked());
        assertEquals(mpBefore - 12, ctx.getHero().getStats().getMp());
    }

    @Test
    void riddleLockOpensOnCorrectAnswer() {
        Room a = new Room(1, "A", "A");
        Room b = new Room(2, "B", "B");
        Door door = new Door("дверь", a, b, Direction.WEST, new RiddleLock("Загадка", "время"));
        a.addDoor(door);
        b.addDoor(door);

        GameContext ctx = createContext(a, b, "неверно\nВремя\n");

        door.getActions(ctx).getFirst().execute(ctx);
        assertTrue(door.isLocked());

        door.getActions(ctx).getFirst().execute(ctx);
        assertFalse(door.isLocked());
    }
}
