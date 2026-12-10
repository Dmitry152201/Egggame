package com.egggame.battle;

import com.egggame.config.GameConfig;
import com.egggame.data.SpeciesData;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.model.Species;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BattleServiceTest {

    private BattleService battleService;
    private PetService petService;
    private Player player;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig();
        PetStorage petStorage = new PetStorage(tempDir.resolve("pets.json").toString());
        PlayerStorage playerStorage = new PlayerStorage(tempDir.resolve("players.json").toString());

        petService = new PetService(new SpeciesData(), petStorage, config);
        PlayerService playerService = new PlayerService(playerStorage);
        battleService = new BattleService(petService, playerService, config);

        player = new Player(777L, "BattleTester");
    }

    @Test
    void start_createsSessionAndView() {
        Pet pet = petService.createPet(player, "cheese_mouse");

        BattleService.BattleStart start = battleService.start(player, pet, 1);

        assertTrue(start.success());
        assertNotNull(start.view());
        assertTrue(start.view().text().contains("вступает в бой"));
        assertTrue(battleService.hasSession(player.getTelegramId()));
    }

    @Test
    void battleView_showsHpBarsAndBothCombatantStats() {
        Pet pet = petService.createPet(player, "cheese_mouse");

        BattleView view = battleService.start(player, pet, 1).view();

        assertTrue(view.text().contains("❤️ HP: ["));
        assertTrue(view.text().contains("] " + pet.getCurrentHp() + "/" + pet.getMaxHp()));
        assertTrue(view.text().contains("⚔️ Урон:"));
        assertTrue(view.text().contains("🛡 Броня:"));
    }

    @Test
    void act_withoutSession_returnsError() {
        BattleView view = battleService.act(999L, BattleAction.BASIC);

        assertTrue(view.finished());
        assertFalse(view.victory());
        assertTrue(view.text().contains("Активного боя нет"));
    }

    @Test
    void speciesAndSecondAbility_areBothAvailable() {
        Pet pet = petService.createPet(player, "cheese_mouse");
        pet.setAbilityIds(List.of(Abilities.MOUSE_HOLE, Abilities.EGG_BOMB));
        petService.savePet(pet);

        BattleView view = battleService.start(player, pet, 1).view();

        assertEquals("Мышиная норка", view.ability1());
        assertEquals("Яйцо-бомба", view.ability2());
    }

    @Test
    void abilityWithoutCooldown_canBeUsedTwice() {
        Pet pet = petService.createPet(player, "cheese_mouse");
        pet.setAbilityIds(List.of(Abilities.SECOND_WIND));
        petService.savePet(pet);
        battleService.start(player, pet, 1);

        BattleView first = battleService.act(player.getTelegramId(), BattleAction.ABILITY_2);
        assertFalse(first.finished());
        BattleView second = battleService.act(player.getTelegramId(), BattleAction.ABILITY_2);
        assertTrue(second.text().contains("Второе дыхание"));
    }

    @Test
    void victory_awardsXpAndCoins() {
        Pet pet = petService.createPet(player, "cheese_mouse");
        pet.setLevel(50);
        pet.recalculateStats(petService.getSpecies(pet.getSpeciesId()));
        petService.savePet(pet);
        battleService.start(player, pet, 1);

        BattleView view = battleService.act(player.getTelegramId(), BattleAction.BASIC);

        assertTrue(view.finished());
        assertTrue(view.victory());
        assertEquals(2, player.getCoins());
        assertTrue(pet.getExperience() >= 5);
    }

    @Test
    void defeat_leavesPetAtOneHp() {
        Pet pet = petService.createPet(player, "cheese_mouse");
        battleService.start(player, pet, 3);

        BattleView view = null;
        for (int i = 0; i < 50 && (view == null || !view.finished()); i++) {
            view = battleService.act(player.getTelegramId(), BattleAction.BASIC);
        }

        assertNotNull(view);
        assertTrue(view.finished());
        assertFalse(view.victory());
        assertEquals(1, petService.getPet(pet.getId()).getCurrentHp());
        assertEquals(0, player.getCoins());
    }

    @Test
    void fleeFinishesBattleWithoutRewards() {
        Pet pet = petService.createPet(player, "cheese_mouse");
        battleService.start(player, pet, 1);

        BattleView view = battleService.act(player.getTelegramId(), BattleAction.FLEE);

        assertTrue(view.finished());
        assertFalse(view.victory());
        assertTrue(view.text().contains("покинул бой"));
        assertEquals(0, player.getCoins());
    }

    @Test
    void reflectedDamage_canFinishBattleDuringEnemyTurn() {
        Pet pet = petService.createPet(player, "spiky_beast");
        pet.setLevel(50);
        pet.recalculateStats(petService.getSpecies(pet.getSpeciesId()));
        petService.savePet(pet);
        battleService.start(player, pet, 1);

        BattleView view = battleService.act(player.getTelegramId(), BattleAction.ABILITY_1);

        assertTrue(view.finished());
        assertTrue(view.victory());
        assertEquals(2, player.getCoins());
    }

    @Test
    void battleSession_detectsTimeout() {
        Species species = petService.getSpecies("cheese_mouse");
        BattleSession session = new BattleSession(1L, player, "cheese_mouse_1", species,
                new Combatant("Питомец", 30, 5, 1),
                new Combatant("Враг", 40, 6, 2), 1, List.of(),
                LocalDateTime.now().minusMinutes(6));

        assertTrue(session.isTimedOut(300));
    }
}
