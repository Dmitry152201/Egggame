package com.egggame.model;

import java.util.List;

/**
 * Шаблон вида питомца: базовые статы, пассивка и видовая активная способность.
 */
public class Species {
    private final String id;
    private final String name;
    private final Rarity rarity;
    private final String description;
    private final String imagePath;
    private final List<String> availableTraits;

    private final int baseHp;
    private final int baseAttack;
    private final int baseDefense;

    private final String passiveName;
    private final String passiveDescription;

    /** ID способности из каталога {@code Abilities}. */
    private final String activeAbilityId;

    /**
     * Конструктор без видовой активной способности.
     */
    public Species(String id, String name, Rarity rarity, String description, String imagePath,
                   List<String> availableTraits, int baseHp, int baseAttack, int baseDefense,
                   String passiveName, String passiveDescription) {
        this(id, name, rarity, description, imagePath, availableTraits,
                baseHp, baseAttack, baseDefense, passiveName, passiveDescription, null);
    }

    public Species(String id, String name, Rarity rarity, String description, String imagePath,
                   List<String> availableTraits, int baseHp, int baseAttack, int baseDefense,
                   String passiveName, String passiveDescription, String activeAbilityId) {
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.description = description;
        this.imagePath = imagePath;
        this.availableTraits = availableTraits;
        this.baseHp = baseHp;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.passiveName = passiveName;
        this.passiveDescription = passiveDescription;
        this.activeAbilityId = activeAbilityId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public List<String> getAvailableTraits() {
        return availableTraits;
    }

    public int getBaseHp() {
        return baseHp;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getBaseDefense() {
        return baseDefense;
    }

    public String getPassiveName() {
        return passiveName;
    }

    public String getPassiveDescription() {
        return passiveDescription;
    }

    public String getActiveAbilityId() {
        return activeAbilityId;
    }

    public boolean hasPassive() {
        return passiveName != null && !passiveName.isEmpty();
    }

    public boolean hasActiveAbility() {
        return activeAbilityId != null && !activeAbilityId.isEmpty();
    }
}
