package com.roguelike;

import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Hero;
import com.roguelike.model.entity.Monster;
import com.roguelike.model.entity.Stats;
import com.roguelike.model.item.ArmorItem;
import com.roguelike.model.item.MagicScroll;
import com.roguelike.model.item.Potion;
import com.roguelike.model.item.Weapon;
import com.roguelike.model.item.effect.FireballEffect;
import com.roguelike.model.item.effect.HealEffect;
import com.roguelike.model.world.Maze;
import com.roguelike.model.world.Room;
import com.roguelike.state.CombatState;
import com.roguelike.state.ExplorationState;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class CombatAndItemsTest {

    @Test
    void equippingWeaponAndArmorIncreasesEffectiveStats() {
        Room r1 = new Room(1, "R1", "R1");
        Room r2 = new Room(2, "R2", "R2");
        GameContext ctx = new GameContext(Hero.createDefault("Герой"), new Maze(List.of(r1, r2), r1, r2), new Scanner(""), new Random(1));

        int baseAttack = ctx.getHero().getEffectiveAttack();
        int baseArmor = ctx.getHero().getEffectiveArmor();

        Weapon sword = new Weapon("Меч", 3, 2, 5);
        ArmorItem mail = new ArmorItem("Кольчуга", 2, 4);
        ctx.getHero().addItem(sword);
        ctx.getHero().addItem(mail);

        sword.equip(ctx.getHero(), ctx);
        mail.equip(ctx.getHero(), ctx);

        assertEquals(baseAttack + 3, ctx.getHero().getEffectiveAttack());
        assertEquals(baseArmor + 4, ctx.getHero().getEffectiveArmor());
    }

    @Test
    void scrollAndPotionWorkInCombat() {
        Room r1 = new Room(1, "R1", "R1");
        Room r2 = new Room(2, "R2", "R2");
        Hero hero = Hero.createDefault("Герой");
        hero.receiveDamage(20);
        GameContext ctx = new GameContext(hero, new Maze(List.of(r1, r2), r1, r2), new Scanner(""), new Random(1));

        Potion potion = new Potion("Зелье", new HealEffect(15));
        assertTrue(potion.use(ctx, hero));
        assertEquals(55, hero.getStats().getHp());

        Monster goblin = new Monster("Гоблин", "Гоблин", new Stats(22, 0, 7, 5, 4, 7, 1));
        MagicScroll fireball = new MagicScroll("Огненный шар", 10, new FireballEffect(25));
        assertTrue(fireball.use(ctx, goblin));
        assertFalse(goblin.isAlive());
        assertEquals(20, hero.getStats().getMp());
    }

    @Test
    void fleeSuccessReturnsToPreviousRoomAndFleeFailureGivesMonsterFreeAttack() {
        Room r1 = new Room(1, "R1", "R1");
        Room r2 = new Room(2, "R2", "R2");
        Monster goblin = new Monster("Гоблин", "Гоблин", new Stats(22, 0, 7, 5, 4, 7, 1));
        r2.addInteractable(goblin);

        Random successRandom = new Random() {
            @Override
            public int nextInt(int bound) {
                return 10; // < 50 -> побег успешен
            }
        };
        GameContext ctx1 = new GameContext(Hero.createDefault("Герой"), new Maze(List.of(r1, r2), r1, r2), new Scanner("2\n"), successRandom);
        ctx1.moveToRoom(r2);
        CombatState combat1 = new CombatState(goblin);
        ctx1.setState(combat1);
        combat1.handle(ctx1);

        assertEquals(r1, ctx1.getCurrentRoom());
        assertInstanceOf(ExplorationState.class, ctx1.getState());

        Random failRandom = new Random() {
            private int calls = 0;

            @Override
            public int nextInt(int bound) {
                calls++;
                if (calls == 1) {
                    return 90; // >= 50 -> провал побега
                }
                return 1; // монстр гарантированно попадает
            }
        };
        Hero hero2 = Hero.createDefault("Герой");
        int hpBefore = hero2.getStats().getHp();
        GameContext ctx2 = new GameContext(hero2, new Maze(List.of(r1, r2), r1, r2), new Scanner("2\n"), failRandom);
        ctx2.moveToRoom(r2);
        CombatState combat2 = new CombatState(new Monster("Гоблин", "Гоблин", new Stats(22, 0, 7, 5, 4, 7, 1)));
        ctx2.setState(combat2);
        combat2.handle(ctx2);

        assertEquals(r2, ctx2.getCurrentRoom());
        assertTrue(hero2.getStats().getHp() < hpBefore, "При провале побега монстр должен нанести свободную атаку");
    }
}
