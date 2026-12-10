package com.egggame.battle.effect;

import com.egggame.battle.AbilityEffect;
import com.egggame.battle.BattleContext;
import com.egggame.battle.Combatant;

/**
 * Наносит урон в процентах от атаки пользователя.
 * Может промахиваться, игнорировать защиту и бить несколько раз.
 */
public class DamageEffect implements AbilityEffect {

    private final double attackPercent;
    private final boolean ignoreDefense;
    private final double missChancePercent;
    private final int hits;

    public DamageEffect(double attackPercent) {
        this(attackPercent, false, 0, 1);
    }

    public DamageEffect(double attackPercent, boolean ignoreDefense) {
        this(attackPercent, ignoreDefense, 0, 1);
    }

    public DamageEffect(double attackPercent, boolean ignoreDefense, double missChancePercent, int hits) {
        this.attackPercent = attackPercent;
        this.ignoreDefense = ignoreDefense;
        this.missChancePercent = missChancePercent;
        this.hits = Math.max(1, hits);
    }

    @Override
    public void apply(BattleContext ctx, Combatant user, Combatant target) {
        if (!target.isAlive()) return;

        if (missChancePercent > 0 && ctx.chance(missChancePercent)) {
            ctx.log("• Промах!");
            return;
        }

        int totalDamage = 0;
        for (int i = 0; i < hits && target.isAlive(); i++) {
            totalDamage += ctx.dealAbilityDamage(user, target, attackPercent, ignoreDefense);
        }

        String damageText = hits > 1
                ? "• " + hits + " удара: всего " + totalDamage + " урона"
                : "• Урон: " + totalDamage;
        if (ignoreDefense) damageText += " (в обход защиты)";
        ctx.log(damageText);
    }
}
