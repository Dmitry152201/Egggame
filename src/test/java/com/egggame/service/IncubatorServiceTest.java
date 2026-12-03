package com.egggame.service;

import com.egggame.config.GameConfig;
import com.egggame.data.SpeciesData;
import com.egggame.model.Player;
import com.egggame.storage.PetStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
<<<<<<< HEAD
import java.nio.file.Path;
<<<<<<< HEAD
=======
import java.time.LocalDateTime;
>>>>>>> origin/main

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
=======

import static org.junit.jupiter.api.Assertions.*;
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a

class IncubatorServiceTest {
    private IncubatorService incubatorService;
    private Player player;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig();
        PetStorage petStorage = new PetStorage(tempDir.resolve("pets.json").toString());
        PetService petService = new PetService(new SpeciesData(), petStorage, config);
        incubatorService = new IncubatorService(config, petService);
        player = new Player(111L, "TestPlayer");
    }

    /**
     * Проверяет успешную закладку яйца и списание его из инвентаря.
     */
    @Test
    void testPutEgg_success_spendsEggAndSetsTimer() {
        player.addEgg();
<<<<<<< HEAD
        assertTrue(incubatorService.putEgg(player).success());
=======
        IncubatorService.IncubatorResult result = incubatorService.putEgg(player);

        assertTrue(result.isSuccess());
        assertEquals(0, player.getEggs());
        assertNotNull(player.getHatchReadyAt());
        assertFalse(player.isIncubatorEmpty());
    }

    /**
     * Проверяет противоположный случай: попытку положить яйцо без яиц.
     */
    @Test
    void testPutEgg_noEggs_fails() {
        IncubatorService.IncubatorResult result = incubatorService.putEgg(player);

        assertFalse(result.isSuccess());
        assertEquals(" У тебя нет яиц. Получи новое командой /daily.", result.getMessage());
    }

    /**
     * Проверяет, что нельзя забрать питомца до истечения таймера.
     */
    @Test
    void testHatch_tooEarly_fails() {
        player.addEgg();
        incubatorService.putEgg(player);

        IncubatorService.IncubatorResult result = incubatorService.hatch(player);

        assertFalse(result.isSuccess());
        assertEquals("⏳ Яйцо ещё не вылупилось. Подожди немного.", result.getMessage());
>>>>>>> origin/main
    }

    /**
     * Проверяет успешное вылупление, когда время пришло.
     */
    @Test
<<<<<<< HEAD
    void putEgg_noEggs_fails() {
        assertFalse(incubatorService.putEgg(player).success());
=======
    void testHatch_readyTimePassed_success() {
        player.addEgg();
        incubatorService.putEgg(player);

        // Искусственно сдвигаем время готовности в прошлое
        player.setHatchReadyAt(LocalDateTime.now().minusSeconds(1));

        IncubatorService.IncubatorResult result = incubatorService.hatch(player);

        assertTrue(result.isSuccess());
        assertNotNull(result.getSpecies());
        assertTrue(player.isIncubatorEmpty()); // Инкубатор очистился
>>>>>>> origin/main
    }

    @Test
    void hatch_tooEarly_fails() {
        player.addEgg();
        incubatorService.putEgg(player);

        // Принудительно ставим время вылупления в будущее
        player.setHatchReadyAt(java.time.LocalDateTime.now().plusHours(1));

        IncubatorService.IncubatorResult result = incubatorService.hatch(player);

        assertFalse(result.success());
        assertTrue(result.message().contains("ещё не вылупилось"));
    }

    @Test
    void hatch_whenReady_successAndCreatesPet() {
        player.addEgg();
        incubatorService.putEgg(player);

        // Принудительно делаем так, чтобы время уже прошло
        player.setHatchReadyAt(java.time.LocalDateTime.now().minusSeconds(1));

        IncubatorService.IncubatorResult result = incubatorService.hatch(player);

        assertTrue(result.success());
        assertNotNull(result.pet());
        assertTrue(player.isIncubatorEmpty());
        assertEquals(1, player.getPetIds().size());
    }
}