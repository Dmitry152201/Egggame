package com.egggame.battle;

import com.egggame.battle.effect.CounterNextEffect;
import com.egggame.battle.effect.DamageEffect;
import com.egggame.battle.effect.DefenseBuffEffect;
import com.egggame.battle.effect.DodgeNextEffect;
import com.egggame.battle.effect.DotEffect;
import com.egggame.battle.effect.HealEffect;
import com.egggame.battle.effect.OutgoingBonusEffect;
import com.egggame.battle.effect.ReflectNextEffect;
import com.egggame.battle.effect.SelfDamageEffect;
import com.egggame.battle.effect.StunEffect;
import com.egggame.model.Species;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Каталог всех активных способностей игры.
 * Видовые способности привязаны к виду питомца, общие — выдаются
 * случайно при вылуплении с шансом 50%.
 */
public final class Abilities {

    // --- Видовые способности ---
    public static final String MOUSE_HOLE = "mouse_hole";
    public static final String PRECISE_CLAW = "precise_claw";
    public static final String ARISTOCRATIC_LUNGE = "aristocratic_lunge";
    public static final String STING_COCKTAIL = "sting_cocktail";
    public static final String ULTRASOUND = "ultrasound";
    public static final String SLASH_SERIES = "slash_series";
    public static final String SPIKY_HIDE = "spiky_hide";
    public static final String STAR_DUST = "star_dust";
    public static final String BLOOD_CONTRACT = "blood_contract";
    public static final String CANE_STRIKE = "cane_strike";

    // --- Общие способности ---
    public static final String EGG_BOMB = "egg_bomb";
    public static final String SHELL_ARMOR = "shell_armor";
    public static final String SECOND_WIND = "second_wind";
    public static final String DESPERATE_DASH = "desperate_dash";
    public static final String COUNTERATTACK = "counterattack";

    private static final List<String> COMMON_POOL = List.of(
            EGG_BOMB, SHELL_ARMOR, SECOND_WIND, DESPERATE_DASH, COUNTERATTACK
    );

    private static final Map<String, ActiveAbility> REGISTRY = new LinkedHashMap<>();

    static {
        register(new CompositeAbility(MOUSE_HOLE, "Мышиная норка",
                "Следующая атака врага гарантированно промахивается.",
                List.of(new DodgeNextEffect())));

        register(new CompositeAbility(PRECISE_CLAW, "Точный удар когтем",
                "80% атаки, игнорирует защиту врага.",
                List.of(new DamageEffect(80, true))));

        register(new CompositeAbility(ARISTOCRATIC_LUNGE, "Аристократичный выпад",
                "160% атаки, но 25% шанс промаха.",
                List.of(new DamageEffect(160, false, 25, 1))));

        register(new CompositeAbility(STING_COCKTAIL, "Коктейль «Жало»",
                "70% атаки и яд на 3 хода (4% макс. HP врага за ход).",
                List.of(new DamageEffect(70), new DotEffect("яд", 3, 4))));

        register(new CompositeAbility(ULTRASOUND, "Ультразвук",
                "40% атаки и 60% шанс оглушения.",
                List.of(new DamageEffect(40), new StunEffect(1, 60))));

        register(new CompositeAbility(SLASH_SERIES, "Серия порезов",
                "3 удара по 35% атаки.",
                List.of(new DamageEffect(35, false, 0, 3))));

        register(new CompositeAbility(SPIKY_HIDE, "Шипастая шкура",
                "Следующая атака врага отражается на 100% атаки.",
                List.of(new ReflectNextEffect(100))));

        register(new CompositeAbility(STAR_DUST, "Звёздная пыль",
                "50% атаки и ожог на 3 хода (5% макс. HP врага за ход).",
                List.of(new DamageEffect(50), new DotEffect("ожог", 3, 5))));

        register(new CompositeAbility(BLOOD_CONTRACT, "Кровавый контракт",
                "200% атаки, но 10% макс. HP в оплату.",
                List.of(new DamageEffect(200), new SelfDamageEffect(10))));

        register(new CompositeAbility(CANE_STRIKE, "Удар тростью",
                "130% атаки, 30% шанс оглушения. Следующая атака врага +30%.",
                List.of(new DamageEffect(130), new StunEffect(1, 30), new OutgoingBonusEffect(1.3))));

        // --- Общие способности ---
        register(new CompositeAbility(EGG_BOMB, "Яйцо-бомба",
                "150% атаки, но 30% шанс промаха.",
                List.of(new DamageEffect(150, false, 30, 1))));

        register(new CompositeAbility(SHELL_ARMOR, "Скорлупная броня",
                "Защита +60% на 3 хода.",
                List.of(new DefenseBuffEffect(3, 1.6))));

        register(new CompositeAbility(SECOND_WIND, "Второе дыхание",
                "Восстанавливает 30% максимального HP.",
                List.of(new HealEffect(30))));

        register(new CompositeAbility(DESPERATE_DASH, "Отчаянный рывок",
                "110% атаки ценой 5% максимального HP.",
                List.of(new DamageEffect(110), new SelfDamageEffect(5))));

        register(new CompositeAbility(COUNTERATTACK, "Контратака",
                "Следующая атака врага будет контратакована на 120% атаки.",
                List.of(new CounterNextEffect(120))));
    }

    private Abilities() {
    }

    private static void register(ActiveAbility ability) {
        REGISTRY.put(ability.id(), ability);
    }

    public static ActiveAbility get(String id) {
        return id == null ? null : REGISTRY.get(id);
    }

    public static ActiveAbility speciesAbility(Species species) {
        return species == null ? null : get(species.getActiveAbilityId());
    }

    public static List<String> commonPool() {
        return COMMON_POOL;
    }

    /**
     * Случайная общая способность из пула.
     */
    public static ActiveAbility randomCommon(Random random) {
        return get(COMMON_POOL.get(random.nextInt(COMMON_POOL.size())));
    }
}
