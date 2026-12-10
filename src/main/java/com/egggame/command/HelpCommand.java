package com.egggame.command;

import com.egggame.model.Player;

/**
 * Команда /help: полный справочник команд.
 * Единственное место, где пользователю показываются слэш-команды.
 */
public class HelpCommand implements Command {
    @Override
    public String getName() {
        return "/help";
    }

    @Override
    public CommandResponse execute(Player player, String[] args) {
        return new CommandResponse(TutorialText.getHelpText(), null, null);
    }
}