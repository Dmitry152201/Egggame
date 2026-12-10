package com.egggame.command;

import com.egggame.model.Player;
import com.egggame.service.PlayerService;

/**
 * Команда /start: приветствие, первое яйцо и вход в главное меню.
 */
public class StartCommand implements Command {
    private final PlayerService playerService;

    public StartCommand(PlayerService playerService) {
        this.playerService = playerService;
    }

    @Override
    public String getName() {
        return "/start";
    }

    @Override
    public CommandResponse execute(Player player, String[] args) {
        if (player.getEggs() == 0 && player.getLastDailyAt() == null) {
            player.addEgg();
            playerService.savePlayer(player);
            return new CommandResponse(TutorialText.getWelcomeText(), null,
                    KeyboardFactory.mainMenu(), true);
        }

        return new CommandResponse("👋 С возвращением в EGGGAME!\n\n" +
                "Загляни в «Дейли» за ежедневным яйцом и проверь своих питомцев в разделе «Питомцы».\n" +
                "Все разделы открываются кнопками в меню ниже.", null,
                KeyboardFactory.mainMenu());
    }
}