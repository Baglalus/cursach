package com.roguelike.model.item;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.core.Interactable;

import java.util.List;

/**
 * Адаптер-обёртка, позволяющий любому предмету лежать в комнате как Interactable.
 */
public class ItemPickup implements Interactable {
    private final Item item;
    private boolean pickedUp = false;

    public ItemPickup(Item item) {
        this.item = item;
    }

    public Item getItem() {
        return item;
    }

    @Override
    public String getName() {
        return item.getName();
    }

    @Override
    public String getDescription() {
        return "На полу лежит предмет: " + item.getName() + " — " + item.getDescription();
    }

    @Override
    public boolean isActive() {
        return !pickedUp;
    }

    @Override
    public List<Action> getActions(GameContext context) {
        if (pickedUp) {
            return List.of();
        }
        return List.of(Action.of(
                "Подобрать: " + item.getName() + " (" + item.getDescription() + ")",
                ctx -> {
                    ctx.getHero().addItem(item);
                    pickedUp = true;
                    System.out.println("Вы подобрали: " + item.getName() + ".");
                }
        ));
    }
}
