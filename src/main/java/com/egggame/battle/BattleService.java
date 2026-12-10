package com.egggame.battle;

import com.egggame.config.GameConfig;
import com.egggame.model.Pet;
import com.egggame.model.Player;
import com.egggame.model.Species;
import com.egggame.service.PetService;
import com.egggame.service.PlayerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Сервис пошаговых боёв.
 * Хранит активные бои в памяти, применяет действия игрока,
 * считает ответные атаки, пассивки и завершает бой.
 */
public class BattleService {

    private final PetService petService;
    private final PlayerService playerService;
    private final GameConfig config;
    private final Map<Long, BattleSession> sessions = new ConcurrentHashMap<>();

    public BattleService(PetService petService, PlayerService playerService, GameConfig config) {
        this.petService = petService;
        this.playerService = playerService;
        this.config = config;
    }

    /** Результат создания боя: ошибка либо готовый экран. */
    public record BattleStart(boolean success, String error, BattleView view) {
    }

    /**
     * Создаёт новый бой.
     */
    public BattleStart start(Player player, Pet pet, int enemyLevel) {
        if (pet == null) {
            return new BattleStart(false, "❌ Питомец не найден.", null);
        }
        if (pet.getOwnerId() != player.getTelegramId()) {
            return new BattleStart(false, "❌ Это не твой питомец.", null);
        }
        if (enemyLevel <= 0) {
            return new BattleStart(false, "❌ Уровень врага должен быть положительным числом.", null);
        }
        if (pet.isOnArena()) {
            return new BattleStart(false, "❌ " + pet.getName() + " на арене и не может драться!", null);
        }

        petService.updatePetStats(pet);
        if (pet.getSatiety() == 0 && pet.getHappiness() == 0) {
            return new BattleStart(false, "❌ " + pet.getName()
                    + " слишком голоден и несчастен. Он отказывается сражаться. Покорми и погладь его!", null);
        }

        Species species = petService.getSpecies(pet.getSpeciesId());
        if (species == null) {
            return new BattleStart(false, "❌ Вид питомца не найден.", null);
        }

        int attack = pet.getAttack();
        int defense = pet.getDefense();
        boolean hungry = pet.getSatiety() == 0;
        if (hungry) {
            attack = (int) (attack * 0.7);
            defense = (int) (defense * 0.7);
        }

        Combatant playerCombatant = new Combatant(pet.getName(), pet.getMaxHp(),
                attack, defense, Math.max(1, pet.getCurrentHp()));

        int enemyHp = 30 + enemyLevel * 10;
        int enemyAttack = 4 + enemyLevel * 2;
        int enemyDefense = 1 + enemyLevel;
        Combatant enemy = new Combatant("Противник " + enemyLevel + " ур.",
                enemyHp, enemyAttack, enemyDefense);

        List<ActiveAbility> abilities = resolveAbilities(pet, species);
        BattleSession session = new BattleSession(player.getTelegramId(), player, pet.getId(),
                species, playerCombatant, enemy, enemyLevel, abilities);
        sessions.put(player.getTelegramId(), session);

        BattleContext ctx = new BattleContext(session.getRandom());
        ctx.log("⚔️ " + pet.getName() + " вступает в бой с Противником " + enemyLevel + "-го уровня!");
        ctx.log("💡 Выбирай действие кнопками ниже. У способностей нет перезарядки.");
        if (hungry) {
            ctx.log("⚠️ Питомец голоден: атака и защита снижены на 30%.");
        }

        return new BattleStart(true, null, view(session, ctx.logs()));
    }

