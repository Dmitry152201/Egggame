package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Оглушает противника с заданным шансом.
 */
public class StunEffect implements AbilityEffect {

    private final int turns;
    private final double chancePercent;

    public StunEffect(int turns, double chancePercent) {
        this.turns = Math.max(1, turns);
        this.chancePercent = chancePercent;
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        if (!target.isAlive()) return;

        if (chancePercent >= 100 || ctx.chance(chancePercent)) {
            target.stun(turns);
            ctx.log("• Противник оглушён!");
        } else {
            ctx.log("• Оглушение не сработало.");
        }
    }
}
