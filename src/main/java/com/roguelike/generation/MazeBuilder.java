package com.roguelike.generation;

import com.roguelike.model.world.Maze;

/**
 * Паттерн Builder: пошаговая сборка случайного лабиринта.
 */
public interface MazeBuilder {
    MazeBuilder reset();

    MazeBuilder buildRooms(int roomCount);

    MazeBuilder connectRooms();

    MazeBuilder placeStartAndPortal();

    MazeBuilder placeLocksAndKeys(int lockedDoorsCount);

    MazeBuilder populateRooms();

    Maze build();
}
