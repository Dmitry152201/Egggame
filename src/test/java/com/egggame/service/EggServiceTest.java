package com.egggame.service;

import com.egggame.config.GameConfig;
import com.egggame.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты сервиса выдачи яиц.
 */
class EggServiceTest {

    private EggService eggService;
    private Player player;

    @BeforeEach
    void setUp() {
        GameConfig config = new GameConfig();
        eggService = new EggService(config);
        player = new Player(123456789L, "TestPlayer");
    }

    /**
     * Проверяет, что яйцо начисляется и время фиксируется.
     */
    @Test
    void testGrantDailyEgg_increasesEggsAndSetsTime() {
        eggService.grantDailyEgg(player);
        assertEquals(1, player.getEggs());
        assertNotNull(player.getLastDailyAt());
    }

    /**
     * Проверяет противоположный случай: после получения /daily игрок не может получить его снова.
     */
    @Test
<<<<<<< HEAD
    void formatTimeRemaining_seconds_returnsSeconds() {
        assertEquals("30 сек", eggService.formatTimeRemaining(30));
=======
    void testCanGetDaily_afterGrant_returnsFalse() {
        eggService.grantDailyEgg(player);
        assertFalse(eggService.canGetDaily(player));
>>>>>>> origin/main
    }
}