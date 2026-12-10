package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Накладывает периодический урон (яд, ожог) на противника.
 * Урон рассчитывается от максимального HP цели.
 */
public class DotEffect implements AbilityEffect {

    private final String name;
    private final int turns;
    private final double maxHpPercent;

    public DotEffect(String name, int turns, double maxHpPercent) {
        this.name = name;
        this.turns = turns;
        this.maxHpPercent = maxHpPercent;
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        if (!target.isAlive()) return;
        int damage = Math.max(1, (int) Math.round(target.getMaxHp() * maxHpPercent / 100.0));
        target.addDot(name, turns, damage);
        ctx.log("• " + name + ": " + damage + " урона в ход, " + turns + " хода");
    }
}
