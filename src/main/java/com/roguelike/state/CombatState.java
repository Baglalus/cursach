package com.roguelike.state;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Creature;
import com.roguelike.model.entity.Hero;
import com.roguelike.model.entity.Monster;
import com.roguelike.model.item.Consumable;
import com.roguelike.model.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Состояние пошагового боя:
 * герой может атаковать, использовать зелья/свитки магии или попытаться убежать
 * в предыдущую комнату (при провале побега монстр получает свободную атаку).
 */
public class CombatState implements GameState {
    private static final int FLEE_CHANCE_PERCENT = 50;

    private final Monster monster;

    public CombatState(Monster monster) {
        this.monster = monster;
    }

    public Monster getMonster() {
        return monster;
    }

    @Override
    public void handle(GameContext context) {
        Hero hero = context.getHero();
        if (!monster.isAlive()) {
            System.out.println("Вы одолели " + monster.getName() + "!");
            context.setState(new ExplorationState());
            return;
        }
        if (!hero.isAlive()) {
            context.setState(EndGameState.defeat("Вы погибли в бою с " + monster.getName() + "."));
            return;
        }

        System.out.println("==================== БОЙ ====================");
        System.out.println(hero.getName() + ": HP " + hero.getStats().getHp() + "/" + hero.getStats().getMaxHp()
                + " | MP " + hero.getStats().getMp() + "/" + hero.getStats().getMaxMp());
        System.out.println(monster.getName() + ": HP " + monster.getStats().getHp() + "/" + monster.getStats().getMaxHp());
        System.out.println();

        boolean[] turnConsumed = {false};
        boolean[] fled = {false};

        List<Action> actions = new ArrayList<>();

        actions.add(Action.of("Атаковать: " + monster.getName(), ctx -> {
            Creature.AttackResult result = hero.attack(monster, ctx.getRandom());
            switch (result) {
                case Creature.AttackResult.Hit(int damage) -> System.out.println(
                        "Вы наносите удар по " + monster.getName() + " и причиняете "
                                + damage + " урона! (HP врага: "
                                + monster.getStats().getHp() + "/" + monster.getStats().getMaxHp() + ")");
                case Creature.AttackResult.Missed() -> System.out.println(
                        "Вы промахиваетесь по " + monster.getName() + "!");
            }
            turnConsumed[0] = true;
        }));

        for (Item item : List.copyOf(hero.getInventory())) {
            if (item instanceof Consumable consumable && consumable.canUseInCombat()) {
                actions.add(Action.of(
                        "Использовать: " + consumable.getName() + " (" + consumable.getDescription() + ")",
                        ctx -> {
                            Creature target = consumable.requiresEnemyTarget() ? monster : hero;
                            if (consumable.use(ctx, target)) {
                                hero.removeItem(consumable);
                                turnConsumed[0] = true;
                            }
                        }
                ));
            }
        }

        context.getPreviousRoom().ifPresent(previousRoom -> actions.add(Action.of(
                "Попытаться убежать в «" + previousRoom.getName() + "» (шанс " + FLEE_CHANCE_PERCENT + "%)",
                ctx -> {
                    if (ctx.getRandom().nextInt(100) < FLEE_CHANCE_PERCENT) {
                        System.out.println("Вам удаётся вырваться и отступить!");
                        ctx.moveToRoom(previousRoom);
                        ctx.setState(new ExplorationState());
                        fled[0] = true;
                    } else {
                        System.out.println("Побег не удался! " + monster.getName() + " перехватывает вас и получает свободную атаку!");
                        turnConsumed[0] = true;
                    }
                }
        )));

        Action chosen = context.chooseAction(actions);
        chosen.execute(context);

        if (fled[0]) {
            return;
        }

        if (!monster.isAlive()) {
            System.out.println("Вы одолели " + monster.getName() + "!");
            context.setState(new ExplorationState());
            return;
        }

        if (turnConsumed[0]) {
            monster.performTurn(context, hero);
            if (!hero.isAlive()) {
                context.setState(EndGameState.defeat("Вы погибли в бою с " + monster.getName() + "."));
            }
        }
    }
}
