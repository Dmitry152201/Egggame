package com.egggame.battle;

/**
 * Пассивная способность вида.
 * Пассивки, связанные с атакой, срабатывают только при обычной атаке;
 * уклонение, контратака и регенерация работают всегда.
 */
public interface Passive {

    /**
     * Перед нанесением урона обычной атакой пользователя.
     */
    default void onBasicAttack(BattleContext ctx, Combatant user, Combatant target, DamageEvent event) {
    }

    /**
     * После нанесения урона обычной атакой (вампиризм).
     */
    default void onAfterBasicAttack(BattleContext ctx, Combatant user, Combatant target, int damageDealt) {
    }

    /**
     * Перед получением урона защищающимся (уклонение).
     */
    default void onIncomingAttack(BattleContext ctx, Combatant defender, Combatant attacker, DamageEvent event) {
    }

    /**
     * После получения урона (контратака).
     */
    default void onAfterIncomingAttack(BattleContext ctx, Combatant defender, Combatant attacker,
                                       DamageEvent event, int damageTaken) {
    }

    /**
     * В начале хода владельца пассивки (регенерация).
     */
    default void onTurnStart(BattleContext ctx, Combatant self) {
    }
}
