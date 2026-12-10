package com.egggame.battle;

import com.egggame.model.Player;
import com.egggame.model.Species;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * Одна активная боевая сессия. Хранится в памяти и живёт,
 * пока игрок не завершит бой или не истечёт таймаут.
 */
public class BattleSession {

    private final long chatId;
    private final Player playerProfile;
    private final String petId;
    private final Species species;
    private final Combatant player;
    private final Combatant enemy;
    private final int enemyLevel;
    private final List<ActiveAbility> abilities;
    private final Random random = new Random();
    private final LocalDateTime startedAt;

    private int turn = 1;
    private boolean finished;
    private boolean victory;
    private String resultText = "";

    /** ID сообщения боя для редактирования на месте; -1 — сообщение ещё не отправлено. */
    private int messageId = -1;

    /** true, если боевой экран отправлен как фото с подписью. */
    private boolean photoMessage;

    public BattleSession(long chatId, Player playerProfile, String petId, Species species,
                         Combatant player, Combatant enemy, int enemyLevel,
                         List<ActiveAbility> abilities) {
        this(chatId, playerProfile, petId, species, player, enemy, enemyLevel, abilities,
                LocalDateTime.now());
    }

    public BattleSession(long chatId, Player playerProfile, String petId, Species species,
                         Combatant player, Combatant enemy, int enemyLevel,
                         List<ActiveAbility> abilities, LocalDateTime startedAt) {
        this.chatId = chatId;
        this.playerProfile = playerProfile;
        this.petId = petId;
        this.species = species;
        this.player = player;
        this.enemy = enemy;
        this.enemyLevel = enemyLevel;
        this.abilities = List.copyOf(abilities);
        this.startedAt = startedAt;
    }

    public long getChatId() {
        return chatId;
    }

    public Player getPlayerProfile() {
        return playerProfile;
    }

    public String getPetId() {
        return petId;
    }

    public Species getSpecies() {
        return species;
    }

    public Combatant getPlayer() {
        return player;
    }

    public Combatant getEnemy() {
        return enemy;
    }

    public int getEnemyLevel() {
        return enemyLevel;
    }

    public List<ActiveAbility> getAbilities() {
        return abilities;
    }

    public ActiveAbility getAbility(int index) {
        return index >= 0 && index < abilities.size() ? abilities.get(index) : null;
    }

    public Random getRandom() {
        return random;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public boolean isFinished() {
        return finished;
    }

    public void finish(boolean victory, String resultText) {
        this.finished = true;
        this.victory = victory;
        this.resultText = resultText == null ? "" : resultText;
    }

    public boolean isVictory() {
        return victory;
    }

    public String getResultText() {
        return resultText;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public boolean isPhotoMessage() {
        return photoMessage;
    }

    public void setPhotoMessage(boolean photoMessage) {
        this.photoMessage = photoMessage;
    }

    public boolean isTimedOut(long timeoutSeconds) {
        return Duration.between(startedAt, LocalDateTime.now()).getSeconds() >= timeoutSeconds;
    }
}
