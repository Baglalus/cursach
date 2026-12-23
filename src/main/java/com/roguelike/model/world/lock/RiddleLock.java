package com.roguelike.model.world.lock;

import com.roguelike.core.Action;
import com.roguelike.core.GameContext;
import com.roguelike.model.world.Door;

import java.util.List;

/**
 * Замок с загадкой: дверь открывается после правильного ответа игрока.
 */
public class RiddleLock implements Lock {
    private final String riddle;
    private final String expectedAnswer;
    private boolean locked = true;

    public RiddleLock(String riddle, String expectedAnswer) {
        this.riddle = riddle;
        this.expectedAnswer = expectedAnswer.trim().toLowerCase();
    }

    public String getRiddle() {
        return riddle;
    }

    public String getExpectedAnswer() {
        return expectedAnswer;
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
        return "заперто древней загадкой";
    }

    @Override
    public List<Action> getUnlockActions(Door door, GameContext context) {
        if (!locked) {
            return List.of();
        }
        String dir = door.getDirectionLabelFrom(context.getCurrentRoom());
        return List.of(Action.of("Разгадать загадку на двери (" + dir + ")", ctx -> {
            System.out.println("На двери высечена загадка: «" + riddle + "»");
            String answer = ctx.readLine("Ваш ответ> ").trim().toLowerCase();
            if (answer.equals(expectedAnswer)) {
                unlock();
                System.out.println("Каменные засовы с грохотом отъезжают в стороны. Верный ответ! Дверь открыта.");
            } else {
                System.out.println("Ничего не происходит. Похоже, ответ неверный — попробуйте снова позже.");
            }
        }));
    }
}
