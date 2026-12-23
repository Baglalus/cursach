package com.roguelike.state;

import com.roguelike.core.GameContext;

/**
 * Паттерн State: текущее состояние игры (исследование, бой, победа, поражение).
 */
public interface GameState {
    void handle(GameContext context);
}
