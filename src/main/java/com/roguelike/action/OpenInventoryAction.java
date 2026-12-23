package com.roguelike.action;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.entity.Hero;
import com.roguelike.model.item.Consumable;
import com.roguelike.model.item.Equippable;
import com.roguelike.model.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Команда открытия инвентаря: использует pattern matching в switch (Java 21)
 * для определения доступного действия с каждым предметом.
 */
public class OpenInventoryAction implements Action {
    @Override
    public String getLabel() {
        return "Открыть инвентарь";
    }

    @Override
    public void execute(GameContext context) {
        Hero hero = context.getHero();
        List<Item> items = hero.getInventory();
        if (items.isEmpty()) {
            System.out.println("Ваш инвентарь пуст.");
            return;
        }

        System.out.println("=== Инвентарь ===");
        List<Action> itemActions = new ArrayList<>();
        for (Item item : List.copyOf(items)) {
            Action itemAction = switch (item) {
                case Equippable equippable -> Action.of(
                        "Экипировать: " + equippable.getName() + " (" + equippable.getDescription() + ")",
                        ctx -> equippable.equip(hero, ctx)
                );
                case Consumable consumable when consumable.canUseOutOfCombat() -> Action.of(
                        "Использовать: " + consumable.getName() + " (" + consumable.getDescription() + ")",
                        ctx -> {
                            if (consumable.use(ctx, hero)) {
                                hero.removeItem(consumable);
                            }
                        }
                );
                default -> Action.of(
                        "Осмотреть: " + item.getName() + " (" + item.getDescription() + ")",
                        ctx -> System.out.println(item.getName() + " — " + item.getDescription())
                );
            };
            itemActions.add(itemAction);
        }

        itemActions.add(Action.of("Закрыть инвентарь", ctx -> {}));
        context.chooseAction(itemActions).execute(context);
    }
}
