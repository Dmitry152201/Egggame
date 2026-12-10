package com.egggame.command;

import com.egggame.config.GameConfig;
import com.egggame.data.SpeciesData;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.service.PetService;
import com.egggame.service.PlayerService;
import com.egggame.storage.PetStorage;
import com.egggame.storage.PlayerStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SellCommandTest {
    private SellCommand sellCommand;
    private Player player;
    private Pet pet;
    private PetService petService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig();
        PetStorage petStorage = new PetStorage(tempDir.resolve("pets.json").toString());
        PlayerStorage playerStorage = new PlayerStorage(tempDir.resolve("players.json").toString());

        petService = new PetService(new SpeciesData(), petStorage, config);
        PlayerService playerService = new PlayerService(playerStorage);

        sellCommand = new SellCommand(petService, playerService);

        player = new Player(111L, "TestUser");
        pet = petService.createPet(player, "cheese_mouse");
    }

    @Test
    void execute_sellPet_successAndGivesCoins() {
        CommandResponse response = sellCommand.execute(player, new String[]{pet.getId()});

        assertEquals(10, player.getCoins());
        assertTrue(player.getPetIds().isEmpty());
        assertTrue(response.text().contains("Ты продал"));
    }

    @Test
    void execute_sellPetOnArena_fails() {
        pet.setArenaEndTime(LocalDateTime.now().plusHours(1));
        petService.savePet(pet);

        CommandResponse response = sellCommand.execute(player, new String[]{pet.getId()});

        assertEquals(0, player.getCoins());
        assertTrue(response.text().contains("на арене"));
    }
}