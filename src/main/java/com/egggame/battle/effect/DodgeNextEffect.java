package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Гарантирует уклонение от следующей атаки противника.
 */
public class DodgeNextEffect implements AbilityEffect {

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        user.queueDodgeNext();
        ctx.log("• Следующая атака врага промахнётся");
    }
}
