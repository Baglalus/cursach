package com.roguelike.model.world.lock;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.item.KeyItem;
import com.roguelike.model.world.Door;

import java.util.List;
import java.util.Optional;

/**
 * Замок, открываемый конкретным ключом (KeyItem) из инвентаря героя.
 */
public class KeyLock implements Lock {
    private final String keyId;
    private final String keyName;
    private boolean locked = true;

    public KeyLock(String keyId, String keyName) {
        this.keyId = keyId;
        this.keyName = keyName;
    }

    public String getKeyId() {
        return keyId;
    }

    public String getKeyName() {
        return keyName;
    }

    @Override
    public boolean isLocked() {
        return locked;
    }

    @Override
    public void unlock() {
        this.locked = false;
    }

    @Override
    public String getDescription() {
        return "заперто на замок (нужен «" + keyName + "»)";
    }

    @Override
    public List<Action> getUnlockActions(Door door, GameContext context) {
        if (!locked) {
            return List.of();
        }
        String dir = door.getDirectionLabelFrom(context.getCurrentRoom());
        return List.of(Action.of("Отпереть дверь (" + dir + ") — " + getDescription(), ctx -> {
            Optional<KeyItem> key = ctx.getHero().findKey(keyId);
            if (key.isPresent()) {
                ctx.getHero().removeItem(key.get());
                unlock();
                System.out.println("Вы вставляете «" + keyName + "» в замочную скважину. Замок со щелчком открывается!");
            } else {
                System.out.println("Дверь заперта. У вас нет нужного ключа («" + keyName + "»).");
            }
        }));
    }
}