    /**
     * Совершает ход игрока и ответный ход врага.
     */
    public BattleView act(long chatId, BattleAction action) {
        BattleSession session = sessions.get(chatId);
        if (session == null) {
            return new BattleView("❌ Активного боя нет. Начни новый бой из карточки питомца.",
                    true, false, null, null, null);
        }
        if (session.isFinished()) {
            return view(session, List.of());
        }
        if (session.isTimedOut(config.getBattleTimeoutSeconds())) {
            return finishDefeat(session, null,
                    "⏱ Бой длился дольше " + (config.getBattleTimeoutSeconds() / 60) + " минут — автоматическое поражение.");
        }
        if (action == BattleAction.FLEE) {
            return finishFlee(session);
        }

        BattleContext ctx = new BattleContext(session.getRandom());
        Passive passive = Passives.forSpecies(session.getSpecies().getId());

        // --- Ход питомца ---
        passive.onTurnStart(ctx, session.getPlayer());
        session.getPlayer().tickBuffs();
        tickDots(ctx, session.getPlayer(), "Тебя");
        if (!session.getPlayer().isAlive()) {
            return finishDefeat(session, ctx, "💀 Питомец пал от периодического урона.");
        }

        if (session.getPlayer().isStunned()) {
            ctx.log("🌀 Питомец оглушён и пропускает ход.");
            session.getPlayer().consumeStunTurn();
        } else {
            switch (action) {
                case BASIC -> {
                    ctx.markBasicAttackUsed();
                    basicAttack(ctx, session, passive);
                }
                case ABILITY_1 -> useAbility(ctx, session, 0);
                case ABILITY_2 -> useAbility(ctx, session, 1);
                default -> {
                }
            }
        }

        if (!session.getEnemy().isAlive()) {
            return finishVictory(session, ctx);
        }

        // --- Ход врага ---
        session.getEnemy().tickBuffs();
        tickDots(ctx, session.getEnemy(), "Врага");
        if (!session.getEnemy().isAlive()) {
            return finishVictory(session, ctx);
        }

        if (session.getEnemy().isStunned()) {
            ctx.log("🌀 Враг оглушён и пропускает ход.");
            session.getEnemy().consumeStunTurn();
        } else {
            enemyAttack(ctx, session, passive);
        }

        if (!session.getPlayer().isAlive()) {
            return finishDefeat(session, ctx, "💀 Питомец пал в бою.");
        }
        // Отражение или контратака могли добить врага в его же ход.
        if (!session.getEnemy().isAlive()) {
            return finishVictory(session, ctx);
        }

        session.setTurn(session.getTurn() + 1);
        return view(session, ctx.logs());
    }

    public boolean hasSession(long chatId) {
        return sessions.containsKey(chatId);
    }

    /**
     * Информация о сообщении, которое нужно редактировать вместо отправки нового.
     */
    public record MessageRef(int messageId, boolean photo) {
    }

    public MessageRef messageRef(long chatId) {
        BattleSession session = sessions.get(chatId);
        if (session == null) return null;
        return new MessageRef(session.getMessageId(), session.isPhotoMessage());
    }

    public void attachMessage(long chatId, int messageId, boolean photo) {
        BattleSession session = sessions.get(chatId);
        if (session == null) return;
        session.setMessageId(messageId);
        session.setPhotoMessage(photo);
    }

    public void cancel(long chatId) {
        sessions.remove(chatId);
    }

    // --- Внутренняя логика ---

    private void basicAttack(BattleContext ctx, BattleSession session, Passive passive) {
        Combatant player = session.getPlayer();
        Combatant enemy = session.getEnemy();

        DamageEvent event = new DamageEvent(player.effectiveAttack());
        passive.onBasicAttack(ctx, player, enemy, event);

        if (event.isInstakill()) {
            int dealt = enemy.getHp();
            enemy.kill();
            ctx.log("⚔️ Обычная атака: " + dealt + " урона" + event.notesText());
            return;
        }
        if (event.isCancelled()) {
            ctx.log("⚔️ Обычная атака отменена" + event.notesText());
            return;
        }

        int dealt = ctx.dealDamage(player, enemy, event.getAmount(), false);
        ctx.log("⚔️ Обычная атака: " + dealt + " урона" + event.notesText());
        passive.onAfterBasicAttack(ctx, player, enemy, dealt);
    }

