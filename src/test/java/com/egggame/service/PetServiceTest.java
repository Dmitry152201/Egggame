package com.egggame.service;

import com.egggame.config.GameConfig;
import com.egggame.data.SpeciesData;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.storage.PetStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
<<<<<<< HEAD
import java.nio.file.Path;
=======
>>>>>>> origin/main
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetServiceTest {
    private PetService petService;
    private Player player;

    /**
     * Инициализация. Используем уникальный ID игрока,
     * чтобы тест не зависел от старых данных в JSON-файле.
     */
    @BeforeEach
<<<<<<< HEAD
    void setUp(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig();
        PetStorage petStorage = new PetStorage(tempDir.resolve("pets.json").toString());
        petService = new PetService(new SpeciesData(), petStorage, config);
        player = new Player(111L, "TestPlayer");
=======
    void setUp() throws IOException {
        SpeciesData speciesData = new SpeciesData();
        PetStorage petStorage = new PetStorage();
        petService = new PetService(speciesData, petStorage);
        // Генерируем уникальный ID для каждого запуска теста
        player = new Player(System.currentTimeMillis(), "TestPlayer");
>>>>>>> origin/main
    }

    /**
     * Тестирует фоновое снижение сытости.
     */
    @Test
<<<<<<< HEAD
    void createPet_worksCorrectly() {
        Pet pet = petService.createPet(player, "mouse");
        assertEquals(1, pet.getLevel());
=======
    void testUpdatePetStats_tenHoursPassed_reducesSatietyAndHappiness() {
        Pet pet = petService.createPet(player, "mouse");

        pet.setLastUpdatedAt(LocalDateTime.now().minusHours(10));
        petService.updatePetStats(pet);

        assertEquals(0, pet.getSatiety());
        assertEquals(30, pet.getHappiness());
>>>>>>> origin/main
    }

    /**
     * Тестирует поиск по номеру и по имени.
     */
    @Test
<<<<<<< HEAD
    void updatePetStats_timePassed_reducesSatiety() {
        Pet pet = petService.createPet(player, "mouse");
        pet.setLastUpdatedAt(LocalDateTime.now().minusHours(10));
        petService.updatePetStats(pet);
        assertEquals(0, pet.getSatiety());
=======
    void testFindPet_byNumberAndName_returnsCorrectPet() {
        Pet pet = petService.createPet(player, "mouse");

        // Так как у игрока только 1 питомец (созданный в этом тесте), поиск по "1" сработает верно
        Pet foundByNumber = petService.findPet(player, "1");
        Pet foundByName = petService.findPet(player, "Сырный Мышонок");

        assertNotNull(foundByNumber);
        assertEquals(pet.getId(), foundByNumber.getId());

        assertNotNull(foundByName);
        assertEquals(pet.getId(), foundByName.getId());
>>>>>>> origin/main
    }

    /**
     * Тестирует, что при поиске несуществующего питомца возвращается null.
     */
    @Test
<<<<<<< HEAD
    void addExperience_levelsUpPet() {
        Pet pet = petService.createPet(player, "mouse");
        String log = petService.addExperience(pet, 120);
        assertEquals(2, pet.getLevel());
        assertEquals(20, pet.getExperience());
        assertTrue(log.contains("Уровень повышен"));
=======
    void testFindPet_unknownQuery_returnsNull() {
        assertNull(petService.findPet(player, "99"));
        assertNull(petService.findPet(player, "Неизвестный Вид"));
>>>>>>> origin/main
    }
}