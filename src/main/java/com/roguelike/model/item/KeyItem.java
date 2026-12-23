package com.roguelike.model.item;

public record KeyItem(String keyId, String name) implements Item {
    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Ключ, отпирающий подходящий замок (" + name + ")";
    }
}
