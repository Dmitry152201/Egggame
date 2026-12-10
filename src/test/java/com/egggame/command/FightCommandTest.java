package com.egggame.command;

import com.egggame.battle.BattleAction;
import com.egggame.battle.BattleService;
import com.egggame.battle.BattleView;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FightCommandTest {
    private FightCommand fightCommand;
    private BattleService battleService;
    private Player player;
    private PetService petService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig();
        PetStorage petStorage = new PetStorage(tempDir.resolve("pets.json").toString());
        PlayerStorage playerStorage = new PlayerStorage(tempDir.resolve("players.json").toString());

        petService = new PetService(new SpeciesData(), petStorage, config);
        PlayerService playerService = new PlayerService(playerStorage);
        battleService = new BattleService(petService, playerService, config);

        fightCommand = new FightCommand(petService, battleService);

        player = new Player(111L, "TestUser");
        petService.createPet(player, "cheese_mouse");
    }

    @Test
    void execute_validArgs_startsBattle() {
        CommandResponse response = fightCommand.execute(player, new String[]{"1", "2"});
        assertTrue(response.text().contains("вступает в бой"));
        assertTrue(response.battleStart());
        assertNotNull(response.keyboard());
    }

    @Test
    void execute_invalidArgs_returnsError() {
        CommandResponse response = fightCommand.execute(player, new String[]{"1"});
        assertTrue(response.text().contains("Формат"));
    }

    @Test
    void execute_win_addsCoinsToPlayer() {
        // Делаем питомца очень сильным, чтобы гарантировать победу с одного удара.
        Pet pet = petService.getPlayerPets(player).get(0);
        pet.setLevel(50);
        pet.recalculateStats(petService.getSpecies(pet.getSpeciesId()));
        petService.savePet(pet);

        fightCommand.execute(player, new String[]{"1", "1"});

        BattleView view = battleService.act(player.getTelegramId(), BattleAction.BASIC);
        assertTrue(view.finished());
        assertTrue(view.victory());
        assertEquals(2, player.getCoins());
    }
}
