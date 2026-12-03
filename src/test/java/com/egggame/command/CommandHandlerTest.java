package com.egggame.command;

import com.egggame.config.GameConfig;
import com.egggame.data.SpeciesData;
<<<<<<< HEAD
import com.egggame.service.*;
=======
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.service.EggService;
import com.egggame.service.IncubatorService;
import com.egggame.service.PetService;
import com.egggame.service.PlayerService;
>>>>>>> origin/main
import com.egggame.storage.PetStorage;
import com.egggame.storage.PlayerStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
<<<<<<< HEAD
import java.nio.file.Path;
import java.util.List;
<<<<<<< HEAD
=======
import java.time.LocalDateTime;
>>>>>>> origin/main
=======
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a

import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandHandlerTest {
    private CommandHandler commandHandler;
<<<<<<< HEAD

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig();
        PlayerStorage playerStorage = new PlayerStorage(tempDir.resolve("players.json").toString());
        PetStorage petStorage = new PetStorage(tempDir.resolve("pets.json").toString());
=======
    private PlayerService playerService;
    private PetService petService;
    private long testPlayerId; // Уникальный ID для каждого теста

    @BeforeEach
    void setUp() throws IOException {
        Config config = new Config();
        SpeciesData speciesData = new SpeciesData();
        PlayerStorage playerStorage = new PlayerStorage();
        PetStorage petStorage = new PetStorage();
>>>>>>> origin/main

        playerService = new PlayerService(playerStorage);
        EggService eggService = new EggService(config);
<<<<<<< HEAD
        PetService petService = new PetService(new SpeciesData(), petStorage, config);
=======
        petService = new PetService(speciesData, petStorage);
>>>>>>> origin/main
        IncubatorService incubatorService = new IncubatorService(config, petService);
        CombatService combatService = new CombatService(petService);
        ArenaService arenaService = new ArenaService(petService, config);

<<<<<<< HEAD
<<<<<<< HEAD
=======
        // Обновленный список команд (добавлены новые и обновлен FightCommand)
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a
        List<Command> commands = List.of(
                new StartCommand(playerService),
                new HelpCommand(),
                new DailyCommand(eggService, playerService),
                new FightCommand(petService, combatService, playerService),
                new ArenaCommand(petService, arenaService),
                new ShopCommand(),
                new BuyCommand(playerService),
                new SellCommand(petService, playerService)
        );
        commandHandler = new CommandHandler(playerService, commands);
    }

    @Test
    void handleCommand_start_routedCorrectly() {
        CommandResponse response = commandHandler.handleCommand(111L, "/start", "User");
        assertTrue(response.text().contains("EGGGAME"));
    }

    @Test
    void handleCommand_help_routedCorrectly() {
        CommandResponse response = commandHandler.handleCommand(111L, "/help", "User");
        assertTrue(response.text().contains("СПРАВОЧНИК КОМАНД"));
=======
        commandHandler = new CommandHandler(playerService, eggService, incubatorService, petService, speciesData, config);

        // Генерируем уникальный ID, чтобы не пересекаться с сохранениями в JSON
        testPlayerId = System.currentTimeMillis();
    }

    @Test
    void testStartCommand_grantsFirstEggAndGreets() {
        CommandResponse response = commandHandler.handleCommand(testPlayerId, "/start", "TestUser");

        assertEquals("🐣 Привет! Это бот EGGGAME.\n\nТебе выдано первое яйцо! Используй /incubate, чтобы положить его в инкубатор. Или /help для списка команд.", response.getText());

        Player player = playerService.getOrCreate(testPlayerId, "TestUser");
        assertEquals(1, player.getEggs());
    }

    @Test
    void testFeedCommand_success_increasesSatietyAndSpendsEgg() {
        Player player = playerService.getOrCreate(testPlayerId, "TestUser");
        player.addEgg();
        Pet pet = petService.createPet(player, "mouse");

        CommandResponse response = commandHandler.handleCommand(testPlayerId, "/feed 1", "TestUser");

        assertTrue(response.getText().contains("Сытость: 50 → 75"));
        assertEquals(0, player.getEggs());
        assertEquals(75, pet.getSatiety());
    }

    @Test
    void testFeedCommand_noEggs_returnsError() {
        Player player = playerService.getOrCreate(testPlayerId, "TestUser");
        petService.createPet(player, "mouse");

        CommandResponse response = commandHandler.handleCommand(testPlayerId, "/feed 1", "TestUser");

        assertEquals("❌ У тебя нет яиц. Используй /daily.", response.getText());
    }

    @Test
    void testPatCommand_success_increasesHappiness() {
        Player player = playerService.getOrCreate(testPlayerId, "TestUser");
        Pet pet = petService.createPet(player, "mouse");

        CommandResponse response = commandHandler.handleCommand(testPlayerId, "/pat Сырный Мышонок", "TestUser");

        assertTrue(response.getText().contains("Счастье: 50 → 55"));
        assertEquals(55, pet.getHappiness());
    }

    @Test
    void testPatCommand_cooldown_returnsError() {
        Player player = playerService.getOrCreate(testPlayerId, "TestUser");
        Pet pet = petService.createPet(player, "mouse");
        pet.setLastPatAt(LocalDateTime.now());

        CommandResponse response = commandHandler.handleCommand(testPlayerId, "/pat 1", "TestUser");

        assertTrue(response.getText().startsWith("⏳ Питомец еще не готов к ласке."));
>>>>>>> origin/main
    }

    @Test
    void handleCommand_shop_routedCorrectly() {
        CommandResponse response = commandHandler.handleCommand(111L, "/shop", "User");
        assertTrue(response.text().contains("Добро пожаловать в магазин"));
    }
}