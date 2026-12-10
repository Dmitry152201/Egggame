package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Плата за способность: пользователь теряет часть собственного HP.
 */
public class SelfDamageEffect implements AbilityEffect {

    private final double maxHpPercent;

    public SelfDamageEffect(double maxHpPercent) {
        this.maxHpPercent = maxHpPercent;
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        int amount = Math.max(1, (int) Math.round(user.getMaxHp() * maxHpPercent / 100.0));
        // Питомец не может убить себя способностью — оставляем минимум 1 HP.
        int allowed = Math.max(0, user.getHp() - 1);
        int dealt = user.takeDamage(Math.min(amount, allowed));
        ctx.log("• Плата: " + dealt + " HP");
    }
}
