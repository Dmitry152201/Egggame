package com.egggame.service;

import com.egggame.config.GameConfig;
import com.egggame.data.SpeciesData;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.model.Rarity;
import com.egggame.model.Species;
import com.egggame.storage.PetStorage;

import java.time.Duration;
import java.time.LocalDateTime;
<<<<<<< HEAD
import java.util.*;
import java.util.stream.Collectors;

public class PetService {
=======
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Сервис создания питомцев, случайного выбора вида и обновления их статов.
 * Реализует логику "лототрона" и фоновую механику голода.
 */
public class PetService {

>>>>>>> origin/main
    private final Random random = new Random();
    private final SpeciesData speciesData;
    private final PetStorage petStorage;
    private final GameConfig config;

<<<<<<< HEAD
    public PetService(SpeciesData speciesData, PetStorage petStorage, GameConfig config) {
=======
    /** Общий пул черт характера для всех питомцев */
    private static final List<String> ALL_TRAITS = List.of(
            "Обжора", "Соня", "Быстрый", "Трусливый", "Верный",
            "Хитрый", "Громкий", "Любит греться на солнце",
            "Боится громких звуков", "Запасливый", "Любопытный", "Ленивый", "Гей"
    );

    public PetService(SpeciesData speciesData, PetStorage petStorage) {
>>>>>>> origin/main
        this.speciesData = speciesData;
        this.petStorage = petStorage;
        this.config = config;
    }

    public Species chooseRandomSpecies(Player player) {
<<<<<<< HEAD
        List<Species> available = speciesData.getAllSpecies().stream().filter(s -> !player.hasSpecies(s.getId())).collect(Collectors.toList());
        if (available.isEmpty()) return null;
        Map<Rarity, List<Species>> byRarity = available.stream().collect(Collectors.groupingBy(Species::getRarity));
        int totalWeight = byRarity.keySet().stream().mapToInt(Rarity::getDropChancePercent).sum();
=======
        List<Species> available = speciesData.getAllSpecies().stream()
                .filter(s -> !player.hasSpecies(s.getId()))
                .collect(Collectors.toList());

        if (available.isEmpty()) return null;

        Map<Rarity, List<Species>> byRarity = available.stream()
                .collect(Collectors.groupingBy(Species::getRarity));

        int totalWeight = byRarity.keySet().stream()
                .mapToInt(Rarity::getDropChancePercent)
                .sum();

>>>>>>> origin/main
        int roll = random.nextInt(totalWeight);
        Rarity target = null;
        for (Rarity r : byRarity.keySet()) {
            roll -= r.getDropChancePercent();
            if (roll < 0) {
                target = r;
                break;
            }
        }
<<<<<<< HEAD
        return byRarity.get(target).get(random.nextInt(byRarity.get(target).size()));
    }

    public Pet createPet(Player player, String speciesId) {
        Species species = getSpecies(speciesId);
        List<Pet> currentPets = getPlayerPets(player);
        String defaultName = species.getName() + " #" + (currentPets.size() + 1);

        List<String> traits = new ArrayList<>();
        List<String> availableTraits = species.getAvailableTraits();
        if (availableTraits != null && !availableTraits.isEmpty()) {
            List<String> shuffled = new ArrayList<>(availableTraits);
            Collections.shuffle(shuffled);
            traits.addAll(shuffled.subList(0, Math.min(2, shuffled.size())));
        }
        Pet pet = petStorage.createPet(player.getTelegramId(), species, defaultName, traits);
=======

        List<Species> pool = byRarity.get(target);
        return pool.get(random.nextInt(pool.size()));
    }

    public Pet createPet(Player player, String speciesId) {
        List<String> shuffled = new ArrayList<>(ALL_TRAITS);
        Collections.shuffle(shuffled);
        List<String> traits = shuffled.subList(0, 2);

        Pet pet = petStorage.createPet(player.getTelegramId(), speciesId, traits);
>>>>>>> origin/main
        player.addPetId(pet.getId());
        return pet;
    }

    public Pet findPet(Player player, String query) {
        List<Pet> pets = getPlayerPets(player);
<<<<<<< HEAD
        for (Pet pet : pets) if (pet.getId().equalsIgnoreCase(query)) return pet;
        String cleanQuery = query.startsWith("#") ? query.substring(1) : query;
        try {
            int index = Integer.parseInt(cleanQuery);
            if (index > 0 && index <= pets.size()) return pets.get(index - 1);
        } catch (NumberFormatException ignored) {
        }
        for (Pet pet : pets) if (pet.getName().equalsIgnoreCase(query)) return pet;
        for (Pet pet : pets) if (pet.getName().toLowerCase().startsWith(query.toLowerCase() + " ")) return pet;
        return null;
    }

    /**
     * Выдает опыт питомцу и повышает уровень, если нужно.
     * Возвращает строку лога о повышении.
     */
    public String addExperience(Pet pet, int xp) {
        pet.setExperience(pet.getExperience() + xp);
        StringBuilder levelUpLog = new StringBuilder();

        while (pet.getExperience() >= 100) {
            pet.setExperience(pet.getExperience() - 100);
            pet.setLevel(pet.getLevel() + 1);
            Species species = getSpecies(pet.getSpeciesId());
            pet.recalculateStats(species);
            pet.setCurrentHp(pet.getMaxHp()); // Хилим на фул при апе
            levelUpLog.append("🎉 Уровень повышен до ").append(pet.getLevel()).append("! Характеристики увеличены.\n");
        }
        petStorage.savePet(pet);
        return levelUpLog.toString();
    }

    public void updatePetStats(Pet pet) {
        LocalDateTime now = LocalDateTime.now();
        long minutesPassed = Duration.between(pet.getLastUpdatedAt(), now).toMinutes();
        long effectiveHours = config.isDebugEnabled() ? minutesPassed : (minutesPassed / 60);
        if (effectiveHours > 0) {
            pet.setSatiety(pet.getSatiety() - (int) (effectiveHours * 5));
            if (pet.getSatiety() <= 0) pet.setHappiness(pet.getHappiness() - (int) (effectiveHours * 2));
<<<<<<< HEAD
            pet.setLastUpdatedAt(now);
            petStorage.savePet(pet);
        }
    }

    public void savePet(Pet pet) {
        petStorage.savePet(pet);
    }

    public Pet getPet(String petId) {
        return petStorage.getPet(petId);
    }

    public List<Pet> getPlayerPets(Player player) {
        return petStorage.getPetsByOwner(player.getTelegramId());
    }

    public List<Pet> getAllPets() {
        return petStorage.getAllPets();
    }

    public Species getSpecies(String speciesId) {
        return speciesData.getById(speciesId).orElse(null);
=======

        // Пытаемся найти по номеру
        try {
            int index = Integer.parseInt(query);
            if (index > 0 && index <= pets.size()) {
                return pets.get(index - 1);
            }
        } catch (NumberFormatException ignored) {
            // Это не число, ищем по имени
        }

        // Поиск по названию вида (например, "Сырный Мышонок")
        for (Pet pet : pets) {
            Species s = getSpecies(pet.getSpeciesId());
            if (s != null && s.getName().equalsIgnoreCase(query)) {
                return pet;
            }
        }
        return null;
    }

    /**
     * Ленивый пересчет статов (Фоновая механика голода).
     */
    public void updatePetStats(Pet pet) {
        LocalDateTime now = LocalDateTime.now();

        // Защита для старых питомцев (если поля нет, просто ставим текущее время)
        if (pet.getLastUpdatedAt() == null) {
            pet.setLastUpdatedAt(now);
            petStorage.savePet(pet);
            return;
        }

        long hoursPassed = Duration.between(pet.getLastUpdatedAt(), now).toHours();

        if (hoursPassed > 0) {
            pet.setSatiety(pet.getSatiety() - (int)(hoursPassed * 5));

            if (pet.getSatiety() <= 0) {
                pet.setHappiness(pet.getHappiness() - (int)(hoursPassed * 2));
            }

=======
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a
            pet.setLastUpdatedAt(now);
            petStorage.savePet(pet);
        }
    }

<<<<<<< HEAD
    public void savePet(Pet pet) { petStorage.savePet(pet); }
    public Pet getPet(String petId) { return petStorage.getPet(petId); }
    public List<Pet> getPlayerPets(Player player) { return petStorage.getPetsByOwner(player.getTelegramId()); }
    public Species getSpecies(String speciesId) { return speciesData.getById(speciesId).orElse(null); }
    public String extractSpeciesId(String petId) {
        int underscoreIndex = petId.indexOf('_');
        return underscoreIndex > 0 ? petId.substring(0, underscoreIndex) : petId;
>>>>>>> origin/main
    }
=======
    public void savePet(Pet pet) {
        petStorage.savePet(pet);
    }

    public Pet getPet(String petId) {
        return petStorage.getPet(petId);
    }

    public List<Pet> getPlayerPets(Player player) {
        return petStorage.getPetsByOwner(player.getTelegramId());
    }

    public List<Pet> getAllPets() {
        return petStorage.getAllPets();
    }

    public Species getSpecies(String speciesId) {
        return speciesData.getById(speciesId).orElse(null);
    }

    public void deletePet(String petId) { petStorage.deletePet(petId); }
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a
}