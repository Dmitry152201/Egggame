package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Лечит пользователя на процент от максимального HP.
 */
public class HealEffect implements AbilityEffect {

    private final double maxHpPercent;

    public HealEffect(double maxHpPercent) {
        this.maxHpPercent = maxHpPercent;
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        int amount = Math.max(1, (int) Math.round(user.getMaxHp() * maxHpPercent / 100.0));
        int healed = user.heal(amount);
        ctx.log("• Восстановлено " + healed + " HP");
    }
}
