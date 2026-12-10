package com.egggame.battle;

/**
 * Активная способность питомца. Используется по выбору игрока
 * и не имеет перезарядки.
 */
public interface ActiveAbility {

    String id();

    String name();

    String description();

    /**
     * Применяет способность.
     *
     * @param ctx    контекст хода
     * @param user   питомец
     * @param target противник
     */
    void use(BattleContext ctx, Combatant user, Combatant target);
}
