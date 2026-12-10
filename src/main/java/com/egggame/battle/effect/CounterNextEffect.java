package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Готовит контратаку на следующую атаку противника.
 */
public class CounterNextEffect implements AbilityEffect {

    private final double attackPercent;

    public CounterNextEffect(double attackPercent) {
        this.attackPercent = attackPercent;
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        int damage = Math.max(1, (int) Math.round(user.effectiveAttack() * attackPercent / 100.0));
        user.queueCounter(damage);
        ctx.log("• Готов контратаковать (" + damage + ")");
    }
}
