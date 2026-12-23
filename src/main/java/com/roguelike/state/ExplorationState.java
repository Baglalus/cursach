package com.roguelike.state;

import com.roguelike.action.OpenInventoryAction;
import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.core.Interactable;
import com.roguelike.model.world.Door;
import com.roguelike.model.world.Room;

import java.util.ArrayList;
import java.util.List;

/**
 * Состояние исследования комнаты: динамически собирает плоский список действий
 * со всех активных Interactable-объектов комнаты и системных команд.
 */
public class ExplorationState implements GameState {

    @Override
    public void handle(GameContext context) {
        if (!context.getHero().isAlive()) {
            context.setState(EndGameState.defeat("Вы пали в глубинах лабиринта."));
            return;
        }

        Room room = context.getCurrentRoom();
        System.out.println("------------------------------------------------------------");
        System.out.println("[" + room.getName() + "] (HP: "
                + context.getHero().getStats().getHp() + "/" + context.getHero().getStats().getMaxHp()
                + " | MP: " + context.getHero().getStats().getMp() + "/" + context.getHero().getStats().getMaxMp() + ")");
        System.out.println(room.getDescription());

        List<Interactable> activeObjects = room.getActiveInteractables();
        for (Interactable obj : activeObjects) {
            if (!(obj instanceof Door)) {
                System.out.println(" • " + obj.getDescription());
            }
        }
        System.out.println();

        List<Action> actions = new ArrayList<>();
        for (Interactable obj : activeObjects) {
            actions.addAll(obj.getActions(context));
        }

        actions.add(new OpenInventoryAction());
        actions.add(Action.of("Посмотреть характеристики героя", ctx -> {
            System.out.println(ctx.getHero().getStatusSummary());
            System.out.println();
        }));
        actions.add(Action.of("Выйти из игры", ctx -> {
            System.out.println("Вы покидаете игру. До встречи!");
            ctx.stopGame();
        }));

        Action chosen = context.chooseAction(actions);
        chosen.execute(context);

        if (context.isRunning() && !context.getHero().isAlive() && !(context.getState() instanceof EndGameState)) {
            context.setState(EndGameState.defeat("Вы пали от полученных ран."));
        }
    }
}
