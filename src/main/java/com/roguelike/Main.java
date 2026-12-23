package com.roguelike;

import com.roguelike.core.GameContext;
import com.roguelike.generation.ClassicDungeonThemeFactory;
import com.roguelike.generation.DungeonThemeFactory;
import com.roguelike.generation.MazeBuilder;
import com.roguelike.generation.StandardMazeBuilder;
import com.roguelike.model.entity.Hero;
import com.roguelike.model.world.Maze;

import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

/**
 * Точка входа в текстовый рогалик.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        Random random = new Random();

        System.out.println("============================================================");
        System.out.println("              ТЕКСТОВЫЙ РОГАЛИК: ЛАБИРИНТ                   ");
        System.out.println("============================================================");
        System.out.print("Введите имя героя (Enter — Искатель): ");
        String heroName = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        if (heroName.isBlank()) {
            heroName = "Искатель";
        }

        DungeonThemeFactory themeFactory = new ClassicDungeonThemeFactory();
        MazeBuilder builder = new StandardMazeBuilder(themeFactory, random);

        System.out.println("\nВыберите размер лабиринта (" + themeFactory.getThemeName() + "):");
        System.out.println("1. Маленький лабиринт (6 комнат, 2 замка)");
        System.out.println("2. Средний лабиринт (10 комнат, 3 замка)");
        System.out.println("3. Большой лабиринт (15 комнат, 5 замков)");

        int[] config = null;
        while (config == null) {
            System.out.print("\nВыберите действие> ");
            String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "1";
            config = switch (choice) {
                case "1" -> new int[]{6, 2};
                case "2" -> new int[]{10, 3};
                case "3" -> new int[]{15, 5};
                default -> {
                    System.out.println("Некорректный выбор. Введите 1, 2 или 3.");
                    yield null;
                }
            };
        }

        Maze maze = builder.reset()
                .buildRooms(config[0])
                .connectRooms()
                .placeStartAndPortal()
                .placeLocksAndKeys(config[1])
                .populateRooms()
                .build();

        Hero hero = Hero.createDefault(heroName);
        GameContext context = new GameContext(hero, maze, scanner, random);

        System.out.println("\nЛабиринт сгенерирован! Найдите портал, чтобы выбраться наружу.");
        context.run();
    }
}