    private void useAbility(BattleContext ctx, BattleSession session, int index) {
        ActiveAbility ability = session.getAbility(index);
        if (ability == null) {
            ctx.log("• Способность недоступна — выполняется обычная атака.");
            basicAttack(ctx, session, Passives.forSpecies(session.getSpecies().getId()));
            return;
        }
        ctx.log("✨ «" + ability.name() + "»");
        ability.use(ctx, session.getPlayer(), session.getEnemy());
    }

    private void enemyAttack(BattleContext ctx, BattleSession session, Passive passive) {
        Combatant player = session.getPlayer();
        Combatant enemy = session.getEnemy();

        DamageEvent event = new DamageEvent(enemy.effectiveAttack());
        passive.onIncomingAttack(ctx, player, enemy, event);

        if (!event.isCancelled() && player.consumeDodgeNext()) {
            event.cancel("Мышиная норка");
        }
        if (!event.isCancelled() && player.hasReflectNext()) {
            int reflect = player.consumeReflectDamage();
            int dealt = enemy.takeDamage(reflect);
            event.cancel("Шипастая шкура: отражено " + dealt);
        }

        if (event.isCancelled()) {
            ctx.log("👹 Враг атакует, но " + String.join(", ", event.getNotes()));
            return;
        }

        int dealt = ctx.dealDamage(enemy, player, event.getAmount(), false);
        ctx.log("👹 Враг атакует: " + dealt + " урона" + event.notesText());
        passive.onAfterIncomingAttack(ctx, player, enemy, event, dealt);

        int counter = player.consumeCounterDamage();
        if (counter > 0 && enemy.isAlive()) {
            int counterDamage = enemy.takeDamage(counter);
            ctx.log("⚡ Контратака: " + counterDamage + " урона");
        }
    }

    private void tickDots(BattleContext ctx, Combatant combatant, String label) {
        for (Combatant.DotTick tick : combatant.tickDots()) {
            ctx.log("• " + label + ": " + tick.name() + " — " + tick.damage() + " урона");
        }
    }

    private BattleView finishVictory(BattleSession session, BattleContext ctx) {
        int xp = 5 * session.getEnemyLevel();
        int coins = 2 * session.getEnemyLevel();

        Pet pet = petService.getPet(session.getPetId());
        StringBuilder result = new StringBuilder();
        result.append("🏆 Победа! +").append(xp).append(" XP, +").append(coins).append(" монет.");
        if (pet != null) {
            pet.setCurrentHp(Math.max(1, session.getPlayer().getHp()));
            petService.savePet(pet);
            String levelUp = petService.addExperience(pet, xp);
            if (levelUp != null && !levelUp.isBlank()) {
                result.append("\n").append(levelUp.trim());
            }
        }

        Player player = session.getPlayerProfile();
        player.addCoins(coins);
        playerService.savePlayer(player);

        session.finish(true, result.toString());
        return view(session, ctx == null ? List.of() : ctx.logs());
    }

    private BattleView finishDefeat(BattleSession session, BattleContext ctx, String reason) {
        Pet pet = petService.getPet(session.getPetId());
        StringBuilder result = new StringBuilder(reason);
        if (pet != null) {
            // За поражение дают немного опыта, но не монет.
            String levelUp = petService.addExperience(pet, 5);
            result.append("\n💀 Поражение. +5 XP. HP питомца снижено до 1.");
            if (levelUp != null && !levelUp.isBlank()) {
                result.append("\n").append(levelUp.trim());
            }
            // HP=1 выставляем после начисления опыта, чтобы повышение уровня не вылечило питомца.
            pet.setCurrentHp(1);
            petService.savePet(pet);
        } else {
            result.append("\n💀 Поражение. HP питомца снижено до 1.");
        }
        session.finish(false, result.toString());
        return view(session, ctx == null ? List.of() : ctx.logs());
    }

    private BattleView finishFlee(BattleSession session) {
        Pet pet = petService.getPet(session.getPetId());
        if (pet != null) {
            pet.setCurrentHp(Math.max(1, session.getPlayer().getHp()));
            petService.savePet(pet);
        }
        session.finish(false, "🏃 Ты покинул бой. Награды нет, HP питомца сохранено.");
        return view(session, List.of());
    }

