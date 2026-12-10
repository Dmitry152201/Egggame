package com.egggame.command;

import com.egggame.model.Player;

/**
 * Команда /menu. Открывает главное меню с кнопками.
 * Все действия меню дублируют обычные текстовые команды.
 */
public class MenuCommand implements Command {

    @Override
    public String getName() {
        return "/menu";
    }

    @Override
    public CommandResponse execute(Player player, String[] args) {
        String text = "🏠 Главное меню EGGGAME\n\n" +
                "Выбери раздел кнопкой ниже.\n\n" +
                "🐾 Питомцы — коллекция, карточки, уход и бои\n" +
                "🥚 Инкубатор — яйца и вылупление\n" +
                "⚔️ Бой — пошаговые сражения с активными способностями";
        return new CommandResponse(text, null, KeyboardFactory.mainMenu());
    }
}
