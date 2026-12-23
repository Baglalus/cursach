package com.roguelike.model.world;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.core.Interactable;
import com.roguelike.state.EndGameState;

import java.util.List;

/**
 * Портал выхода из лабиринта. Реализует Interactable, переводя игру в победный EndGameState.
 */
public record Portal(String name, String description) implements Interactable {
    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public List<Action> getActions(GameContext context) {
        return List.of(Action.of(
                "Шагнуть в " + name + " и выбраться из лабиринта",
                ctx -> ctx.setState(EndGameState.victory())
        ));
    }
}
