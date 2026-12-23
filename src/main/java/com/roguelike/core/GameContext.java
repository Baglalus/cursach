package com.roguelike.core;

import com.roguelike.model.entity.Hero;
import com.roguelike.model.world.Maze;
import com.roguelike.model.world.Room;
import com.roguelike.state.ExplorationState;
import com.roguelike.state.GameState;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

/**
 * Контекст текущей игровой сессии: связывает героя, лабиринт, текущую/предыдущую комнату,
 * консольный ввод (Scanner) и текущее состояние конечного автомата (State).
 */
public class GameContext {
    private final Hero hero;
    private final Maze maze;
    private final Scanner scanner;
    private final Random random;

    private Room currentRoom;
    private Room previousRoom;
    private GameState currentState;
    private boolean running = true;

    public GameContext(Hero hero, Maze maze, Random random) {
        this(hero, maze, new Scanner(System.in, StandardCharsets.UTF_8), random);
    }

    public GameContext(Hero hero, Maze maze, Scanner scanner, Random random) {
        this.hero = hero;
        this.maze = maze;
        this.scanner = scanner;
        this.random = random;
        this.currentRoom = maze.startRoom();
        this.currentRoom.markVisited();
        this.currentState = new ExplorationState();
    }

    public Hero getHero() {
        return hero;
    }

    public Maze getMaze() {
        return maze;
    }

    public Random getRandom() {
        return random;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public Optional<Room> getPreviousRoom() {
        return Optional.ofNullable(previousRoom);
    }

    public void moveToRoom(Room target) {
        if (target == currentRoom) {
            return;
        }
        this.previousRoom = this.currentRoom;
        this.currentRoom = target;
        this.currentRoom.markVisited();
        System.out.println("Вы переходите в комнату: " + target.getName() + ".");
    }

    public GameState getState() {
        return currentState;
    }

    public void setState(GameState state) {
        this.currentState = state;
    }

    public boolean isRunning() {
        return running;
    }

    public void stopGame() {
        this.running = false;
    }

    public void run() {
        while (running) {
            currentState.handle(this);
        }
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    public Action chooseAction(List<Action> actions) {
        if (actions.isEmpty()) {
            throw new IllegalArgumentException("Список действий не может быть пустым");
        }

        System.out.println("Ваши действия:");
        for (int i = 0; i < actions.size(); i++) {
            System.out.println((i + 1) + ". " + actions.get(i).getLabel());
        }

        while (true) {
            System.out.print("\nВыберите действие> ");
            if (!scanner.hasNextLine()) {
                return actions.getLast();
            }
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= actions.size()) {
                    System.out.println();
                    return actions.get(choice - 1);
                }
            } catch (NumberFormatException ignored) {
                // Повторяем запрос при некорректном вводе
            }
            System.out.println("Некорректный выбор. Введите число от 1 до " + actions.size() + ".");
        }
    }
}
