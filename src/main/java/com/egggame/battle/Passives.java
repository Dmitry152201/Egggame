package com.egggame.battle;

import java.util.HashMap;
import java.util.Map;

/**
 * Реестр пассивных способностей по id вида питомца.
 * Каждая пассивка — отдельная стратегия, реализующая {@link Passive}.
 */
public final class Passives {

    private static final Passive NONE = new Passive() {
    };

    private static final Map<String, Passive> BY_SPECIES = new HashMap<>();

    static {
        BY_SPECIES.put("cheese_mouse", new DodgePassive(10, "Чуткий слух"));
        BY_SPECIES.put("cat_fisherman", new DodgePassive(20, "Хладнокровие"));
        BY_SPECIES.put("penguin_aristocrat", new DoubleDamagePassive(20, "Светский лев"));
        BY_SPECIES.put("wasp_bartender", new CounterPassive(15, 50, "Пчелиный характер"));
        BY_SPECIES.put("shadow_bat", new InstakillPassive(3, "Ваншот"));
        BY_SPECIES.put("mantis_monk", new CounterPassive(20, 50, "Стойка богомола"));
        BY_SPECIES.put("spiky_beast", new VampirismPassive(30, 50, "Вампиризм"));
        BY_SPECIES.put("star_jester", new RegenPassive(5));
        BY_SPECIES.put("horned_chancellor", new AttackDebuffPassive(20, 0.85, "Цепи долга"));
        BY_SPECIES.put("city_master", new StunPassive(25, "Волшебная трость"));
    }

    private Passives() {
    }

    public static Passive forSpecies(String speciesId) {
        return BY_SPECIES.getOrDefault(speciesId, NONE);
    }

    // --- Реализации ---

    private record DodgePassive(int chancePercent, String passiveName) implements Passive {
        @Override
        public void onIncomingAttack(BattleContext ctx, Combatant defender, Combatant attacker, DamageEvent event) {
            if (ctx.chance(chancePercent)) {
                event.cancel(passiveName);
            }
        }
    }

    private record DoubleDamagePassive(int chancePercent, String passiveName) implements Passive {
        @Override
        public void onBasicAttack(BattleContext ctx, Combatant user, Combatant target, DamageEvent event) {
            if (ctx.chance(chancePercent)) {
                event.multiply(2, passiveName);
            }
        }
    }

    private record InstakillPassive(int chancePercent, String passiveName) implements Passive {
        @Override
        public void onBasicAttack(BattleContext ctx, Combatant user, Combatant target, DamageEvent event) {
            if (ctx.chance(chancePercent)) {
                event.instakill(passiveName);
            }
        }
    }

    private record StunPassive(int chancePercent, String passiveName) implements Passive {
        @Override
        public void onBasicAttack(BattleContext ctx, Combatant user, Combatant target, DamageEvent event) {
            if (ctx.chance(chancePercent)) {
                target.stun(1);
                event.addNote(passiveName + ": оглушение");
            }
        }
    }

    private record AttackDebuffPassive(int chancePercent, double multiplier, String passiveName) implements Passive {
        @Override
        public void onBasicAttack(BattleContext ctx, Combatant user, Combatant target, DamageEvent event) {
            if (!target.hasAttackDebuff() && ctx.chance(chancePercent)) {
                target.applyAttackDebuff(multiplier);
                event.addNote(passiveName + ": атака врага -15%");
            }
        }
    }

    private record VampirismPassive(int chancePercent, int stealPercent, String passiveName) implements Passive {
        @Override
        public void onAfterBasicAttack(BattleContext ctx, Combatant user, Combatant target, int damageDealt) {
            if (damageDealt <= 0 || !ctx.chance(chancePercent)) return;
            int heal = Math.max(1, damageDealt * stealPercent / 100);
            int healed = user.heal(heal);
            if (healed > 0) {
                ctx.log("• " + passiveName + ": +" + healed + " HP");
            }
        }
    }

    private record CounterPassive(int chancePercent, int attackPercent, String passiveName) implements Passive {
        @Override
        public void onAfterIncomingAttack(BattleContext ctx, Combatant defender, Combatant attacker,
                                          DamageEvent event, int damageTaken) {
            if (!defender.isAlive()) return;
            // Контратака — атакующая пассивка: работает только если игрок выбрал «Атаку».
            if (!ctx.wasBasicAttackUsed() || event.isCancelled() || !ctx.chance(chancePercent)) return;
            int counter = Math.max(1, defender.effectiveAttack() * attackPercent / 100);
            int dealt = attacker.takeDamage(counter);
            ctx.log("• " + passiveName + ": контратака на " + dealt + " урона");
        }
    }

    private record RegenPassive(int hpPerTurn) implements Passive {
        @Override
        public void onTurnStart(BattleContext ctx, Combatant self) {
            int healed = self.heal(hpPerTurn);
            if (healed > 0) {
                ctx.log("• Звёздная регенерация: +" + healed + " HP");
            }
        }
    }
}
