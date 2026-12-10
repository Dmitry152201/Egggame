package com.egggame.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Конкретный питомец игрока: характеристики, состояние и активные способности.
 */
public class Pet {

    private final String id;
    private final long ownerId;
    private final String speciesId;
    private final LocalDateTime obtainedAt;
    private final List<String> traits;

    /** ID активных способностей: одна видовая и, возможно, одна общая. */
    private List<String> abilityIds;

    private String name;
    private int level;
    private int satiety;
    private int happiness;
    private LocalDateTime lastPatAt;
    private LocalDateTime lastUpdatedAt;
    private int experience;
    private int maxHp;
    private int currentHp;
    private int attack;
    private int defense;
    private LocalDateTime arenaEndTime;
    private int arenaHours;

    public Pet(String id, long ownerId, Species species, String name, LocalDateTime obtainedAt,
               List<String> traits, List<String> abilityIds) {
        this.id = id;
        this.ownerId = ownerId;
        this.speciesId = species.getId();
        this.name = name;
        this.level = 1;
        this.obtainedAt = obtainedAt;
        this.traits = new ArrayList<>(traits);
        this.abilityIds = new ArrayList<>(abilityIds);

        this.satiety = 50;
        this.happiness = 50;
        this.lastUpdatedAt = LocalDateTime.now();

        this.experience = 0;
        recalculateStats(species);
        this.currentHp = this.maxHp;
    }

    public Pet(String id, long ownerId, Species species, String name, LocalDateTime obtainedAt,
               List<String> traits) {
        this(id, ownerId, species, name, obtainedAt, traits, new ArrayList<>());
    }

    /**
     * Пересчитывает характеристики по уровню и базовым статам вида.
     */
    public void recalculateStats(Species species) {
        this.maxHp = species.getBaseHp() + (level - 1) * 10;
        this.attack = species.getBaseAttack() + (level - 1) * 5;
        this.defense = species.getBaseDefense() + (level - 1) * 2;
    }

    public boolean isOnArena() {
        return arenaEndTime != null && LocalDateTime.now().isBefore(arenaEndTime);
    }

    public String getId() {
        return id;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public String getSpeciesId() {
        return speciesId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public LocalDateTime getObtainedAt() {
        return obtainedAt;
    }

    public int getSatiety() {
        return satiety;
    }

    public void setSatiety(int satiety) {
        this.satiety = Math.max(0, Math.min(100, satiety));
    }

    public int getHappiness() {
        return happiness;
    }

    public void setHappiness(int happiness) {
        this.happiness = Math.max(0, Math.min(100, happiness));
    }

    public List<String> getTraits() {
        return traits;
    }

    /**
     * Возвращает способности питомца.
     * Старые сохранения могли не содержать это поле, поэтому null заменяется пустым списком.
     */
    public List<String> getAbilityIds() {
        if (abilityIds == null) {
            abilityIds = new ArrayList<>();
        }
        return abilityIds;
    }

    public void setAbilityIds(List<String> abilityIds) {
        this.abilityIds = abilityIds == null ? new ArrayList<>() : new ArrayList<>(abilityIds);
    }

    public void addAbility(String abilityId) {
        if (abilityId == null || abilityId.isEmpty()) {
            return;
        }
        if (!getAbilityIds().contains(abilityId)) {
            abilityIds.add(abilityId);
        }
    }

    public LocalDateTime getLastPatAt() {
        return lastPatAt;
    }

    public void setLastPatAt(LocalDateTime lastPatAt) {
        this.lastPatAt = lastPatAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public void setCurrentHp(int currentHp) {
        this.currentHp = Math.max(0, Math.min(maxHp, currentHp));
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public LocalDateTime getArenaEndTime() {
        return arenaEndTime;
    }

    public void setArenaEndTime(LocalDateTime arenaEndTime) {
        this.arenaEndTime = arenaEndTime;
    }

    public int getArenaHours() {
        return arenaHours;
    }

    public void setArenaHours(int arenaHours) {
        this.arenaHours = arenaHours;
    }
}
