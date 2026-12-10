package com.egggame.command;

import com.egggame.model.Species;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

/**
 * Результат обработки команды.
 *
 * @param text        текст сообщения
 * @param species     вид для отправки картинки (может быть null)
 * @param keyboard    inline-клавиатура (может быть null)
 * @param pin         закрепить сообщение
 * @param battleStart сообщение открывает новый бой (нужно запомнить messageId)
 */
public record CommandResponse(String text, Species species, ReplyKeyboard keyboard,
                              boolean pin, boolean battleStart) {

    public CommandResponse(String text, Species species) {
        this(text, species, null, false, false);
    }

    public CommandResponse(String text, Species species, ReplyKeyboard keyboard) {
        this(text, species, keyboard, false, false);
    }

    public CommandResponse(String text, Species species, ReplyKeyboard keyboard, boolean pin) {
        this(text, species, keyboard, pin, false);
    }

    public CommandResponse(String text, Species species, ReplyKeyboard keyboard, boolean pin,
                           boolean battleStart) {
        this.text = text;
        this.species = species;
        this.keyboard = keyboard;
        this.pin = pin;
        this.battleStart = battleStart;
    }

    public boolean hasPhoto() {
        return species != null;
    }

    public boolean hasKeyboard() {
        return keyboard != null;
    }
}
