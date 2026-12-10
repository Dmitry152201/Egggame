package com.egggame.command;

import com.egggame.model.Player;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncubatorCommandTest {
    private final IncubatorCommand command = new IncubatorCommand();
    private final Player player = new Player(1L, "Tester");

    @Test
    void emptyIncubator_hasMenuButtons() {
        CommandResponse response = command.execute(player, new String[]{});

        assertTrue(response.text().contains("Инкубатор пуст"));
        assertNotNull(response.keyboard());
    }

    @Test
    void waitingIncubator_showsTimeAndMenuButton() {
        player.setIncubatingSpeciesId("cheese_mouse");
        player.setHatchReadyAt(LocalDateTime.now().plusMinutes(10));

        CommandResponse response = command.execute(player, new String[]{});

        assertTrue(response.text().contains("вылупится через"));
        assertNotNull(response.keyboard());
    }

    @Test
    void readyIncubator_offersHatchButton() {
        player.setIncubatingSpeciesId("cheese_mouse");
        player.setHatchReadyAt(LocalDateTime.now().minusSeconds(1));

        CommandResponse response = command.execute(player, new String[]{});

        assertTrue(response.text().contains("вылупилось"));
        assertNotNull(response.keyboard());
    }
}
