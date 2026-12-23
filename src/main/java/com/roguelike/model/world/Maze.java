package com.roguelike.model.world;

import java.util.List;

/**
 * Иммутабельный лабиринт: хранит все комнаты, стартовую комнату и комнату с порталом.
 */
public record Maze(
        List<Room> rooms,
        Room startRoom,
        Room portalRoom
) {
    public Maze {
        rooms = List.copyOf(rooms);
    }
}
