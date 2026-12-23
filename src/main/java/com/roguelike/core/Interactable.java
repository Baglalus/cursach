package com.roguelike.core;

import java.util.List;

/**
 * Главный интерфейс расширяемости (OCP): любой объект в комнате
 * (монстр, предмет, дверь, портал, ловушка, алтарь и т.д.) реализует Interactable
 * и самостоятельно предоставляет список доступных действий для меню.
 */
public interface Interactable {
    String getName();

    String getDescription();

    /**
     * Возвращает список действий, которые игрок может совершить с этим объектом сейчас.
     */
    List<Action> getActions(GameContext context);

    /**
     * Активен ли объект в комнате. Неактивные объекты (например, подобранный предмет
     * или побеждённый монстр) автоматически исключаются из списка взаимодействий.
     */
    default boolean isActive() {
        return true;
    }
}
