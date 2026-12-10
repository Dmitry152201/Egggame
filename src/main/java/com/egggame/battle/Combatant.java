package com.egggame.battle;

import java.util.ArrayList;
import java.util.List;

/**
 * Боевое состояние одного участника боя (питомца или противника).
 * Хранит HP, статы и наложенные эффекты: оглушение, яд/ожог,
 * уклонение, отражение, контратаку, баффы и дебаффы.
 */
public class Combatant {

    /**
     * Эффект периодического урона (яд, ожог).
     */
    public record Dot(String name, int turns, int damage) {
    }

    /**
     * Результат тика периодического урона.
     */
    public record DotTick(String name, int damage) {
    }

    private final String name;
    private final int maxHp;
    private final int attack;
    private final int defense;

    private int hp;

    private int stunTurns;
    private final List<Dot> dots = new ArrayList<>();

    private boolean dodgeNext;
    private boolean reflectNext;
    private int reflectDamage;

    private boolean counterNext;
    private int counterDamage;

    private int defenseBuffTurns;
    private double defenseBuffMultiplier = 1.0;

    private double nextOutgoingAttackMultiplier = 1.0;
    private double attackDebuffMultiplier = 1.0;

    private int regenPerTurn;

    public Combatant(String name, int maxHp, int attack, int defense) {
        this(name, maxHp, attack, defense, maxHp);
    }

    public Combatant(String name, int maxHp, int attack, int defense, int currentHp) {
        this.name = name;
        this.maxHp = Math.max(1, maxHp);
        this.hp = Math.max(1, Math.min(this.maxHp, currentHp));
        this.attack = Math.max(1, attack);
        this.defense = Math.max(0, defense);
    }

    public String getName() {
        return name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHp() {
        return hp;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public int getBaseAttack() {
        return attack;
    }

    public int getBaseDefense() {
        return defense;
    }

    /**
     * Атака с учётом постоянного дебаффа (например, «Цепи долга»).
     */
    public int effectiveAttack() {
        return Math.max(1, (int) Math.round(attack * attackDebuffMultiplier));
    }

    /**
     * Защита с учётом временного баффа (например, «Скорлупная броня»).
     */
    public int effectiveDefense() {
        double value = defense;
        if (defenseBuffTurns > 0) {
            value *= defenseBuffMultiplier;
        }
        return Math.max(0, (int) Math.round(value));
    }

    public int takeDamage(int amount) {
        int dealt = Math.min(hp, Math.max(0, amount));
        hp -= dealt;
        return dealt;
    }

    public void kill() {
        hp = 0;
    }

    public int heal(int amount) {
        int before = hp;
        hp = Math.min(maxHp, hp + Math.max(0, amount));
        return hp - before;
    }

    // --- Оглушение ---

    public void stun(int turns) {
        this.stunTurns = Math.max(this.stunTurns, turns);
    }

    public boolean isStunned() {
        return stunTurns > 0;
    }

    public void consumeStunTurn() {
        if (stunTurns > 0) stunTurns--;
    }

    // --- Периодический урон ---

    public void addDot(String dotName, int turns, int damagePerTurn) {
        for (int i = 0; i < dots.size(); i++) {
            Dot existing = dots.get(i);
            if (existing.name().equals(dotName)) {
                dots.set(i, new Dot(dotName, Math.max(existing.turns(), turns),
                        Math.max(existing.damage(), damagePerTurn)));
                return;
            }
        }
        dots.add(new Dot(dotName, turns, damagePerTurn));
    }

    public List<DotTick> tickDots() {
        List<DotTick> ticks = new ArrayList<>();
        for (int i = 0; i < dots.size(); i++) {
            Dot dot = dots.get(i);
            int dealt = takeDamage(dot.damage());
            ticks.add(new DotTick(dot.name(), dealt));
            if (dot.turns() <= 1) {
                dots.remove(i);
                i--;
            } else {
                dots.set(i, new Dot(dot.name(), dot.turns() - 1, dot.damage()));
            }
        }
        return ticks;
    }

    // --- Уклонение / отражение / контратака ---

    public void queueDodgeNext() {
        dodgeNext = true;
    }

    public boolean consumeDodgeNext() {
        if (!dodgeNext) return false;
        dodgeNext = false;
        return true;
    }

    public void queueReflect(int damage) {
        reflectNext = true;
        reflectDamage = damage;
    }

    public boolean hasReflectNext() {
        return reflectNext;
    }

    public int consumeReflectDamage() {
        if (!reflectNext) return 0;
        reflectNext = false;
        int damage = reflectDamage;
        reflectDamage = 0;
        return damage;
    }

    public void queueCounter(int damage) {
        counterNext = true;
        counterDamage = damage;
    }

    public int consumeCounterDamage() {
        if (!counterNext) return 0;
        counterNext = false;
        int damage = counterDamage;
        counterDamage = 0;
        return damage;
    }

    // --- Баффы / дебаффы ---

    public void applyDefenseBuff(int turns, double multiplier) {
        this.defenseBuffTurns = Math.max(this.defenseBuffTurns, turns);
        this.defenseBuffMultiplier = Math.max(this.defenseBuffMultiplier, multiplier);
    }

    public void tickBuffs() {
        if (defenseBuffTurns > 0) {
            defenseBuffTurns--;
            if (defenseBuffTurns == 0) {
                defenseBuffMultiplier = 1.0;
            }
        }
    }

    /**
     * Постоянный дебафф атаки. Не стакается: повторное применение игнорируется.
     */
    public void applyAttackDebuff(double multiplier) {
        if (attackDebuffMultiplier == 1.0) {
            attackDebuffMultiplier = multiplier;
        }
    }

    public boolean hasAttackDebuff() {
        return attackDebuffMultiplier != 1.0;
    }

    /**
     * Усиление следующей исходящей атаки (например, разъярённый враг).
     */
    public void applyNextOutgoingAttackBonus(double multiplier) {
        this.nextOutgoingAttackMultiplier = multiplier;
    }

    /**
     * Забирает накопленный бонус следующей атаки.
     */
    public double consumeOutgoingAttackBonus() {
        double value = nextOutgoingAttackMultiplier;
        nextOutgoingAttackMultiplier = 1.0;
        return value;
    }

    public void setRegenPerTurn(int amount) {
        this.regenPerTurn = amount;
    }

    public int getRegenPerTurn() {
        return regenPerTurn;
    }

    public double getDefenseBuffMultiplier() {
        return defenseBuffMultiplier;
    }

    public int getDefenseBuffTurns() {
        return defenseBuffTurns;
    }

    /**
     * Короткое описание активных эффектов для боевого сообщения.
     */
    public List<String> statusDescriptions() {
        List<String> result = new ArrayList<>();
        if (stunTurns > 0) result.add("🌀 оглушён (" + stunTurns + ")");
        for (Dot dot : dots) {
            result.add("☠ " + dot.name() + " (" + dot.turns() + ")");
        }
        if (defenseBuffTurns > 0) {
            result.add("🛡 защита +" + Math.round((defenseBuffMultiplier - 1) * 100)
                    + "% (" + defenseBuffTurns + ")");
        }
        if (dodgeNext) result.add("💨 готов уклониться");
        if (reflectNext) result.add("🪞 готов отразить");
        if (counterNext) result.add("⚡ готов контратаковать");
        if (attackDebuffMultiplier != 1.0) result.add("📉 атака снижена");
        return result;
    }
}
