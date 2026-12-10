package com.egggame.model;

/**
 * Редкость питомца: шанс выпадения и базовая цена продажи.
 */
public enum Rarity {

    COMMON("⚪ Обычный", 60, 10),
    RARE("🔵 Редкий", 25, 30),
    EPIC("🟣 Эпический", 10, 100),
    LEGENDARY("🟡 Легендарный", 5, 300);

    private final String displayName;
    private final int dropChancePercent;
    private final int baseSellPrice;

    Rarity(String displayName, int dropChancePercent, int baseSellPrice) {
        this.displayName = displayName;
        this.dropChancePercent = dropChancePercent;
        this.baseSellPrice = baseSellPrice;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDropChancePercent() {
        return dropChancePercent;
    }

    public int getBaseSellPrice() {
        return baseSellPrice;
    }
}
