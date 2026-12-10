package com.egggame.command;

import com.egggame.model.Player;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Команда /incubator. Показывает состояние инкубатора и кнопки действий.
 */
public class IncubatorCommand implements Command {
    @Override
    public String getName() {
        return "/incubator";
    }

    @Override
    public CommandResponse execute(Player player, String[] args) {
        LocalDateTime now = LocalDateTime.now();

        if (player.isIncubatorEmpty()) {
            return new CommandResponse("♨️ Инкубатор пуст.",
                    null, KeyboardFactory.incubatorEmpty());
        }

        if (player.isEggReady(now)) {
            return new CommandResponse("🐣 Яйцо вылупилось! Забери питомца.",
                    null, KeyboardFactory.incubatorReady());
        }

        return new CommandResponse("♨️ Яйцо вылупится через " + formatRemaining(player.getHatchReadyAt(), now) + ".",
                null, KeyboardFactory.incubatorWaiting());
    }

    private String formatRemaining(LocalDateTime readyAt, LocalDateTime now) {
        if (readyAt == null) return "неизвестное время";
        long seconds = Math.max(0, Duration.between(now, readyAt).getSeconds());
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        if (hours > 0) {
            return minutes > 0 ? hours + " ч " + minutes + " мин" : hours + " ч";
        }
        if (minutes > 0) {
            return secs > 0 ? minutes + " мин " + secs + " сек" : minutes + " мин";
        }
        return secs + " сек";
    }
}
