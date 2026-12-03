package com.egggame.model;

/**
 * Редкость питомца.
 * Определяет базовый шанс выпадения из яйца и отображаемое
 * имя с эмодзи для сообщений бота.
 */
public enum Rarity {

    /**
     * Обычный питомец, самый частый дроп
     */
<<<<<<< HEAD
    COMMON("⚪ Обычный", 60),
=======
    COMMON("⚪ Обычный", 60, 10),
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a

    /**
     * Редкий питомец
     */
<<<<<<< HEAD
    RARE("🔵 Редкий", 25),
=======
    RARE("🔵 Редкий", 25, 30),
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a

    /**
     * Эпический питомец
     */
<<<<<<< HEAD
    EPIC("🟣 Эпический", 10),
=======
    EPIC("🟣 Эпический", 10, 100),
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a

    /**
     * Легендарный питомец, самый редкий дроп
     */
<<<<<<< HEAD
    LEGENDARY("🟡 Легендарный", 5);
=======
    LEGENDARY("🟡 Легендарный", 5, 300);
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a

    /**
     * Отображаемое имя редкости для игрока
     */
    private final String displayName;

    /**
     * Базовый шанс выпадения в процентах
     */
    private final int dropChancePercent;

    private final int baseSellPrice;

    /**
     * Создаёт уровень редкости.
     *
     * @param displayName       имя редкости для игрока
     * @param dropChancePercent базовый шанс выпадения в процентах
     */
    Rarity(String displayName, int dropChancePercent, int baseSellPrice) {
        this.displayName = displayName;
        this.dropChancePercent = dropChancePercent;
        this.baseSellPrice = baseSellPrice;
    }

    /**
     * Возвращает имя редкости для показа игроку.
     *
     * @return имя с эмодзи, например "🔵 Редкий"
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Возвращает базовый шанс выпадения редкости в процентах.
     *
     * @return шанс в процентах (0..100)
     */
    public int getDropChancePercent() {
        return dropChancePercent;
    }

    public int getBaseSellPrice() { return baseSellPrice; }
}