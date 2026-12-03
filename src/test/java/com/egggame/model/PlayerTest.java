package com.egggame.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты модели игрока.
 */
class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(123456789L, "TestPlayer");
    }

    /**
     * Проверяет начальное состояние (0 яиц, пустой инкубатор).
     */
    @Test
    void testPlayer_initialState_correct() {
        assertEquals(0, player.getEggs());
        assertTrue(player.isIncubatorEmpty());
        assertNull(player.getLastDailyAt());
    }

    /**
     * Проверяет корректное списание яиц.
     */
    @Test
    void testSpendEgg_decreasesCount() {
        player.setEggs(3);
        player.spendEgg();
        assertEquals(2, player.getEggs());
    }
<<<<<<< HEAD
=======

    @Test
    void player_isEggReady_returnsTrueWhenTimeComes() {
        player.setHatchReadyAt(LocalDateTime.now().minusSeconds(10));
        assertTrue(player.isEggReady(LocalDateTime.now()));
    }

    @Test
    void player_isEggReady_returnsFalseWhenNotReady() {
        player.setHatchReadyAt(LocalDateTime.now().plusSeconds(100));
        assertFalse(player.isEggReady(LocalDateTime.now()));
    }

    @Test
    void player_hasSpecies_returnsTrueIfOwned() {
        player.addPetId("mouse_1");
        assertTrue(player.hasSpecies("mouse"));
        assertFalse(player.hasSpecies("dog_bird"));
    }

    @Test
    void player_addCoins_increasesBalance() {
        player.addCoins(50);
        assertEquals(50, player.getCoins());
        player.addCoins(20);
        assertEquals(70, player.getCoins());
    }

    @Test
    void player_spendCoins_successAndFail() {
        player.addCoins(50);

        // Успешная трата
        assertTrue(player.spendCoins(30));
        assertEquals(20, player.getCoins());

        // Неудачная трата (не хватает денег)
        assertFalse(player.spendCoins(50));
        assertEquals(20, player.getCoins()); // Баланс не изменился
    }
>>>>>>> 275856bb63791ecc2ed608f095add54cafd1381a
}