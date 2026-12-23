package com.roguelike;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.core.Interactable;
import com.roguelike.model.entity.Hero;
import com.roguelike.model.world.Maze;
import com.roguelike.model.world.Room;
import com.roguelike.state.ExplorationState;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тест демонстрирует расширяемость по принципу OCP:
 * добавление нового Interactable не требует никаких изменений в движке или состояниях.
 */
class ExtensibilityTest {

    static class CustomMagicChest implements Interactable {
        private boolean opened = false;

        @Override
        public String getName() {
            return "Волшебный сундук";
        }

        @Override
        public String getDescription() {
            return "Сияющий сундук, зарегистрированный как расширение.";
        }

        @Override
        public boolean isActive() {
            return !opened;
        }

        @Override
        public List<Action> getActions(GameContext context) {
            return List.of(new Action() {
                @Override
                public String getLabel() {
                    return "Открыть волшебный сундук";
                }

                @Override
                public void execute(GameContext ctx) {
                    opened = true;
                    ctx.getHero().getStats().increaseAttack(5);
                }
            });
        }
    }

    @Test
    void customInteractableWorksThroughEngineWithoutModifyingCore() {
        Room start = new Room(1, "Start", "Start");
        Room end = new Room(2, "End", "End");
        CustomMagicChest chest = new CustomMagicChest();
        start.addInteractable(chest);

        Hero hero = Hero.createDefault("Герой");
        int attackBefore = hero.getEffectiveAttack();

        GameContext ctx = new GameContext(hero, new Maze(List.of(start, end), start, end), new Scanner("1\n"), new Random(1));
        new ExplorationState().handle(ctx);

        assertFalse(chest.isActive());
        assertEquals(attackBefore + 5, hero.getEffectiveAttack());
    }
}
