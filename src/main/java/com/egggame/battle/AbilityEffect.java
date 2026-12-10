package com.egggame.battle;

/**
 * Один атомарный эффект активной способности.
 * Из набора эффектов собираются составные способности (паттерн «Композит»).
 */
public interface AbilityEffect {

    /**
     * Применяет эффект.
     *
     * @param ctx    контекст хода
     * @param user   тот, кто использует способность
     * @param target противник
     */
    void apply(BattleContext ctx, Combatant user, Combatant target);
}
