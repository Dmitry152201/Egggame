package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Делает следующую атаку противника сильнее (негативный побочный эффект способности).
 */
public class OutgoingBonusEffect implements AbilityEffect {

    private final double multiplier;

    public OutgoingBonusEffect(double multiplier) {
        this.multiplier = Math.max(1.0, multiplier);
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        target.applyNextOutgoingAttackBonus(multiplier);
        ctx.log("• Враг разъярён: его следующая атака +"
                + Math.round((multiplier - 1) * 100) + "%");
    }
}