    /**
     * Собирает способности питомца: видовую и выданную при вылуплении общую.
     * В бою доступны максимум две.
     */
    private List<ActiveAbility> resolveAbilities(Pet pet, Species species) {
        List<ActiveAbility> result = new ArrayList<>();
        ActiveAbility speciesAbility = Abilities.speciesAbility(species);
        if (speciesAbility != null) {
            result.add(speciesAbility);
        }
        for (String abilityId : pet.getAbilityIds()) {
            ActiveAbility ability = Abilities.get(abilityId);
            if (ability != null && result.stream().noneMatch(a -> a.id().equals(ability.id()))) {
                result.add(ability);
            }
        }
        return result.size() > 2 ? new ArrayList<>(result.subList(0, 2)) : result;
    }

    private BattleView view(BattleSession session, List<String> logs) {
        String header = buildHeader(session);
        String footer = buildFooter(session);
        List<String> logLines = new ArrayList<>(logs == null ? List.of() : logs);
        if (logLines.size() > 10) {
            logLines = new ArrayList<>(logLines.subList(logLines.size() - 10, logLines.size()));
        }

        String text;
        while (true) {
            StringBuilder sb = new StringBuilder(header);
            if (!logLines.isEmpty()) {
                sb.append("\n");
                for (String line : logLines) {
                    sb.append(line).append("\n");
                }
            }
            if (!footer.isEmpty()) {
                sb.append("\n").append(footer);
            }
            text = sb.toString().trim();
            if (text.length() <= 1000 || logLines.size() <= 1) break;
            logLines.remove(0);
        }
        if (text.length() > 1000) {
            text = text.substring(0, 1000);
        }

        ActiveAbility first = session.getAbility(0);
        ActiveAbility second = session.getAbility(1);
        return new BattleView(text, session.isFinished(), session.isVictory(), session.getPetId(),
                first == null ? null : first.name(),
                second == null ? null : second.name());
    }

    private String buildHeader(BattleSession session) {
        StringBuilder sb = new StringBuilder();
        if (session.isFinished()) {
            sb.append(session.isVictory() ? "🏆 Победа" : "🏁 Бой завершён").append("\n\n");
        } else {
            sb.append("⚔️ Раунд ").append(session.getTurn()).append(" — ")
                    .append(session.getSpecies().getName()).append("\n\n");
        }

        appendCombatant(sb, "🐾", session.getPlayer());
        sb.append("\n");
        appendCombatant(sb, "👹", session.getEnemy());
        return sb.toString();
    }

    /**
     * Показывает характеристики участника боя: полоску HP, урон и броню.
     * Эти данные всегда остаются в начале сообщения и не обрезаются.
     */
    private void appendCombatant(StringBuilder sb, String icon, Combatant combatant) {
        sb.append(icon).append(" ").append(combatant.getName()).append("\n");
        sb.append("❤️ HP: [").append(hpBar(combatant)).append("] ")
                .append(combatant.getHp()).append("/").append(combatant.getMaxHp()).append("\n");
        sb.append("⚔️ Урон: ").append(combatant.effectiveAttack())
                .append("   🛡 Броня: ").append(combatant.effectiveDefense()).append("\n");

        List<String> statuses = combatant.statusDescriptions();
        if (!statuses.isEmpty()) {
            sb.append("   ").append(String.join(", ", statuses)).append("\n");
        }
    }

    /**
     * Полоска здоровья из 10 сегментов.
     */
    private String hpBar(Combatant combatant) {
        final int segments = 10;
        double ratio = (double) combatant.getHp() / combatant.getMaxHp();
        int filled = (int) Math.round(ratio * segments);
        if (combatant.getHp() > 0) {
            filled = Math.max(1, filled);
        }
        filled = Math.min(segments, Math.max(0, filled));
        return "█".repeat(filled) + "░".repeat(segments - filled);
    }

    private String buildFooter(BattleSession session) {
        if (session.isFinished()) {
            return session.getResultText() == null ? "" : session.getResultText();
        }
        return "Выбери действие:";
    }
}
