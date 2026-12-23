package com.roguelike.generation;

import com.roguelike.model.entity.DarkMage;
import com.roguelike.model.entity.Monster;
import com.roguelike.model.entity.Stats;
import com.roguelike.model.item.ArmorItem;
import com.roguelike.model.item.Item;
import com.roguelike.model.item.KeyItem;
import com.roguelike.model.item.MagicScroll;
import com.roguelike.model.item.Potion;
import com.roguelike.model.item.Weapon;
import com.roguelike.model.item.effect.BuffAttackEffect;
import com.roguelike.model.item.effect.FireballEffect;
import com.roguelike.model.item.effect.HealEffect;
import com.roguelike.model.item.effect.RestoreManaEffect;
import com.roguelike.model.world.Direction;
import com.roguelike.model.world.Door;
import com.roguelike.model.world.Portal;
import com.roguelike.model.world.Room;
import com.roguelike.model.world.lock.KeyLock;
import com.roguelike.model.world.lock.Lock;
import com.roguelike.model.world.lock.MagicLock;
import com.roguelike.model.world.lock.RiddleLock;
import com.roguelike.model.world.lock.StrengthLock;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Базовая реализация Abstract Factory: «Классическое подземелье».
 * Фабричные методы createRoom / createDoor / createPortal могут переопределяться в подклассах,
 * а контент-сущности берутся из ContentRegistry.
 */
public class ClassicDungeonThemeFactory implements DungeonThemeFactory {

    private record RoomTemplate(String title, String description) {
    }

    private static final List<RoomTemplate> ROOM_TEMPLATES = List.of(
            new RoomTemplate(
                    "Сырой каменный зал",
                    "Вы входите в мрачное каменное помещение. Со стен капает вода, а тусклые факелы отбрасывают длинные дрожащие тени."
            ),
            new RoomTemplate(
                    "Забытая караульная",
                    "Вокруг валяются обломки щитов и проржавевшие стойки для оружия. Воздух пропитан запахом пыли и старого железа."
            ),
            new RoomTemplate(
                    "Галерея теней",
                    "Высокие своды теряются во мраке. Между потрескавшимися колоннами гуляет холодный сквозняк."
            ),
            new RoomTemplate(
                    "Старая кладовая",
                    "Вдоль стен выстроились рассохшиеся бочки и разбитые ящики. По полу разбегаются тени."
            ),
            new RoomTemplate(
                    "Подземная часовня",
                    "Полуразрушенные скамьи обращены к расколотой каменной арке. Здесь царит настороженная тишина."
            ),
            new RoomTemplate(
                    "Перекрёсток катакомб",
                    "Несколько древних ходов сходятся в этом круглом зале с выцветшей мозаикой на полу."
            )
    );

    private static final List<String> DOOR_NAMES = List.of(
            "тяжёлую дубовую дверь",
            "кованую железную дверь",
            "каменную створку",
            "старую окованную дверь"
    );

    private static final List<String> KEY_NAMES = List.of(
            "Медный ключ",
            "Серебряный ключ",
            "Рунический ключ",
            "Костяной ключ"
    );

    private final ContentRegistry registry;

    public ClassicDungeonThemeFactory() {
        this(createDefaultRegistry());
    }

    public ClassicDungeonThemeFactory(ContentRegistry registry) {
        this.registry = registry;
    }

    public static ContentRegistry createDefaultRegistry() {
        ContentRegistry reg = new ContentRegistry();

        // Монстры (обычные — через Monster, с особой магией — полиморфный DarkMage)
        reg.registerMonster(() -> new Monster(
                        "Гоблин-мародёр",
                        "Юркий зеленокожий гоблин с ржавым кинжалом скалится из темноты.",
                        new Stats(22, 0, 7, 5, 4, 7, 1)
                ))
                .registerMonster(() -> new Monster(
                        "Скелет-воин",
                        "Гремящий костями скелет в обрывках кольчуги поднимает зазубренный меч.",
                        new Stats(32, 0, 8, 6, 5, 9, 2)
                ))
                .registerMonster(DarkMage::new);

        // Предметы: оружие, броня, зелья, свитки магии
        reg.registerItem(() -> new Weapon("Короткий стальной меч", 2, 2, 4))
                .registerItem(() -> new Weapon("Боевой топор", 3, 3, 6))
                .registerItem(() -> new ArmorItem("Кожаный доспех", 2, 2))
                .registerItem(() -> new ArmorItem("Кольчуга стража", 3, 4))
                .registerItem(() -> new Potion("Зелье лечения", new HealEffect(25)))
                .registerItem(() -> new Potion("Зелье маны", new RestoreManaEffect(15)))
                .registerItem(() -> new MagicScroll("Свиток огненного шара", 10, new FireballEffect(18)))
                .registerItem(() -> new MagicScroll("Свиток боевого клича", 8, new BuffAttackEffect(2, 2)));

        // Полиморфные замки (кроме KeyLock, который создаётся парой с KeyItem)
        reg.registerLock(() -> new StrengthLock(8))
                .registerLock(() -> new MagicLock(10))
                .registerLock(() -> new RiddleLock("Без окон, без дверей, полна горница людей. Что это?", "огурец"))
                .registerLock(() -> new RiddleLock("Что всегда идёт, но никогда не приходит?", "время"));

        return reg;
    }

    @Override
    public String getThemeName() {
        return "Классическое подземелье";
    }

    @Override
    public Room createRoom(int id, Random random) {
        RoomTemplate template = ROOM_TEMPLATES.get(random.nextInt(ROOM_TEMPLATES.size()));
        return new Room(id, template.title() + " #" + id, template.description());
    }

    @Override
    public Door createDoor(
            Room roomA,
            Room roomB,
            Direction directionFromA,
            Lock lock,
            Random random
    ) {
        String doorName = DOOR_NAMES.get(random.nextInt(DOOR_NAMES.size()));
        return new Door(doorName, roomA, roomB, directionFromA, lock);
    }

    @Override
    public Portal createPortal() {
        return new Portal(
                "сияющий портал",
                "В центре комнаты парит переливающийся лазурный вихрь — выход из лабиринта!"
        );
    }

    @Override
    public Optional<Monster> createMonster(Random random) {
        return registry.createRandomMonster(random);
    }

    @Override
    public Optional<Item> createItem(Random random) {
        return registry.createRandomItem(random);
    }

    @Override
    public Optional<Lock> createNonKeyLock(Random random) {
        return registry.createRandomNonKeyLock(random);
    }

    @Override
    public KeyPair createKeyAndLock(int index) {
        String keyId = "key-" + index;
        String keyName = KEY_NAMES.get((index - 1) % KEY_NAMES.size()) + " #" + index;
        return new KeyPair(new KeyItem(keyId, keyName), new KeyLock(keyId, keyName));
    }

    @Override
    public ContentRegistry getRegistry() {
        return registry;
    }
}
