package com.roguelike.core;


import java.util.function.Consumer;

/**
 * Паттерн Command: полиморфное действие, доступное игроку в текстовом меню.
 */
public interface Action {
    String getLabel();

    void execute(GameContext context);

    static Action of(String label, Consumer<GameContext> handler) {
        return new Action() {
            @Override
            public String getLabel() {
                return label;
            }

            @Override
            public void execute(GameContext context) {
                handler.accept(context);
            }
        };
    }
}
