package com.roguelike.model.entity;

import com.roguelike.core.GameContext;

/**
 * Пример полиморфного монстра: если у мага хватает маны, он атакует
 * тёмным заклинанием, игнорирующим часть брони героя.
 */
public class DarkMage extends Monster {
    private static final int SPELL_COST = 8;

    public DarkMage() {
        super(
                "Тёмный чародей",
                "Фигура в истлевшем балахоне сжимает посох, мерцающий холодным фиолетовым светом.",
                new Stats(26, 24, 7, 5, 4, 6, 1)
        );
    }

    @Override
    public void performTurn(GameContext context, Hero target) {
        if (stats.getMp() >= SPELL_COST && context.getRandom().nextInt(100) < 60) {
            stats.spendMana(SPELL_COST);
            int damage = 7 + context.getRandom().nextInt(5);
            target.receiveDamage(damage);
            System.out.println(getName() + " выпускает сгусток тёмной энергии и наносит "
                    + damage + " магического урона! (Ваше HP: "
                    + target.getStats().getHp() + "/" + target.getStats().getMaxHp() + ")");
            return;
        }
        super.performTurn(context, target);
    }
}
