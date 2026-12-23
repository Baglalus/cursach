package com.roguelike.state;

import com.roguelike.core.GameContext;

/**
 * Финальное состояние игры (победа или поражение).
 */
public record EndGameState(String message) implements GameState {
    public static EndGameState victory() {
        return new EndGameState(
                "Ослепительный свет окутывает вас — портал переносит вас наружу!\nПОБЕДА! Вы выбрались из лабиринта."
        );
    }

    public static EndGameState defeat(String reason) {
        return new EndGameState(reason + "\nИгра окончена!");
    }

    @Override
    public void handle(GameContext context) {
        System.out.println("============================================================");
        System.out.println(message);
        System.out.println("============================================================");
        context.stopGame();
    }
}
