package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Отражает следующий удар противника, нанося ему урон в процентах от атаки пользователя.
 */
public class ReflectNextEffect implements AbilityEffect {

    private final double attackPercent;

    public ReflectNextEffect(double attackPercent) {
        this.attackPercent = attackPercent;
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        int damage = Math.max(1, (int) Math.round(user.effectiveAttack() * attackPercent / 100.0));
        user.queueReflect(damage);
        ctx.log("• Следующая атака врага будет отражена (" + damage + ")");
    }
}
