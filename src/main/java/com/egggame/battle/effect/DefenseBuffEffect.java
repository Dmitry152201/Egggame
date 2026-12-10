package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Временно усиливает защиту пользователя.
 */
public class DefenseBuffEffect implements AbilityEffect {

    private final int turns;
    private final double multiplier;

    public DefenseBuffEffect(int turns, double multiplier) {
        this.turns = Math.max(1, turns);
        this.multiplier = Math.max(1.0, multiplier);
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        user.applyDefenseBuff(turns, multiplier);
        ctx.log("• Защита +" + Math.round((multiplier - 1) * 100) + "% на " + turns + " хода");
    }
}
