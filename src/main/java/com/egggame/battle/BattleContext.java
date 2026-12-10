package com.egggame.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Контекст одного хода: генератор случайных чисел и журнал событий.
 * Способности и пассивки используют его для расчёта урона и записи лога.
 */
public class BattleContext {

    private final Random random;
    private final List<String> log = new ArrayList<>();
    private boolean basicAttackUsed;

    public BattleContext(Random random) {
        this.random = random;
    }

    /**
     * Отмечает, что в этом ходу игрок выбрал обычную атаку.
     * Нужно пассивкам-контратакам: они срабатывают только в атакующей стойке.
     */
    public void markBasicAttackUsed() {
        this.basicAttackUsed = true;
    }

    public boolean wasBasicAttackUsed() {
        return basicAttackUsed;
    }

    public boolean chance(double percent) {
        return random.nextDouble() * 100.0 < percent;
    }

    public int randomInt(int bound) {
        return random.nextInt(bound);
    }

    public void log(String line) {
        log.add(line);
    }

    public List<String> logs() {
        return log;
    }

    /**
     * Рассчитывает и наносит урон.
     *
     * @param attacker      атакующий
     * @param defender      защищающийся
     * @param rawAttack     сила атаки до вычета защиты
     * @param ignoreDefense true — защита игнорируется
     * @return фактически нанесённый урон
     */
    public int dealDamage(Combatant attacker, Combatant defender, int rawAttack, boolean ignoreDefense) {
        double multiplier = attacker.consumeOutgoingAttackBonus();
        int raw = (int) Math.round(rawAttack * multiplier);
        int finalDamage = ignoreDefense
                ? Math.max(1, raw)
                : Math.max(1, raw - defender.effectiveDefense());
        return defender.takeDamage(finalDamage);
    }

    /**
     * Урон от способности в процентах от атаки пользователя.
     */
    public int dealAbilityDamage(Combatant user, Combatant target, double attackPercent, boolean ignoreDefense) {
        int raw = (int) Math.round(user.effectiveAttack() * attackPercent / 100.0);
        return dealDamage(user, target, raw, ignoreDefense);
    }
}
