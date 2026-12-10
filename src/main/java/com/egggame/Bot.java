package com.egggame;

import com.egggame.battle.BattleAction;
import com.egggame.battle.BattleService;
import com.egggame.battle.BattleView;
import com.egggame.command.CommandHandler;
import com.egggame.command.CommandResponse;
import com.egggame.command.KeyboardFactory;
import com.egggame.config.BotConfig;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.model.Species;
import com.egggame.service.PetService;
import com.egggame.service.PlayerService;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.pinnedmessages.PinChatMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageCaption;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Telegram-бот EGGGAME.
 * Поддерживает и текстовые команды, и кнопочный интерфейс,
 * а также пошаговые бои с редактированием одного сообщения.
 */
public class Bot extends TelegramLongPollingBot {

    private final String botUsername;
    private final CommandHandler commandHandler;
    private final PlayerService playerService;
    private final PetService petService;
    private final BattleService battleService;

    /** Ожидаемый следующий ввод: используется после кнопки «Имя». */
    private final Map<Long, PendingInput> pendingInputs = new ConcurrentHashMap<>();

    private record PendingInput(String commandPrefix) {
    }

    public Bot(DefaultBotOptions options, BotConfig config, CommandHandler commandHandler,
               PlayerService playerService, PetService petService, BattleService battleService) {
        super(options, config.getBotToken());
        this.botUsername = config.getBotUsername();
        this.commandHandler = commandHandler;
        this.playerService = playerService;
        this.petService = petService;
        this.battleService = battleService;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasCallbackQuery()) {
            handleCallback(update);
            return;
        }

        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText().trim();
        String username = update.getMessage().getFrom() != null
                ? update.getMessage().getFrom().getUserName()
                : "Игрок";

        PendingInput pending = pendingInputs.remove(chatId);
        if (pending != null && !text.startsWith("/")) {
            handleCommand(chatId, username, pending.commandPrefix() + text);
            return;
        }

