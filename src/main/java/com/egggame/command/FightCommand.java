package com.egggame.command;

import com.egggame.battle.BattleService;
import com.egggame.battle.BattleView;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.model.Species;
import com.egggame.service.PetService;

/**
 * Команда /fight. Запускает пошаговый бой: бот присылает карточку боя
 * и кнопки действий, дальнейшие ходы обрабатываются callback-ами.
 */
public class FightCommand implements Command {
    private final PetService petService;
    private final BattleService battleService;

    public FightCommand(PetService petService, BattleService battleService) {
        this.petService = petService;
        this.battleService = battleService;
    }

    @Override
    public String getName() {
        return "/fight";
    }

    @Override
    public CommandResponse execute(Player player, String[] args) {
        if (args.length < 2) {
            return new CommandResponse("❌ Формат: <имя/номер> <уровень_врага>.\nПроще выбрать бой кнопками в карточке питомца.", null);
        }

        Pet pet = petService.findPet(player, args[0]);
        if (pet == null) {
            return new CommandResponse("❌ Питомец не найден.", null);
        }

        int enemyLevel;
        try {
            enemyLevel = Integer.parseInt(args[1]);
            if (enemyLevel <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            return new CommandResponse("❌ Уровень врага должен быть положительным числом.", null);
        }

        BattleService.BattleStart start = battleService.start(player, pet, enemyLevel);
        if (!start.success()) {
            return new CommandResponse(start.error(), null);
        }

        Species species = petService.getSpecies(pet.getSpeciesId());
        BattleView view = start.view();
        return new CommandResponse(view.text(), species,
                KeyboardFactory.battleActions(view), false, true);
    }
}
