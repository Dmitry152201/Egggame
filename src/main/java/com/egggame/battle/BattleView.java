package com.egggame.battle;

/**
 * Готовое к отображению состояние боя.
 *
 * @param text      текст сообщения
 * @param finished  бой завершён
 * @param victory   бой завершён победой
 * @param petId     id питомца
 * @param ability1  название первой способности (может быть null)
 * @param ability2  название второй способности (может быть null)
 */
public record BattleView(String text, boolean finished, boolean victory, String petId,
                         String ability1, String ability2) {
}
