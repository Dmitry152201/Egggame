package com.egggame.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Состояние игрока: баланс, инкубатор и коллекция питомцев.
 */
public class Player {

    private final long telegramId;
    private final List<String> petIds = new ArrayList<>();
    private String username;
    private int eggs;
    private int coins;

    /** Время последнего получения ежедневного яйца; null — ещё не получал. */
    private LocalDateTime lastDailyAt;

    /** Время вылупления яйца; null — инкубатор пуст. */
    private LocalDateTime hatchReadyAt;

    /** Вид питомца в яйце; null — инкубатор пуст. */
    private String incubatingSpeciesId;

    public Player(long telegramId, String username) {
        this.telegramId = telegramId;
        this.username = username;
    }

    public long getTelegramId() {
        return telegramId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getEggs() {
        return eggs;
    }

    public void setEggs(int eggs) {
        this.eggs = eggs;
    }

    public void addEgg() {
        eggs++;
    }

    public void spendEgg() {
        eggs--;
    }

    public LocalDateTime getLastDailyAt() {
        return lastDailyAt;
    }

    public void setLastDailyAt(LocalDateTime lastDailyAt) {
        this.lastDailyAt = lastDailyAt;
    }

    public LocalDateTime getHatchReadyAt() {
        return hatchReadyAt;
    }

    public void setHatchReadyAt(LocalDateTime hatchReadyAt) {
        this.hatchReadyAt = hatchReadyAt;
    }

    public String getIncubatingSpeciesId() {
        return incubatingSpeciesId;
    }

    public void setIncubatingSpeciesId(String incubatingSpeciesId) {
        this.incubatingSpeciesId = incubatingSpeciesId;
    }

    public List<String> getPetIds() {
        return petIds;
    }

    public void addPetId(String petId) {
        petIds.add(petId);
    }

    public void removePetId(String petId) {
        petIds.remove(petId);
    }

    public boolean isIncubatorEmpty() {
        return hatchReadyAt == null;
    }

    public boolean isEggReady(LocalDateTime now) {
        return hatchReadyAt != null && !now.isBefore(hatchReadyAt);
    }

    /**
     * Проверяет, есть ли у игрока питомец данного вида.
     * ID питомца начинается с ID вида, поэтому дубликаты запрещаются по префиксу.
     */
    public boolean hasSpecies(String speciesId) {
        return petIds.stream()
                .anyMatch(petId -> petId.startsWith(speciesId + "_"));
    }

    public int getCoins() {
        return coins;
    }

    public void addCoins(int amount) {
        coins += amount;
    }

    public boolean spendCoins(int amount) {
        if (coins < amount) {
            return false;
        }
        coins -= amount;
        return true;
    }
}
