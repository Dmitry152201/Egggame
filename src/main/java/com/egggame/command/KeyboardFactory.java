package com.egggame.command;

import com.egggame.battle.BattleView;
import com.egggame.model.Pet;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Фабрика inline-клавиатур. Все экраны бота собираются здесь,
 * чтобы кнопочный интерфейс был единообразным.
 */
public class KeyboardFactory {

    private KeyboardFactory() {
    }

    private static InlineKeyboardButton button(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);
        return button;
    }

    /**
     * Главное меню бота.
     */
    public static InlineKeyboardMarkup mainMenu() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(
                button("👤 Профиль", "menu_profile"),
                button("🐾 Питомцы", "menu_pets")
        ));
        rows.add(List.of(
                button("🎁 Дейли", "menu_daily"),
                button("🥚 Инкубатор", "menu_incubator")
        ));
        rows.add(List.of(
                button("🏪 Магазин", "menu_shop"),
                button("📜 Помощь", "menu_help")
        ));
        markup.setKeyboard(rows);
        return markup;
    }

    /**
     * Одиночная кнопка возврата в главное меню.
     */
    public static InlineKeyboardMarkup backToMenu() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(
                List.of(button("🏠 В меню", "main_menu"))
        ));
        return markup;
    }

    /**
     * Кнопки карточки питомца.
     */
    public static InlineKeyboardMarkup petActions(String petId, boolean showCardBtn) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        rows.add(List.of(
                button("🍖 Покормить", "feed_" + petId),
                button("💖 Погладить", "pat_" + petId)
        ));

        rows.add(List.of(
                button("⚔️ В бой", "fight_" + petId),
                button("🏟️ Арена", "arena_" + petId)
        ));

        List<InlineKeyboardButton> thirdRow = new ArrayList<>();
        thirdRow.add(button("✏️ Имя", "rename_" + petId));
        if (showCardBtn) {
            thirdRow.add(button("📄 Карточка", "view_" + petId));
        }
        thirdRow.add(button("💸 Продать", "sell_" + petId));
        rows.add(thirdRow);

        rows.add(List.of(
                button("🔙 К списку", "list_pets"),
                button("🏠 Меню", "main_menu")
        ));

        markup.setKeyboard(rows);
        return markup;
    }

    /**
     * Кнопки после действий, не связанных с карточкой (арена, бой).
     */
    public static InlineKeyboardMarkup combatActions(String petId) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(
                button("📄 Карточка", "view_" + petId),
                button("🔙 К списку", "list_pets")
        ));
        rows.add(List.of(button("🏠 Меню", "main_menu")));
        markup.setKeyboard(rows);
        return markup;
    }

    /**
     * Список питомцев: номера-кнопки.
     */
    public static InlineKeyboardMarkup petList(List<Pet> pets) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> currentRow = new ArrayList<>();
        for (int i = 0; i < pets.size(); i++) {
            currentRow.add(button(String.valueOf(i + 1), "view_" + pets.get(i).getId()));
            if (currentRow.size() == 5) {
                rows.add(currentRow);
                currentRow = new ArrayList<>();
            }
        }
        if (!currentRow.isEmpty()) rows.add(currentRow);
        rows.add(List.of(button("🏠 Меню", "main_menu")));
        markup.setKeyboard(rows);
        return markup;
    }

    /**
     * Клавиатура инкубатора в зависимости от состояния.
     */
    public static InlineKeyboardMarkup incubatorMenu(boolean empty, boolean ready) {
        if (ready) return incubatorReady();
        if (empty) return incubatorEmpty();
        return incubatorWaiting();
    }

    /**
     * Инкубатор пуст: можно положить яйцо или вернуться в меню.
     */
    public static InlineKeyboardMarkup incubatorEmpty() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(
                List.of(
                        button("🥚 Положить яйцо", "incubate_start"),
                        button("🏠 Меню", "main_menu")
                )
        ));
        return markup;
    }

    /**
     * Яйцо уже в инкубаторе: показываем только возврат в меню.
     */
    public static InlineKeyboardMarkup incubatorWaiting() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(
                List.of(button("🏠 Меню", "main_menu"))
        ));
        return markup;
    }

    public static InlineKeyboardMarkup incubatorReady() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(
                List.of(
                        button("🐣 Забрать питомца", "hatch_ready"),
                        button("🏠 Меню", "main_menu")
                )
        ));
        return markup;
    }

    public static InlineKeyboardMarkup shopMenu() {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(
                List.of(button("🥚 Купить яйцо (20 монет)", "shop_buy_egg")),
                List.of(button("🏠 Меню", "main_menu"))
        ));
        return markup;
    }

    /**
     * Выбор уровня противника перед боем.
     */
    public static InlineKeyboardMarkup fightLevelSelect(String petId) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(
                button("1 ур.", "fs_" + petId + "_1"),
                button("2 ур.", "fs_" + petId + "_2"),
                button("3 ур.", "fs_" + petId + "_3")
        ));
        rows.add(List.of(
                button("5 ур.", "fs_" + petId + "_5"),
                button("8 ур.", "fs_" + petId + "_8"),
                button("10 ур.", "fs_" + petId + "_10")
        ));
        rows.add(List.of(button("🔙 Назад", "view_" + petId)));
        markup.setKeyboard(rows);
        return markup;
    }

    /**
     * Боевые кнопки. В конце боя заменяются на «Ещё бой / Карточка / Меню».
     */
    public static InlineKeyboardMarkup battleActions(BattleView view) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        if (view.finished()) {
            if (view.petId() != null) {
                rows.add(List.of(
                        button("🔁 Ещё бой", "fight_" + view.petId()),
                        button("📄 Карточка", "view_" + view.petId())
                ));
            }
            rows.add(List.of(button("🏠 Меню", "main_menu")));
            markup.setKeyboard(rows);
            return markup;
        }

        List<InlineKeyboardButton> firstRow = new ArrayList<>();
        firstRow.add(button("⚔️ Атака", "b_atk"));
        if (view.ability1() != null) {
            firstRow.add(button("✨ " + view.ability1(), "b_ab1"));
        }
        rows.add(firstRow);

        List<InlineKeyboardButton> secondRow = new ArrayList<>();
        if (view.ability2() != null) {
            secondRow.add(button("✨ " + view.ability2(), "b_ab2"));
        }
        secondRow.add(button("🏃 Сбежать", "b_flee"));
        rows.add(secondRow);

        markup.setKeyboard(rows);
        return markup;
    }

    /**
     * Выбор длительности тренировки на арене.
     */
    public static InlineKeyboardMarkup arenaMenu(String petId) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(
                button("1 ч", "as_" + petId + "_1"),
                button("2 ч", "as_" + petId + "_2"),
                button("4 ч", "as_" + petId + "_4")
        ));
        rows.add(List.of(
                button("8 ч", "as_" + petId + "_8"),
                button("12 ч", "as_" + petId + "_12"),
                button("24 ч", "as_" + petId + "_24")
        ));
        rows.add(List.of(button("🔙 Назад", "view_" + petId)));
        markup.setKeyboard(rows);
        return markup;
    }
}