        handleCommand(chatId, username, text);
    }

    // --- Callback-кнопки ---

    private void handleCallback(Update update) {
        var callback = update.getCallbackQuery();
        String data = callback.getData();
        long chatId = callback.getMessage().getChatId();
        String username = callback.getFrom().getUserName();

        answerCallback(callback.getId());

        if (data == null) return;

        if (data.equals("main_menu")) {
            sendResponse(chatId, new CommandResponse(
                    "🏠 Главное меню EGGGAME\n\nВыбери раздел:",
                    null, KeyboardFactory.mainMenu()));
            return;
        }

        if (data.startsWith("b_")) {
            BattleAction action = switch (data) {
                case "b_atk" -> BattleAction.BASIC;
                case "b_ab1" -> BattleAction.ABILITY_1;
                case "b_ab2" -> BattleAction.ABILITY_2;
                case "b_flee" -> BattleAction.FLEE;
                default -> null;
            };
            if (action != null) {
                editBattleMessage(chatId, battleService.act(chatId, action));
            }
            return;
        }

        if (data.startsWith("fs_")) {
            int split = data.lastIndexOf('_');
            if (split > 3) {
                String petId = data.substring(3, split);
                String level = data.substring(split + 1);
                handleCommand(chatId, username, "/fight " + petId + " " + level);
            }
            return;
        }

        if (data.startsWith("fight_")) {
            String petId = data.substring(6);
            Player player = playerService.getOrCreate(chatId, username);
            Pet pet = petService.findPet(player, petId);
            String petName = pet != null ? pet.getName() : "питомца";
            sendResponse(chatId, new CommandResponse(
                    "⚔️ Выбери уровень противника для " + petName + ":",
                    null, KeyboardFactory.fightLevelSelect(petId)));
            return;
        }

        if (data.startsWith("arena_")) {
            String petId = data.substring(6);
            sendResponse(chatId, new CommandResponse(
                    "🏟️ На сколько часов отправить питомца на арену?",
                    null, KeyboardFactory.arenaMenu(petId)));
            return;
        }

        if (data.startsWith("as_")) {
            int split = data.lastIndexOf('_');
            if (split > 3) {
                String petId = data.substring(3, split);
                String hours = data.substring(split + 1);
                handleCommand(chatId, username, "/arena send " + petId + " " + hours);
            }
            return;
        }

        if (data.startsWith("rename_")) {
            String petId = data.substring(7);
            pendingInputs.put(chatId, new PendingInput("/rename " + petId + " "));
            Player player = playerService.getOrCreate(chatId, username);
            Pet pet = petService.findPet(player, petId);
            String petName = pet != null ? pet.getName() : "питомца";
            sendResponse(chatId, new CommandResponse(
                    "✏️ Введите новое имя для " + petName + ":",
                    null, KeyboardFactory.petActions(petId, true)));
            return;
        }

        if (data.startsWith("feed_")) {
            handleCommand(chatId, username, "/feed " + data.substring(5));
            return;
        }
        if (data.startsWith("pat_")) {
            handleCommand(chatId, username, "/pat " + data.substring(4));
            return;
        }
        if (data.startsWith("view_")) {
            handleCommand(chatId, username, "/pet " + data.substring(5));
            return;
        }
        if (data.startsWith("sell_")) {
            handleCommand(chatId, username, "/sell " + data.substring(5));
            return;
        }
        if (data.equals("list_pets")) {
            handleCommand(chatId, username, "/pets");
            return;
        }
        if (data.equals("hatch_ready")) {
            handleCommand(chatId, username, "/hatch");
            return;
        }
        if (data.equals("incubate_start")) {
            handleCommand(chatId, username, "/incubate");
            return;
        }
        if (data.equals("shop_buy_egg")) {
            handleCommand(chatId, username, "/buy egg");
            return;
        }

        if (data.startsWith("menu_")) {
            String command = switch (data) {
                case "menu_pets" -> "/pets";
                case "menu_incubator" -> "/incubator";
                case "menu_daily" -> "/daily";
                case "menu_shop" -> "/shop";
                case "menu_profile" -> "/profile";
                case "menu_help" -> "/help";
                default -> null;
            };
            if (command != null) handleCommand(chatId, username, command);
        }
    }

    private void answerCallback(String callbackId) {
        AnswerCallbackQuery answer = new AnswerCallbackQuery();
        answer.setCallbackQueryId(callbackId);
        try {
            execute(answer);
        } catch (TelegramApiException ignored) {
        }
    }

    private void handleCommand(long chatId, String username, String command) {
        CommandResponse response = commandHandler.handleCommand(chatId, command, username);
        sendResponse(chatId, response);
    }

    // --- Отправка и редактирование сообщений ---

    private void sendResponse(long chatId, CommandResponse response) {
        if (response == null) return;

        if (response.hasPhoto()) {
            Message sent = sendPhotoMessage(chatId, response);
            if (sent == null) {
                sent = sendTextMessage(chatId,
                        new CommandResponse(response.text(), null, response.keyboard(), response.pin()));
                if (response.battleStart() && sent != null) {
                    battleService.attachMessage(chatId, sent.getMessageId(), false);
                }
            } else if (response.battleStart()) {
                battleService.attachMessage(chatId, sent.getMessageId(), true);
            }
            return;
        }

        Message sent = sendTextMessage(chatId, response);
        if (response.battleStart() && sent != null) {
            battleService.attachMessage(chatId, sent.getMessageId(), false);
        }
        if (response.pin() && sent != null) {
            pinMessage(chatId, sent.getMessageId());
        }
    }

    private Message sendTextMessage(long chatId, CommandResponse response) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(response.text());
        if (response.hasKeyboard()) message.setReplyMarkup(response.keyboard());
        try {
            return execute(message);
        } catch (TelegramApiException e) {
            return null;
        }
    }

    private Message sendPhotoMessage(long chatId, CommandResponse response) {
        Species species = response.species();
        InputStream imageStream = getClass().getClassLoader().getResourceAsStream(species.getImagePath());
        if (imageStream == null) {
            return null;
        }
        SendPhoto photo = new SendPhoto();
        photo.setChatId(String.valueOf(chatId));
        photo.setPhoto(new InputFile(imageStream, species.getId() + ".jpg"));
        photo.setCaption(response.text());
        if (response.hasKeyboard()) photo.setReplyMarkup(response.keyboard());
        try {
            return execute(photo);
        } catch (TelegramApiException e) {
            return null;
        }
    }

    /**
     * Редактирует сообщение боя вместо отправки нового.
     * Если отредактировать нельзя — отправляет новое и запоминает его id.
     */
    private void editBattleMessage(long chatId, BattleView view) {
        BattleService.MessageRef ref = battleService.messageRef(chatId);
        if (ref != null && ref.messageId() > 0) {
            try {
                if (ref.photo()) {
                    EditMessageCaption edit = new EditMessageCaption();
                    edit.setChatId(String.valueOf(chatId));
                    edit.setMessageId(ref.messageId());
                    edit.setCaption(view.text());
                    edit.setReplyMarkup(KeyboardFactory.battleActions(view));
                    execute(edit);
                } else {
                    EditMessageText edit = new EditMessageText();
                    edit.setChatId(String.valueOf(chatId));
                    edit.setMessageId(ref.messageId());
                    edit.setText(view.text());
                    edit.setReplyMarkup(KeyboardFactory.battleActions(view));
                    execute(edit);
                }
                return;
            } catch (TelegramApiException ignored) {
            }
        }

        Message sent = sendTextMessage(chatId,
                new CommandResponse(view.text(), null, KeyboardFactory.battleActions(view)));
        if (sent != null) {
            battleService.attachMessage(chatId, sent.getMessageId(), false);
        }
    }

    private void pinMessage(long chatId, int messageId) {
        try {
            execute(PinChatMessage.builder().chatId(String.valueOf(chatId)).messageId(messageId).build());
        } catch (TelegramApiException ignored) {
        }
    }
}
